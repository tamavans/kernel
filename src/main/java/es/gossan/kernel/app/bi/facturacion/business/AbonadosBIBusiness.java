package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.mapper.AbonadosBIMapper;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosDescTarifCCBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadosBIBusiness extends AdapterBasicBusiness<AbonadosBIDTO, AbonadosBIMapper> implements IAbonadosBIBusiness {

    private static final long serialVersionUID = 1818126463000425280L;

    private IAbonadosServicioBIBusiness abonadosServicioBIBusiness;
    private IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AbonadosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if ((dto.getCodPaqueteservicio() == null || dto.getCodPaqueteservicio() <= 0) && StringUtils.isBlank(dto.getCodPatrontasable())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Ni paquete ni plantarifario, no se pasa a bi");
        }

        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));

        if (dto.getCodCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Ciclo nulo!");
        }
    }

    @Override
    protected void afterCreate(AbonadosBIDTO dto, AbonadosBIDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        ClientesBIDTO cliente = new ClientesBIDTO();
        cliente.setCodCliente(dto.getCodCliente());
        cliente.setCiclo(new CiclosBIDTO(dto.getCodCiclo()));
        // cod_sec=1 -> fecha de instalación
        cliente.setFecDesde(dto.getFecDesde());
        clientesBIBusiness.generarPeriodosClienteAltaAbonado(cliente);

        // crear servicios opcionales
        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {
            for (AbonadosServicioBIDTO item : dto.getServicios()) {
                abonadosServicioBIBusiness.create(item);
            }
        }
    }

    @Override
    protected void beforeModify(AbonadosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
    }

    @Override
    protected AbonadosBIDTO doModify(AbonadosBIDTO dto) throws BusinessInternalException {
        if (dto.getFecOperacion() != null) {
            AbonadosBIDTO original = doFindById(new AbonadosBIDTO(dto.getId()));
            original.setFecHasta(dto.getFecOperacion());
            super.doModify(original);
            dto.setFecDesde(dto.getFecOperacion());
            dto.setFecHasta(null);
            dto = super.doCreate(dto);
        } else {
            dto = super.doModify(dto);
        }
        return dto;
    }

    @Override
    public void modificarFacturaInmediata(AbonadosBIDTO dto) throws BusinessException, RuleException {

        if (dto.getFactura().getIndPacobros() == 1) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_SI));
        }
        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null || dto.getFactura().getOldNumFactInterno() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            getDao().modificarFacturaInmediata(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void cambiarAbonadoCliente(AbonadosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        ClientesBIDTO cliente = new ClientesBIDTO();
        cliente.setCodCliente(dto.getCodCliente());
        cliente.setFecDesde(dto.getFecDesde());
        cliente.setCiclo(new CiclosBIDTO(dto.getCodCiclo()));
        clientesBIBusiness.generarPeriodosClienteCambioAbonado(cliente);
    }

    /**
     * Recupera la última entrada en bi y la pone a baja, a los servicios opcionales con mayor codsec no terminados antes de la baja, se les aplcia.
     */
    @Override
    public void baja(AbonadosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            // obtener el codsec minimo "vigente" al que se le aplica la baja el resto será eliminado.
            dto.setCodSec(getDao().consultaAbonadoVigenteFecBaja(dto));
            dto.setIndActuacion(IndicadorActuacion.BAJA_ABONADO.getValue());
            AbonadosBIDTO original = doFindById(dto);
            if (original != null) {
                dto.setIndActuacionOld(original.getIndActuacion() != null ? original.getIndActuacion() : 0);
            } else {
                dto.setIndActuacionOld(0);
            }
            getDao().baja(dto);

            if (!dto.getCodSec().equals(getDao().maxCodSec(dto))) {
                // eliminamos las versiones extras
                getDao().deletePostBajaLogica(dto);
                getDao().eliminarAbonadosDescTarif(dto);
            }
            abonadosServicioBIBusiness.deleteServiciosNoVinculados(new AbonadosServicioBIDTO().setCodAbonadoObject(dto.getId()));

        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }
    }

    @Override
    public void rehabilitar(AbonadosBIDTO dto) throws BusinessException {

        ClientesBIDTO cliente = new ClientesBIDTO();
        cliente.setId(dto.getCodCliente());
        cliente.setFecDesde(dto.getFecDesde());
        cliente.setCiclo(new CiclosBIDTO(dto.getCodCiclo()));

        clientesBIBusiness.marcarClienteNoFacturado(cliente);

        // obtenemos el último abonado y si no tiene fec hasta informamos la fecha hasta. Nunca debería ser el caso
        AbonadosBIDTO original;
        try {
            original = doFindById(dto);

            if (original.getFecHasta() == null) {
                original.setFecHasta(dto.getFecDesde());
                try {
                    getDao().modificarFechaHasta(original);
                } catch (Exception ex) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
                }
            }

            Long codSecOriginal = original.getCodSec();
            Long codSecNuevo = null;
            // preparamos el abonado
            original.setFecDesde(dto.getFecDesde());
            original.setFecHasta(null);
            original.setFactura(new FacturaBIDTO());
            original.setIndActuacion(dto.getIndActuacion());
            doCreate(original);
            original = doFindById(dto);
            codSecNuevo = original.getCodSec();

            abonadosServicioBIBusiness.rehaiblitarProrrateo(new AbonadosServicioBIDTO().setCodAbonadoObject(dto.getId()));

            // rehabilitar descuentos tarifarios
            List<AbonadosDescTarifCCDTO> list = abonadosDescTarifCCBusiness
                    .find(new AbonadosDescTarifCCDTO(new AbonadosCCDTO(dto.getId(), codSecOriginal), null));
            if (list != null && !list.isEmpty()) {
                for (AbonadosDescTarifCCDTO descuento : list) {
                    descuento.getAbonado().setCodSec(codSecNuevo);
                    abonadosDescTarifCCBusiness.create(descuento);
                }
            }
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void anularBaja(AbonadosBIDTO dto) throws BusinessException {

        try {
            AbonadosBIDTO anulaBaja = doFindById(dto);
            anulaBaja.setFecHasta(null);
            anulaBaja.setIndActuacion(
                    anulaBaja.getIndActuacionOld() != null ? anulaBaja.getIndActuacionOld() : IndicadorActuacion.ANULAR_BAJA_ABONADO.getValue());
            getDao().anularBaja(anulaBaja);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void desinstalar(AbonadosBIDTO dto) throws BusinessException, RuleException {
        // tiene histórico
        Long count;
        try {
            count = getDao().versiones(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (count != null) {
            if (count > 1) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_DESINSTALAR_VALIDAR_VERSIONES));
            }
            if (count == 1) {
                // tiene facturado...
                try {
                    count = getDao().facturado(dto);
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
                if (count != null && count > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_DESINSTALAR_VALIDAR_FACTURADO));
                }

                // borramos el abonado en bi y los opcionales
                try {
                    getDao().eliminarPorDesinstalacion(dto);
                    abonadosServicioBIBusiness.eliminarPorAbonado(new AbonadosServicioBIDTO().setCodAbonadoObject(dto.getId()));
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            }
        }
    }

    @Override
    protected void afterFindById(AbonadosBIDTO dto) throws RuleException, BusinessException {
        // No queremos que lance error si no hay resultado
    }

    public void setAbonadosServicioBIBusiness(IAbonadosServicioBIBusiness abonadosServicioBIBusiness) {
        this.abonadosServicioBIBusiness = abonadosServicioBIBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setAbonadosDescTarifCCBusiness(IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness) {
        this.abonadosDescTarifCCBusiness = abonadosDescTarifCCBusiness;
    }
}