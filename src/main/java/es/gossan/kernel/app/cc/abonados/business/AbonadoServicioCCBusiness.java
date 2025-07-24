package es.gossan.kernel.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.TipoDescuentoServicio;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioTipoFacturacion;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;
import es.gossan.common.dto.app.pr.TipoAccionProgramada;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IAbonadosServicioBIBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoServicioCCMapper;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.app.ge.data.business.IOperacionesLogGEBusiness;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.app.mk.business.IServiciosMKBusiness;
import es.gossan.kernel.app.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoServicioCCBusiness extends AdapterBasicBusiness<AbonadoServicioCCDTO, AbonadoServicioCCMapper>
        implements IAbonadoServicioCCBusiness {

    private static final long serialVersionUID = -665052472539871380L;

    private static final String FALTAN_PARAMETROS = "Faltan parámetros";
    private static final String FALTAN_DATOS = "Faltan datos";
    private static final String LOG_DESCRIPTION_SUSPENSION = "[abonado: %s ; suspension: %s ]";

    private ILogCCBusiness logCCBusiness;
    private IAbonadosServicioBIBusiness abonadosServicioBIBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IOperacionesLogGEBusiness operacionesLogGEBusiness;
    private transient AbonadoServicioCalcularFecha abonadoServicioCalcularFecha;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validar(dto);

        if (dto.getIndProrrateo() == null) {
            dto.setIndProrrateo(1);
        }

        if (dto.getNumCiclosFact() == null) {
            dto.setNumCiclosFact(1l);
        }

        if (dto.getIndFacturable() == null) {
            dto.setIndFacturable(1);
        }

        configuracionServicioFacturacionIncial(dto);

        configurarValoresDefectoServicioPaquete(dto);

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }

        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }

        configurarDescuento(dto);

        dto.setFecHasta(getDefaultFecHasta(dto));

        validarSolapeDeFechas(dto);

        // Establecemos el id solo cuando hemos finalizado las validaciones
        try {
            dto.setId(getDao().exsteAbonadoServicio(dto) + 1);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Date getDefaultFecHasta(AbonadoServicioCCDTO dto) throws BusinessException, ApiException {

        if (dto.getAbonado().getFecInstalacion() != null && dto.getAbonado().getPaquete() != null && dto.getAbonado().getPaquete().getId() != null
                && dto.getFecHasta() == null) {
            Date initDate = null;
            if (dto.getFecDesde().before(dto.getAbonado().getFecInstalacion())) {
                initDate = dto.getAbonado().getFecInstalacion();
            } else {
                initDate = dto.getFecDesde();
            }

            Optional<Date> date = abonadoServicioCalcularFecha.obtenerFecha(initDate,
                    new PaqueteServicioMKDTO(dto.getAbonado().getPaquete().getId(), dto.getServicio().getId()));
            return date.orElse(dto.getFecHasta());
        }

        return dto.getFecHasta();
    }

    private void configuracionServicioFacturacionIncial(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        ServiciosMKDTO servicio = serviciosMKBusiness.findById(dto.getServicio());

        if (servicio != null && servicio.getIndFacturacion() != null
                && servicio.getIndFacturacion().getValue() == PaqueteServicioTipoFacturacion.INICIAL.value()) {
            if (dto.getNumCiclosAplicar() == null) {
                dto.setNumCiclosAplicar(1l);
            }
        } else {
            dto.setNumCiclosAplicar(null);
        }
    }

    private void configurarValoresDefectoServicioPaquete(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (StringUtils.isBlank(dto.getTxtConcepto()) || dto.getImpPrecio() == null) {
            PaqueteServicioMKDTO idPaqueteServicio = new PaqueteServicioMKDTO();
            idPaqueteServicio.setServicio(new ServiciosMKDTO(dto.getServicio().getId()));
            idPaqueteServicio.setPaquete(new PaquetesMKDTO(dto.getAbonado().getPaquete().getId()));

            PaqueteServicioMKDTO paqueteServicio = paqueteServicioMKBusiness.findById(idPaqueteServicio);

            if (StringUtils.isBlank(dto.getTxtConcepto())) {
                dto.setTxtConcepto(paqueteServicio.getServicio().getName());
            }

            if (dto.getImpPrecio() == null) {
                dto.setImpPrecio(paqueteServicio.getImpPrecio());
            }
        }
    }

    private void configurarDescuento(AbonadoServicioCCDTO dto) throws RuleException {
        if (dto.getIndTipoDescuento() == null) {
            dto.setIndTipoDescuento(TipoDescuentoServicio.SIN_DESCUENTO.getValue());
            dto.setNumDescuento(null);
        } else {
            switch (TipoDescuentoServicio.fromValue(dto.getIndTipoDescuento())) {
                case SIN_DESCUENTO:
                    dto.setNumDescuento(null);
                    break;
                case IMPORTE:
                    if (dto.getNumDescuento() == null || dto.getNumDescuento().doubleValue() <= 0 || (dto.getNumDescuento() > dto.getImpPrecio()
                            * (dto.getNumUnidades() == null ? 1d : dto.getNumUnidades().doubleValue()))) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_SERVICIO_DESCUENTO_INCORRECTO,
                                dto.getServicio().getName()));
                    }
                    break;
                case PORCENTAJE:
                    if (dto.getNumDescuento() == null || dto.getNumDescuento().doubleValue() <= 0 || dto.getNumDescuento().doubleValue() > 100) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_SERVICIO_DESCUENTO_INCORRECTO,
                                dto.getServicio().getName()));
                    }
                    break;
            }
        }
    }

    @Override
    protected void afterCreate(AbonadoServicioCCDTO dto, AbonadoServicioCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
        logDTO.setDescription(String.format("[abonado: %s servicio: %s sec: %s] ", dto.getAbonado().getId(), dto.getServicio().getId(), dto.getId()));
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name());
        logDTO.setClass(this.getClass());
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void beforeModify(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validar(dto);

        if (dto.getNumCiclosFact() == null) {
            dto.setNumCiclosFact(1l);
        }

        configuracionServicioFacturacionIncial(dto);

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }
        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }

        configurarDescuento(dto);

        validarSolapeDeFechas(dto);
    }

    @Override
    protected void afterModify(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
        logDTO.setDescription(String.format("[abonado: %s servicio: %s sec: %s] ", dto.getAbonado().getId(), dto.getServicio().getId(), dto.getId()));
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name());
        logDTO.setClass(this.getClass());
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        logCCBusiness.create(logDTO);
    }

    @Override
    public List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(AbonadoServicioCCDTO dto) throws RuleException, BusinessException {
        List<AbonadoServicioCCDTO> list = null;
        if (dto != null && dto.getAbonado() != null && dto.getAbonado().getId() != null) {
            try {
                list = getDao().obtenerServiciosVigentesAbonados(dto);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (GossanMapperException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informado el código del abonado.");
        }
        return list;
    }

    @Override
    protected void afterDelete(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        AbonadosServicioBIDTO filtro = new AbonadosServicioBIDTO();
        filtro.setCodAbonado(dto.getAbonado().getId());
        filtro.setCodServicio(dto.getServicio().getId());
        filtro.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        filtro.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));

        AbonadosServicioBIDTO toDel = abonadosServicioBIBusiness.findCCMatch(filtro);

        if (toDel == null //
                && dto.getId() != null //
                && dto.getId().intValue() == 1 //
                && dto.getAbonado() != null //
                && dto.getAbonado().getFecInstalacion() != null) {

            filtro.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getAbonado().getFecInstalacion()));
            toDel = abonadosServicioBIBusiness.findCCMatch(filtro);
        }

        if (toDel != null)
            abonadosServicioBIBusiness.delete(toDel);

        LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
        logDTO.setDescription(
                String.format("[abonadoCC: %s servicioCC: %s secCC: %s] ", dto.getAbonado().getId(), dto.getServicio().getId(), dto.getId()));

        if (toDel != null)
            logDTO.setDescription(logDTO.getDescription()
                    + String.format("[abonadoBI: %s servicioBI: %s secBI: %s] ", toDel.getCodAbonado(), toDel.getCodServicio(), toDel.getId()));
        else
            logDTO.setDescription(logDTO.getDescription() + String.format("[abonadoBI: %s servicioBI: %s secBI: %s] ", null, null, null));

        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        logDTO.setTxtDetalle(StringUtils.substring(dto.toString(), 0, 3000));
        logDTO.setClass(this.getClass());
        logCCBusiness.create(logDTO);
    }

    @Override
    public void altaSuspension(List<AbonadoServicioCCDTO> list) throws RuleException, BusinessException, ApiException {
        if (list != null && !list.isEmpty()) {
            for (AbonadoServicioCCDTO dto : list) {
                altaSuspension(dto);
            }
        }
    }

    @Override
    public void eliminarSuspensiones(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_PARAMETROS);
        }
        dto.setServicio(new ServiciosMKDTO(Constantes.SUSPENSION_ABONADO, null));
        try {
            getDao().deleteServicioAbonado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void altaSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            dto.setServicio(new ServiciosMKDTO(Constantes.SUSPENSION_ABONADO, ""));
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));

            validarSuspension(dto);

            dto.setImpPrecio(0d);
            dto.setNumCiclosAplicar(null);
            dto.setNumCiclosFact(1l);
            dto.setIndFacturable(1);
            dto.setIndProrrateo(0);

            dto.setId(nextIdSuspension(dto.getAbonado().getId()));

            if (dto.getMotivoOper() == null || dto.getMotivoOper().getId() == null) {
                dto.setObsMotivoOper(null);
            }

            try {
                doCreate(dto);
            } catch (BusinessInternalException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }

            AbonadosServicioBIDTO sbi = new AbonadosServicioBIDTO();
            sbi.setCodAbonado(dto.getAbonado().getId());
            sbi.setCodServicio(Constantes.SUSPENSION_ABONADO);
            sbi.setFecDesde(dto.getFecDesde());
            sbi.setFecHasta(dto.getFecHasta());
            sbi.setImpServicio(0d);
            sbi.setNumCiclosAplicarServicio(null);
            sbi.setNumContadorDesc(1l);
            sbi.setNumContadorOrig(1l);
            sbi.setIndProrrate(0);
            abonadosServicioBIBusiness.altaSuspension(sbi);

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
            boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

            if (activeAleaOnOff && dto.getAbonado().getCodProvision() != null) {
                altaAccionGenerica(dto);
            }

            operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ALTA_SUSPENSION);

            LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
            logDTO.setDescription(String.format(LOG_DESCRIPTION_SUSPENSION, dto.getAbonado().getId(), dto.getId()));
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ALTA_SUSPENSION.name());
            logDTO.setClass(this.getClass());
            logDTO.setTxtDetalle(StringUtils.substring(UtilsEnum.instance.toStringObject(dto), 0, 3000));
            logCCBusiness.create(logDTO);

        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private Long nextIdSuspension(Long codAbonado) throws BusinessException {
        try {
            AbonadoServicioCCDTO suspension = new AbonadoServicioCCDTO(new AbonadosCCDTO(codAbonado));
            suspension.setServicio(new ServiciosMKDTO(Constantes.SUSPENSION_ABONADO, null));
            return getDao().exsteAbonadoServicio(suspension) + 1;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void actualizarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            dto.setServicio(new ServiciosMKDTO(Constantes.SUSPENSION_ABONADO, ""));
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));

            validarSuspension(dto);

            dto.setImpPrecio(0d);
            dto.setNumCiclosAplicar(null);
            dto.setNumCiclosFact(1l);
            dto.setIndFacturable(1);
            dto.setIndProrrateo(0);

            if (dto.getMotivoOper() == null || dto.getMotivoOper().getId() == null) {
                dto.setObsMotivoOper(null);
            }

            AbonadoServicioCCDTO asccOriginal = getDao().getByIdSuspension(dto);

            try {
                doModify(dto);
            } catch (BusinessInternalException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }

            AbonadosServicioBIDTO asbiFindCCMatch = new AbonadosServicioBIDTO();
            asbiFindCCMatch.setCodAbonado(asccOriginal.getAbonado().getId());
            asbiFindCCMatch.setCodServicio(Constantes.SUSPENSION_ABONADO);
            asbiFindCCMatch.setFecDesde(asccOriginal.getFecDesde());
            asbiFindCCMatch.setFecHasta(asccOriginal.getFecHasta());

            AbonadosServicioBIDTO sbi = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);
            if (sbi != null) {
                sbi.setFecDesde(dto.getFecDesde());
                sbi.setFecHasta(dto.getFecHasta());
                sbi.setImpServicio(0d);
                sbi.setNumCiclosAplicarServicio(null);
                sbi.setNumContadorDesc(1l);
                sbi.setNumContadorOrig(1l);
                sbi.setIndProrrate(0);
                abonadosServicioBIBusiness.modificarSuspension(sbi);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Abonado Servicio BI no encontrado: " + asbiFindCCMatch.toString());
            }

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
            boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

            if (activeAleaOnOff && dto.getAbonado().getCodProvision() != null) {
                actualizarAcciones(dto);
            }

            operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.EDITAR_SUSPENSION);

            LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
            logDTO.setDescription(String.format(LOG_DESCRIPTION_SUSPENSION, dto.getAbonado().getId(), dto.getId()));
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR_SUSPENSION.name());
            logDTO.setClass(this.getClass());
            logDTO.setTxtDetalle(StringUtils.substring(UtilsEnum.instance.toStringObject(dto), 0, 3000));
            logCCBusiness.create(logDTO);

        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AbonadoServicioCCDTO> findBasic(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
        try {
            return getDao().findBasic(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void actualizarAcciones(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        eliminarAccion(dto);
        altaAccionGenerica(dto);
    }

    private void eliminarAccion(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        AccionesProgramadasPRDTO filtro = new AccionesProgramadasPRDTO();
        filtro.setTxtRequest("%\"cliente\":\"" + dto.getAbonado().getCliente().getId() + "\",\"abonado\":\"" + dto.getAbonado().getId()
                + "\",\"idserv\":\"" + dto.getId() + "\"%");
        filtro.setIndAjuste(0);
        List<AccionesProgramadasPRDTO> list = accionesProgramadasPRBusiness.find(filtro);

        // 3 posibilidades: 0 1 o 2 registros
        if (list != null && !list.isEmpty()) {
            AccionesProgramadasPRDTO accionesDesde = list.get(0);
            AccionesProgramadasPRDTO accionesHasta = null;

            if (list.size() == 2) {
                accionesHasta = list.get(1);
            }

            accionesProgramadasPRBusiness.delete(accionesDesde);
            if (accionesHasta != null) {
                accionesProgramadasPRBusiness.delete(accionesHasta);
            }

            if (accionesDesde.ejecutada() && (accionesHasta == null || !accionesHasta.ejecutada())) {
                crearAccion(dto, new Date(), TipoAccionProgramada.ACTIVAR, true);
            }
        }
    }

    private String createJSONObject(AbonadoServicioCCDTO dto) {
        return "{\"id\":\"" + (StringUtils.isBlank(dto.getIdProvision()) ? "" : dto.getIdProvision()) + "\",\"cliente\":\""
                + dto.getAbonado().getCliente().getId() + "\",\"abonado\":\"" + dto.getAbonado().getId() + "\",\"idserv\":\"" + dto.getId() + "\"}";
    }

    private void crearAccion(AbonadoServicioCCDTO dto, Date fecEjecucion, TipoAccionProgramada tp)
            throws BusinessException, RuleException, ApiException {
        this.crearAccion(dto, fecEjecucion, tp, false);
    }

    private void crearAccion(AbonadoServicioCCDTO dto, Date fecEjecucion, TipoAccionProgramada tp, boolean ajuste)
            throws BusinessException, RuleException, ApiException {
        AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
        accion.setFecEjecucion(fecEjecucion);
        accion.setFecIntro(new Date());
        accion.setIndAccion(tp.getValue());
        if (dto.getAbonado().getCodProvision() == null) {
            accion.setCodProvision(1);
        } else {
            accion.setCodProvision(dto.getAbonado().getCodProvision());
        }
        if (ajuste)
            accion.setIndAjuste(1);
        else
            accion.setIndAjuste(0);
        accion.setTxtRequest(createJSONObject(dto));
        accionesProgramadasPRBusiness.create(accion);
    }

    private void altaAccionGenerica(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, ApiException {
        crearAccion(dto, dto.getFecDesde(), TipoAccionProgramada.DESACTIVAR);
        if (dto.getFecHasta() != null) {
            crearAccion(dto, dto.getFecHasta(), TipoAccionProgramada.ACTIVAR);
        }
    }

    @Override
    public void eliminarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getId() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
            }

            dto.setServicio(new ServiciosMKDTO(Constantes.SUSPENSION_ABONADO, null));

            AbonadoServicioCCDTO asccOriginal = getDao().getByIdSuspension(dto);

            doDelete(dto);

            AbonadosServicioBIDTO asbiFindCCMatch = new AbonadosServicioBIDTO();
            asbiFindCCMatch.setCodAbonado(asccOriginal.getAbonado().getId());
            asbiFindCCMatch.setCodServicio(Constantes.SUSPENSION_ABONADO);
            asbiFindCCMatch.setFecDesde(asccOriginal.getFecDesde());
            asbiFindCCMatch.setFecHasta(asccOriginal.getFecHasta());

            AbonadosServicioBIDTO sbi = abonadosServicioBIBusiness.findCCMatch(asbiFindCCMatch);
            if (sbi != null) {
                abonadosServicioBIBusiness.eliminarSuspension(sbi);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Abonado Servicio BI no encontrado: " + asbiFindCCMatch.toString());
            }

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONOFF);
            boolean activeAleaOnOff = param != null && !StringUtils.isBlank(param.getValor());

            if (activeAleaOnOff && dto.getAbonado().getCodProvision() != null) {
                eliminarAccion(dto);
            }

            operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ELIMINAR_SUSPENSION);

            LogCCDTO logDTO = LogCCBusiness.getAbonadoASLogCCBusiness(dto.getAbonado());
            logDTO.setDescription(String.format(LOG_DESCRIPTION_SUSPENSION, dto.getAbonado().getId(), dto.getId()));
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR_SUSPENSION.name());
            logDTO.setClass(this.getClass());
            logDTO.setTxtDetalle(StringUtils.substring(UtilsEnum.instance.toStringObject(dto), 0, 3000));
            logCCBusiness.create(logDTO);

        } catch (BusinessInternalException | SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AbonadoServicioCCDTO> buscarSuspension(AbonadoServicioCCDTO dto) throws BusinessException {
        try {
            return this.getDao().obtenerSuspensiones(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GossanMapperException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    private void validarSuspension(AbonadoServicioCCDTO dto) throws BusinessException, RuleException, SQLException, GossanMapperException {
        if (dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se ha informado el código del abonado");
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_FECHA_DESDE));
        }

        if (dto.getFecHasta() != null
                && UtilsEnum.instance.limpiarFecha(dto.getFecHasta()).before(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()))) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_FECHA_DSDHASTA));
        }

        Integer solape = getDao().solapeDeFechasGenerico(dto);

        if (solape != null && solape.intValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_SOLAPE_FECHA));
        }
    }

    @Override
    public List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerTodosPorAbonado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long validarBonificaionOnly(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_PARAMETROS);
        }
        try {
            return getDao().validarBonificaionOnly(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void deleteServiciosNoVinculados(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_PARAMETROS);
        }
        try {
            getDao().deleteServiciosNoVinculados(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long obtenerCiclosPendientes(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getServicio() == null || dto.getServicio().getId() == null || dto.getAbonado() == null
                || dto.getAbonado().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_DATOS);
        try {
            return getDao().obtenerCiclosPendientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<AbonadoServicioCCDTO> findRequiredServices(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_PARAMETROS);
        }
        try {
            return getDao().findRequiredServices(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void eliminarSuspensionesVigenteYFuturas(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_DATOS);
        try {
            getDao().eliminarSuspensionesVigenteYFuturas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        abonadosServicioBIBusiness.eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO.builder().codAbonado(dto.getAbonado().getId()).build());
    }

    @Override
    public void cerrarSuspension(AbonadoServicioCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FALTAN_DATOS);
        try {
            getDao().cerrarSuspension(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        abonadosServicioBIBusiness.cerrarSuspension(AbonadosServicioBIDTO.builder().codAbonado(dto.getAbonado().getId()).build());
    }

    private void validarSolapeDeFechas(AbonadoServicioCCDTO dto) throws BusinessException, RuleException {
        try {
            if (this.getDao().solapeDeFechasGenerico(dto) > 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_SERVICIO_SOLAPE_DE_FECHA,
                        dto.getServicio().getName() != null ? dto.getServicio().getName() : dto.getServicio().getId().toString()));
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (GossanMapperException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    private void validar(AbonadoServicioCCDTO dto) throws ApiException {
        if (dto.getFecDesde() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde"));

        if (dto.getServicio() == null || dto.getServicio().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "servicio.id"));

        if (dto.getId() == null) { // Creación abonado servicio

            // Valores requeridos función configurarValoresDefectoServicioPaquete
            if ((StringUtils.isBlank(dto.getTxtConcepto()) //
                    || dto.getImpPrecio() == null) //
                    && (dto.getAbonado() == null //
                            || dto.getAbonado().getPaquete() == null //
                            || dto.getAbonado().getPaquete().getId() == null)) {

                throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "abonado.paquete.id"));
            }
        }
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setAbonadosServicioBIBusiness(IAbonadosServicioBIBusiness abonadosServicioBIBusiness) {
        this.abonadosServicioBIBusiness = abonadosServicioBIBusiness;
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    public void setAccionesProgramadasPRBusiness(IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness) {
        this.accionesProgramadasPRBusiness = accionesProgramadasPRBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setAbonadoServicioCalcularFecha(AbonadoServicioCalcularFecha abonadoServicioCalcularFecha) {
        this.abonadoServicioCalcularFecha = abonadoServicioCalcularFecha;
    }

    public void setOperacionesLogGEBusiness(IOperacionesLogGEBusiness operacionesLogGEBusiness) {
        this.operacionesLogGEBusiness = operacionesLogGEBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }
}
