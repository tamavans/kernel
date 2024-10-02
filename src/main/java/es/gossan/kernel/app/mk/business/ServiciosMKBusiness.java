package es.gossan.kernel.app.mk.business;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IDatosGeneralesBIBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.mk.mapper.ServiciosMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServiciosMKBusiness extends AdapterBasicBusiness<ServiciosMKDTO, ServiciosMKMapper> implements IServiciosMKBusiness {

    private static final long serialVersionUID = 2475513908939583331L;

    private static final Logger logger = LoggerFactory.getLogger(ServiciosMKBusiness.class);

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String FEC_DESDE = "fecDesde";
    private static final String PRODUCTO = "producto";
    private static final String PRODUCTO_ID = "producto.id";
    private static final String IND_ADELANTADO = "IndAdelantado";
    private static final String COD_GRUPO_SERVICIO = "codGrupoServicio";
    private static final String IND_FACTURACION = "indFacturacion";
    private static final String IND_PROVISIONABLE = "indProvisonable";
    private static final String IND_VISIBLE_FACTURA = "indVisibleFactura";

    private static final String TOKEN_MONTH = "%MONTH%";
    private static final String TOKEN_MONTH3 = "%MONTH3%";
    private static final String TOKEN_TXT_TERMINAL = "%TXT_TERMINAL%";

    private IConceptosBIBusiness conceptosBIBusiness;
    private IDatosGeneralesBIBusiness datosGeneralesBIBusiness;
    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        DatosGeneralesBIDTO datosGenerales = null;

        validar(dto);

        datosGenerales = datosGeneralesBIBusiness.obtenerDatosGenerales();

        crearConceptos(dto, datosGenerales);

        Long codCtacontable = null;
        if (dto.getCodCtacontable() != null) {
            codCtacontable = dto.getCodCtacontable();
        } else {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CTA_CONTABLE_DEFECTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    codCtacontable = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    codCtacontable = null;
                    logger.warn(ex.getMessage());
                }
            }
        }

        dto.getConceptoCargo().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoCargo());

        dto.getConceptoCargoDevolucion().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoCargoDevolucion().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoCargoDevolucion());

        dto.getConceptoDescuento().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoDescuento().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoDescuento());

        dto.getConceptoDescuentoDevolucion().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoDescuentoDevolucion().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoDescuentoDevolucion());

        dto.setIndProvisonable(false);

        if (dto.getIndVisibleFactura() == null) {
            dto.setIndVisibleFactura(false);
        }
    }

    @Override
    protected void beforeModify(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);

        if (dto.getIndProvisonable() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, IND_PROVISIONABLE);
        if (dto.getIndVisibleFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, IND_VISIBLE_FACTURA);

        ServiciosMKDTO dtoOld = this.findById(dto);

        if (dto.getConceptoCargo() == null) {
            dto.setConceptoCargo(dtoOld.getConceptoCargo());
        }

        if (dto.getConceptoDescuento() == null) {
            dto.setConceptoDescuento(dtoOld.getConceptoDescuento());
        }

        if (dto.getConceptoCargoDevolucion() == null) {
            dto.setConceptoCargoDevolucion(dtoOld.getConceptoCargoDevolucion());
        }

        if (dto.getConceptoDescuentoDevolucion() == null) {
            dto.setConceptoDescuentoDevolucion(dtoOld.getConceptoDescuentoDevolucion());
        }
    }

    @Override
    protected void afterModify(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        boolean modificado = false;

        for (ConceptosBIDTO concepto : Arrays.asList(dto.getConceptoCargo(), dto.getConceptoDescuento(), dto.getConceptoCargoDevolucion(),
                dto.getConceptoDescuentoDevolucion())) {
            modificado = false;

            boolean actualizarNombres = !StringUtils.isBlank(dto.getOldName())
                    && !StringUtils.equalsIgnoreCase(dto.getName().trim(), dto.getOldName().trim());
            if (concepto != null && concepto.getId() != null) {
                concepto = conceptosBIBusiness.findById(concepto);

                if (dto.getCodCtacontable() != null && dto.getCodCtacontable().longValue() > 0) {
                    concepto.setCodCtacontable(dto.getCodCtacontable());
                    modificado = true;
                }

                if (dto.getIndAdelantado() != null
                        && (concepto.getIndAdelantado() == null || !dto.getIndAdelantado().getValue().equals(concepto.getIndAdelantado()))) {
                    concepto.setIndAdelantado(dto.getIndAdelantado().getValue().longValue());
                    modificado = true;
                }

                if (dto.getIndFacturacion() != null && dto.getIndFacturacion().getValue() == 1) {
                    if (Boolean.TRUE.equals(dto.getAnadirEtiquetaMes())) {
                        if (!StringUtils.contains(concepto.getName(), TOKEN_MONTH)) {
                            concepto.setName(concepto.getName().trim() + " " + TOKEN_MONTH);
                            modificado = true;
                        }
                    } else {
                        if (StringUtils.contains(concepto.getName(), TOKEN_MONTH)) {
                            concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH, StringUtils.EMPTY).trim());
                            modificado = true;
                        }
                    }

                    if (Boolean.TRUE.equals(dto.getAnadirEtiquetaTriMes())) {
                        if (!StringUtils.contains(concepto.getName(), TOKEN_MONTH3)) {
                            concepto.setName(concepto.getName().trim() + " " + TOKEN_MONTH3);
                            modificado = true;
                        }
                    } else {
                        if (StringUtils.contains(concepto.getName(), TOKEN_MONTH3)) {
                            concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH3, StringUtils.EMPTY).trim());
                            modificado = true;
                        }
                    }
                } else {
                    // eliminamos la etiqueta
                    if (StringUtils.contains(concepto.getName(), TOKEN_MONTH)) {
                        concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH, StringUtils.EMPTY).trim());
                        modificado = true;
                    }

                    // eliminamos la etiqueta
                    if (StringUtils.contains(concepto.getName(), TOKEN_MONTH3)) {
                        concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH3, StringUtils.EMPTY).trim());
                        modificado = true;
                    }
                }

                if (Boolean.TRUE.equals(dto.getAnadirEtiquetaAbonado())) {
                    if (!StringUtils.contains(concepto.getName(), TOKEN_TXT_TERMINAL)) {
                        concepto.setName(concepto.getName().trim() + " " + TOKEN_TXT_TERMINAL);
                        modificado = true;
                    }
                } else {
                    if (StringUtils.contains(concepto.getName(), TOKEN_TXT_TERMINAL)) {
                        concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_TXT_TERMINAL, StringUtils.EMPTY).trim());
                        modificado = true;
                    }
                }

                if (actualizarNombres && StringUtils.containsIgnoreCase(concepto.getName(), dto.getOldName())) {
                    concepto.setName(StringUtils.replaceOnce(concepto.getName(), dto.getOldName().trim(), dto.getName().trim()).trim());
                    modificado = true;
                }

                if (modificado) {
                    conceptosBIBusiness.actualizarPorServicio(concepto);
                }
            }

            if (dto.getProducto() != null && dto.getProducto().getId() != null
                    && (concepto.getProducto() == null || !dto.getProducto().getId().equals(concepto.getProducto().getId()))) {
                concepto.setProducto(dto.getProducto());
                conceptosBIBusiness.actualizarProducto(concepto);
            }
        }
    }

    private void validar(ServiciosMKDTO dto) throws ApiException {

        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, NAME);
        if (dto.getFecDesde() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, FEC_DESDE);
        if (dto.getProducto() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, PRODUCTO);
        if (dto.getProducto().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, PRODUCTO_ID);
        if (dto.getIndAdelantado() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, IND_ADELANTADO);
        if (dto.getCodGrupoServicio() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, COD_GRUPO_SERVICIO);
        if (dto.getIndFacturacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, IND_FACTURACION);

        dto.setName(StringUtils.trim(dto.getName()));
    }

    private void crearConceptos(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {
        setConceptoCargo(dto, datosGenerales);
        setConceptoDevolucionCargo(dto, datosGenerales);
        setConceptoDescuentoCargo(dto, datosGenerales);
        setConceptoDevolucionDescuentoCargo(dto, datosGenerales);
    }

    private void setConceptoCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {
        ConceptosBIDTO concepto = new ConceptosBIDTO();
        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaMes())) {
            if (dto.getName().trim().length() > 92) {
                concepto.setName(dto.getName().trim().substring(0, 92) + " " + TOKEN_MONTH);
            } else {
                concepto.setName(dto.getName().trim() + " " + TOKEN_MONTH);
            }
        } else {
            concepto.setName(dto.getName());
        }

        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaTriMes())) {
            if (dto.getName().trim().length() > 92) {
                concepto.setName(dto.getName().trim().substring(0, 92) + " " + TOKEN_MONTH3);
            } else {
                concepto.setName(dto.getName().trim() + " " + TOKEN_MONTH3);
            }
        }

        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaAbonado())) {
            if (dto.getName().trim().length() > 92) {
                concepto.setName(concepto.getName().trim().substring(0, 92) + " " + TOKEN_TXT_TERMINAL);
            } else {
                concepto.setName(concepto.getName().trim() + " " + TOKEN_TXT_TERMINAL);
            }
        }

        concepto.setProducto(dto.getProducto());

        // 1 Cargo a cliente debe pagar
        // 3, --Cargo; 2 - descuento
        concepto.setTipConcepto(dto.getTipoConcepto().getValue().longValue());
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) {
            concepto.setIndDebe(1l);// El cliente paga
        } else {
            // 0 Se Abona al cliente
            concepto.setIndDebe(0l);
        }

        concepto.setTipConcepto(TipoConceptoEnum.CARGOS.getValue().longValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        concepto.setIndAdelantado(dto.getIndAdelantado().getValue().longValue()); // modo cobro
        concepto.setConceptoCobros(
                new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                        : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        GRPServicioConceptoDTO grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));
        dto.setConceptoCargo(concepto);
    }

    private void setConceptoDevolucionCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {
        ConceptosBIDTO concepto = new ConceptosBIDTO();
        concepto.setName(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DEVOLUCION_CARGO, dto.getName()));
        if (concepto.getName().trim().length() > 100) {
            concepto.setName(concepto.getName().trim().substring(0, 99));
        }
        concepto.setProducto(dto.getProducto());

        // 3, --Cargo; 2 - descuento
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) {
            concepto.setIndDebe(0l);
        } else {
            // 0 Abono ; 1 Cargo a cliente (debe pagarnos)
            concepto.setIndDebe(1l);
        }

        concepto.setTipConcepto(TipoConceptoEnum.CARGOS.getValue().longValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        concepto.setIndAdelantado(dto.getIndAdelantado().getValue().longValue()); // modo cobro
        concepto.setConceptoCobros(
                new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                        : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        GRPServicioConceptoDTO grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));

        dto.setConceptoCargoDevolucion(concepto);
    }

    private void setConceptoDescuentoCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {
        ConceptosBIDTO concepto = new ConceptosBIDTO();
        concepto.setName(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO, dto.getName()));
        if (concepto.getName().trim().length() > 100) {
            concepto.setName(concepto.getName().trim().substring(0, 99));
        }
        concepto.setProducto(dto.getProducto());

        // 3, --Cargo; 2 - descuento
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) {
            concepto.setIndDebe(0l);
        } else {
            // 0 Abono ; 1 Cargo a cliente (debe pagarnos)
            concepto.setIndDebe(1l);
        }

        concepto.setTipConcepto(TipoConceptoEnum.DESCUENTO.getValue().longValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        concepto.setIndAdelantado(dto.getIndAdelantado().getValue().longValue()); // modo cobro
        concepto.setConceptoCobros(
                new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                        : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        GRPServicioConceptoDTO grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));

        dto.setConceptoDescuento(concepto);
    }

    private void setConceptoDevolucionDescuentoCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {
        ConceptosBIDTO concepto = new ConceptosBIDTO();
        concepto.setName(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO_DEV, dto.getName()));
        if (concepto.getName().trim().length() > 100) {
            concepto.setName(concepto.getName().trim().substring(0, 99));
        }
        concepto.setProducto(dto.getProducto());

        // 3, --Cargo; 2 - descuento
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) {
            concepto.setIndDebe(1l);
        } else {
            // 0 Abono ; 1 Cargo a cliente (debe pagarnos)
            concepto.setIndDebe(0l);
        }

        concepto.setTipConcepto(TipoConceptoEnum.DESCUENTO.getValue().longValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        concepto.setIndAdelantado(dto.getIndAdelantado().getValue().longValue()); // modo cobro
        concepto.setConceptoCobros(
                new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                        : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        GRPServicioConceptoDTO grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));

        dto.setConceptoDescuentoDevolucion(concepto);
    }

    @Override
    public void modifyAll(List<ServiciosMKDTO> servicios) throws RuleException, BusinessException, ApiException {
        if (servicios != null && !servicios.isEmpty()) {
            for (ServiciosMKDTO item : servicios) {
                modify(item);
            }
        }
    }

    @Override
    public List<String> obtenerPaquetes(ServiciosMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0001);
        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0002, ID);
        if (dto.getId().longValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0005, ID);

        try {
            return getDao().obtenerPaquetes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void afterFindById(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);
    }

    @Override
    public List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0023, GenericErrorEnum.ERROR_0001);

        try {
            return getDao().obtenerServiciosVigentes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws BusinessException {
        try {
            return getDao().obtenerServiciosSinAsignar();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void beforeDelete(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
    }

    @Override
    protected void afterDelete(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        CuadrantesDescuentoMKDTO c = new CuadrantesDescuentoMKDTO();
        c.setServicio(dto);
        cuadrantesDescuentoMKBusiness.eliminarPorServicio(c);

        if (dto.getConceptoCargo() != null && dto.getConceptoCargo().getId() != null && !conceptosBIBusiness.enUso(dto.getConceptoCargo()))
            conceptosBIBusiness.delete(dto.getConceptoCargo());

        if (dto.getConceptoCargoDevolucion() != null && dto.getConceptoCargoDevolucion().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoCargoDevolucion()))
            conceptosBIBusiness.delete(dto.getConceptoCargoDevolucion());

        if (dto.getConceptoDescuento() != null && dto.getConceptoDescuento().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoDescuento()))
            conceptosBIBusiness.delete(dto.getConceptoDescuento());

        if (dto.getConceptoDescuentoDevolucion() != null && dto.getConceptoDescuentoDevolucion().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoDescuentoDevolucion()))
            conceptosBIBusiness.delete(dto.getConceptoDescuentoDevolucion());

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription("Servicio [id: " + dto.getId() + "] ");
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR_SERVICIO.name());
        logDTO.setTxtDetalle(UtilsEnum.instance.toStringObject(dto, false));
        logDTO.setClass(ServiciosMKBusiness.class);
        logCCBusiness.create(logDTO);
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setDatosGeneralesBIBusiness(IDatosGeneralesBIBusiness datosGeneralesBIBusiness) {
        this.datosGeneralesBIBusiness = datosGeneralesBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public final void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }
}
