package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBICriteriaDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ModoFacturaEnum;
import es.gossan.common.dto.app.co.cobros.DatosGeneralesCODTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.app.co.cobros.business.IDatosGeneralesCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;
import es.gossan.kernel.system.ssh.ISSHBusiness;
import jakarta.annotation.PostConstruct;

public class FacturaInmediataDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = LoggerFactory.getLogger(FacturaInmediataDevolucionDecorator.class);
    private static final String NUM_FACTURA = "#NUM_FACTURA#";

    private ISSHBusiness sshBusiness;
    private IDatosGeneralesCOBusiness datosGeneralesCOBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IUtilsMessages utilsMessages;

    private Long codConcepto = null;
    private String descConcepto = null;
    private Double importeDevolucion = null;
    private Long indFormaPago = null;
    private boolean checkUpCachem = false;

    @PostConstruct
    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_FACTURA_INMEDIATA_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected void comprobarRequisitosDecorador(DevolucionDTO dto) throws RuleException {
        if (!checkUpCachem) {
            if (!facturaBIBusiness.comprobarEstadoProceso()) {
                facturaBIBusiness.arrancarProceso();
            }
            if (!sshBusiness.comprobarEstadoProceso()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_PROCESO_ESTADO_ERROR));
            }
            checkUpCachem = true;
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException {

        ErroresRecepcionCSBDTO error = null;
        FacturaBIDTO fd = new FacturaBIDTO();
        checkUpCachem = false;

        if (dto.getCartera() != null && dto.getCartera().getId() != null) {
            try {
                FacturaConceptoBIDTO concepto = new FacturaConceptoBIDTO();
                concepto.setCodConcepto(codConcepto);
                if (dto.getCartera().getFactura() != null && !StringUtils.isBlank(dto.getCartera().getFactura().getNumFactura())) {
                    concepto.setDesConcepto(StringUtils.replaceOnce(descConcepto, NUM_FACTURA, dto.getCartera().getFactura().getNumFactura()));
                }

                if (!StringUtils.isBlank(concepto.getDesConcepto()) && concepto.getCodConcepto() != null) {
                    ClientesBIDTO bcliente = clientesBIBusiness.findById(new ClientesBIDTO(dto.getCartera().getCodCliente()));

                    if (indFormaPago != null) {
                        bcliente.setFormapago(formasPagoCOBusiness.findById(new FormaPagoCODTO(indFormaPago)));

                        if (bcliente.getFormapago().getCodN19().getValue() <= 0) {
                            bcliente.setTxtNumformatopago(null);
                        }
                    }

                    fd.setCodCliente(dto.getCartera().getId());
                    fd.setId(null);
                    fd.setNumFactura(null);
                    fd.setFecVencimiento(new Date());
                    fd.setFecEmision(new Date());
                    fd.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
                    List<FacturaConceptoBIDTO> c = new ArrayList<>();
                    concepto.setFactura(fd);
                    concepto.setNumUnidades(1d);
                    concepto.setImpConcepto(importeDevolucion);
                    c.add(concepto);
                    Long numf = facturaBIBusiness.crearFactura(bcliente, fd, c, LogCCBusiness.OPERACION.CREAR_FACTURA).getResult().getId();
                    if (numf != null) {
                        fd.setId(numf);
                        fd.setConceptos(c);
                        try {
                            UtilsEnum.instance.sleep(1000);
                            List<DatosGeneralesCODTO> listDatosGenerales = datosGeneralesCOBusiness.findAll(null);
                            if (listDatosGenerales.get(0).getIndRemesarDevN19() == 0) {
                                facturaBIBusiness.pasoACobros(new FacturaBICriteriaDTO(numf), null);
                            } else {
                                facturaBIBusiness.pasoACobros(new FacturaBICriteriaDTO(numf));
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                            error = new ErroresRecepcionCSBDTO();
                            error.setNombre(dto.getNombre());
                            error.setCodigo(dto.getRefInterna());
                            error.setDetalleError(
                                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_FACTURA_PASO_COBRO_ERR));
                        }
                    } else {
                        error = new ErroresRecepcionCSBDTO();
                        error.setNombre(dto.getNombre());
                        error.setCodigo(dto.getRefInterna());
                        error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_FACTURA_ERR));
                    }

                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                error = new ErroresRecepcionCSBDTO();
                error.setNombre(dto.getNombre());
                error.setCodigo(dto.getRefInterna());
                error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_FACTURA_ERR));
            }
        }

        return error;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_FI_CONCEPTO, paramFilters);
            codConcepto = Long.parseLong(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_FI_CONCEPTO_DESC, paramFilters);
            descConcepto = StringUtils.trim(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_FI_IMPORTE, paramFilters);
            importeDevolucion = Double.parseDouble(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_FI_FPAGO, paramFilters);
            indFormaPago = Long.parseLong(param.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }
}
