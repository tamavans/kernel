package es.gossan.kernel.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.common.dto.app.cc.abonados.TipoDescuentoServicio;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.mapper.AbonadosBIMapper;
import es.gossan.kernel.app.bi.facturacion.mapper.AbonadosServicioBIMapper;
import es.gossan.kernel.app.cc.abonados.business.AbonadoServicioCalcularFecha;
import es.gossan.kernel.app.mk.business.IServiciosMKBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadosServicioBIBusiness extends AdapterBasicBusiness<AbonadosServicioBIDTO, AbonadosServicioBIMapper>
        implements IAbonadosServicioBIBusiness {

    private static final long serialVersionUID = 2782134382581183899L;

    private IServiciosMKBusiness serviciosMKBusiness;
    private AbonadoServicioCalcularFecha abonadoServicioCalcularFecha;
    private AbonadosBIMapper abonadosBIDAO;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AbonadosServicioBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getNumContadorDesc() == null) {
            dto.setNumContadorDesc(1l);
        }

        if (dto.getNumContadorOrig() == null) {
            dto.setNumContadorOrig(1l);
        }

        // / este codigo debe ser igual en cc
        ServiciosMKDTO servicio = serviciosMKBusiness.findById(new ServiciosMKDTO(dto.getCodServicio(), null));

        if (servicio != null && servicio.getIndFacturacion() != null && servicio.getIndFacturacion().getValue() == 0) {
            // Alta
            if (dto.getNumCiclosAplicarServicio() == null) {
                dto.setNumCiclosAplicarServicio(1l);
            }
        } else {
            dto.setNumCiclosAplicarServicio(null);
        }

        dto.setIndProrrate(1); // valor por defecto.

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }
        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }
        if (dto.getIndTipoDescuento() == null) {
            dto.setIndTipoDescuento(TipoDescuentoServicio.SIN_DESCUENTO.getValue());
            dto.setNumDescuento(null);
        } else {
            if (TipoDescuentoServicio.fromValue(dto.getIndTipoDescuento()) == TipoDescuentoServicio.SIN_DESCUENTO) {
                dto.setNumDescuento(null);
            }
        }

        if (dto.getFecHasta() == null) {
            dto.setFecHasta(getDefaultFecHasta(dto));
        }
    }

    private Date getDefaultFecHasta(AbonadosServicioBIDTO dto) throws BusinessException, ApiException {
        try {

            AbonadosBIDTO abonado = abonadosBIDAO.getById(new AbonadosBIDTO(dto.getCodAbonado()));

            Optional<Date> fecHasta = abonadoServicioCalcularFecha.obtenerFecha(dto.getFecDesde(),
                    new PaqueteServicioMKDTO(abonado.getCodPaqueteservicio(), dto.getCodServicio()));
            return fecHasta.orElse(dto.getFecHasta());

        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeModify(AbonadosServicioBIDTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (dto.getNumContadorDesc() == null) {
            dto.setNumContadorDesc(1l);
        }

        if (dto.getNumContadorOrig() == null) {
            dto.setNumContadorOrig(1l);
        }

        // / este codigo debe ser igual en cc
        ServiciosMKDTO servicio = serviciosMKBusiness.findById(new ServiciosMKDTO(dto.getCodServicio(), null));
        if (servicio != null && servicio.getIndFacturacion() != null && servicio.getIndFacturacion().getValue() == 0) {
            // Alta
            if (dto.getNumCiclosAplicarServicio() == null) {
                dto.setNumCiclosAplicarServicio(1l);
            }
        } else {
            dto.setNumCiclosAplicarServicio(null);
        }

        if (dto.getFecDesde() != null) {
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        }
        if (dto.getFecHasta() != null) {
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
        }
        if (dto.getIndTipoDescuento() == null) {
            dto.setIndTipoDescuento(TipoDescuentoServicio.SIN_DESCUENTO.getValue());
            dto.setNumDescuento(null);
        } else {
            if (TipoDescuentoServicio.fromValue(dto.getIndTipoDescuento()) == TipoDescuentoServicio.SIN_DESCUENTO) {
                dto.setNumDescuento(null);
            }
        }
    }

    @Override
    protected void beforeDelete(AbonadosServicioBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getCodAbonado() == null || dto.getCodSec() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    @Override
    protected void beforeFindById(AbonadosServicioBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    @Override
    public List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().findSinCodSec(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Al rehabilitar activa el indprorreto de los opcionales con fecha vigente para que se facture segun corresponda.
     * 
     * @param dto
     * @throws BusinessException
     */
    @Override
    public void rehaiblitarProrrateo(AbonadosServicioBIDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().updateRehabilitacionProrrateo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void altaSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null || dto.getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {

            if (dto.getFecDesde() != null) {
                dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            }
            if (dto.getFecHasta() != null) {
                dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
            }

            dto.setCodServicio(Constantes.SUSPENSION_ABONADO);
            dto.setImpServicio(0d);
            dto.setNumCiclosAplicarServicio(null);
            dto.setNumContadorDesc(1l);
            dto.setNumContadorOrig(1l);
            dto.setIndProrrate(0);

            doCreate(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void modificarSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null || dto.getCodServicio() == null || dto.getFecDesde() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            if (dto.getFecDesde() != null) {
                dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
            }
            if (dto.getFecHasta() != null) {
                dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
            }
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void eliminarSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null || dto.getCodServicio() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            doDelete(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void cerrarSuspension(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().cerrarSuspension(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().eliminarPorAbonado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().deleteServiciosNoVinculados(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public AbonadosServicioBIDTO findCCMatch(AbonadosServicioBIDTO dto) throws BusinessException {

        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null || dto.getFecDesde() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        try {
            List<AbonadosServicioBIDTO> list = getDao().findCCMatch(dto);
            if (list != null && !list.isEmpty())
                return list.get(0);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return null;
    }

    @Override
    public void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().eliminarSuspensionesVigenteYFuturas(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Boolean existeServicioYNoBaja(AbonadosServicioBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodServicio() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(Constantes.BusinessExceptionCause.FALTAN_PARAMETROS));
        }
        try {
            return getDao().existeServicioYNoBaja(dto) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto)));
        }

    }

    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    public void setAbonadoServicioCalcularFecha(AbonadoServicioCalcularFecha abonadoServicioCalcularFecha) {
        this.abonadoServicioCalcularFecha = abonadoServicioCalcularFecha;
    }

    public void setAbonadosBIDAO(AbonadosBIMapper abonadosBIDAO) {
        this.abonadosBIDAO = abonadosBIDAO;
    }
}
