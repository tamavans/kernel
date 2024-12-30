package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.bi.facturacion.business.CodigosDesaplicado;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

public class Devolucion implements IDevolucionesBancarias {

    private static final Logger logger = LoggerFactory.getLogger(Devolucion.class);

    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IUtilsMessages utilsMessages;

    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        if (dto.getFecha() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_FECHA_NULA));
        }

        if (Boolean.TRUE.equals(dto.getContexto().getValidateCodRemesa()) && dto.getCodRemesa() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_COD_REMESA_VACIO));
        }

        if (Boolean.TRUE.equals(dto.getContexto().getValidateRefereciaSEPA()) && StringUtils.isBlank(dto.getMandato())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_REF_SEPA_VACIO));
        }

        dto.setNumFactura(StringUtils.trim(dto.getNumFactura()));
        dto.setRefInterna(StringUtils.trim(dto.getRefInterna()));
    }

    @Override
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        IntroCarteraCODTO intro = null;
        ErroresRecepcionCSBDTO error = null;

        intro = obtenerMovimientoPago(dto);

        error = validarMovimientoADesaplicar(dto, intro);

        if (error == null) {
            desaplicarMovimiento(dto, intro);
        }

        return error;
    }

    private IntroCarteraCODTO obtenerMovimientoPago(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        List<IntroCarteraCODTO> elist = null;
        IntroCarteraCODTO intro = null;
        try {
            elist = introCarteraCOBusiness.findPagoRemesa(new IntroCarteraCODTO().setCodIntroCarteraObject(Long.parseLong(dto.getRefInterna())));
        } catch (NumberFormatException ex) {
            elist = null;
        }

        // 1 Obtener el registro co intro cartera
        if (elist != null && !elist.isEmpty()) {
            intro = elist.get(0);
        } else {
            if (!StringUtils.isBlank(dto.getNumFactura())) {
                intro = new IntroCarteraCODTO();
                intro.setCodIntroCartera(null);
                intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PAGO_BANCARIO.getValue());
                intro.setMaxFecIntro(Boolean.TRUE);
                intro.setFactura(new FacturaBIDTO());
                // FACTURA NUM: 001062 FECHA: 01/02/20 14
                intro.getFactura().setNumFactura(dto.getNumFactura());
                elist = introCarteraCOBusiness.find(intro);
                intro = null;
                if (elist != null && !elist.isEmpty()) {
                    intro = elist.get(0);
                    dto.setRefInterna(String.valueOf(intro.getCodIntroCartera()));
                }
            }
        }

        return intro;
    }

    private ErroresRecepcionCSBDTO validarMovimientoADesaplicar(DevolucionDTO dto, IntroCarteraCODTO intro) {
        ErroresRecepcionCSBDTO error = null;
        if (intro == null) {
            error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_GET_N19_CSB_NO_ENCONTRADO));
        } else {

            if (Boolean.TRUE.equals(dto.getContexto().getValidateCodRemesa())
                    && (dto.getCodRemesa() == null || intro.getCodRemesa() == null || !intro.getCodRemesa().equals(dto.getCodRemesa()))) {
                error = new ErroresRecepcionCSBDTO();
                error.setNombre(dto.getNombre());
                error.setCodigo(dto.getRefInterna());
                error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_INTRO_CARTERA_COD_REMESA_NO_IGUALES));
            } else {
                if (Boolean.TRUE.equals(dto.getContexto().getValidateRefereciaSEPA())
                        && !StringUtils.equalsIgnoreCase(intro.getMandato(), dto.getMandato())) {
                    error = new ErroresRecepcionCSBDTO();
                    error.setNombre(dto.getNombre());
                    error.setCodigo(dto.getRefInterna());
                    error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_INTRO_CARTERA_MANDATO_NO_IGUALES));
                } else {
                    if (!StringUtils.equalsIgnoreCase(intro.getTxtNumformatopago(), dto.getIban())) {
                        error = new ErroresRecepcionCSBDTO();
                        error.setNombre(dto.getNombre());
                        error.setCodigo(dto.getRefInterna());
                        error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_INTRO_CARTERA_IBAN_NO_IGUALES));
                    }
                }
            }
        }
        return error;
    }

    private void desaplicarMovimiento(DevolucionDTO dto, IntroCarteraCODTO intro) throws BusinessException, RuleException, ApiException {
        if (intro.getIndDesaplicado() == null || intro.getIndDesaplicado() <= 0) {
            intro.setIndDesaplicado(obtenerCodigoMotivo(dto));

            CollectionsCODTO collec = new CollectionsCODTO();
            collec.setIndDesaplicacion(obtenerCodigoMotivo(dto));
            collec.setFecDesaplicacion(dto.getFecha());
            collec.setCodIntroCartera(intro.getId());
            collec.setTxtObservaciones(dto.getContexto().getFileName());
            collec.setCheckBloqueaoCliente(false);

            Long idCartera = collectionCOBusiness.desaplicarPago(collec);
            if (idCartera > 0) {
                carteraCOBusiness.updateFechaGeneracionCartera(new CarteraCODTO().setIdObject(idCartera));
                dto.setCartera(carteraCOBusiness.findById(new CarteraCODTO().setIdObject(idCartera)));
            } else {
                logger.info(new StringBuilder(">>>> PAGO DESPALICADO : [").append(dto.getRefInterna()).append("] ######").toString());
            }
        } else {
            logger.info(new StringBuilder(">>>> PAGO DESPALICADO : [").append(dto.getRefInterna()).append("] ######").toString());
        }
    }

    private long obtenerCodigoMotivo(DevolucionDTO dto) {
        if (!StringUtils.isBlank(dto.getMotivo())) {
            if (StringUtils.equalsIgnoreCase("AC01", dto.getMotivo())) {
                return CodigosDesaplicado.IBAN_INCORRECTO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("AC04", dto.getMotivo())) {
                return CodigosDesaplicado.NO_DOMICILIADO_OCC.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("AC06", dto.getMotivo())) {
                return CodigosDesaplicado.CUENTA_BLQ.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("AG01", dto.getMotivo())) {
                // AG01 20
                return CodigosDesaplicado.NO_ADMITE_ADEUDO_DIRECTO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("AG02", dto.getMotivo())) {
                // AG02 28
                return CodigosDesaplicado.COD_OPERACION_INCORRECTO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("AM04", dto.getMotivo())) {
                // AM04 Saldo insuficiente 1 11
                return CodigosDesaplicado.INCORRIENTE.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("AM05", dto.getMotivo())) {
                // AM05 17
                return CodigosDesaplicado.ADEUDO_DUPLICADO_FDATOS.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("BE01", dto.getMotivo())) {
                // BE01 29
                return CodigosDesaplicado.TITULAR_NO_DEUDOR.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("FF01", dto.getMotivo())) {
                // FF01 31
                return CodigosDesaplicado.FORMATO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("MD01", dto.getMotivo())) {
                // MD01 30
                return CodigosDesaplicado.MANDATO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("MD02", dto.getMotivo())) {
                // MD02 30
                return CodigosDesaplicado.MANDATO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("MD06", dto.getMotivo())) {
                // MD06 Operación autorizada no conforme 17 27
                return CodigosDesaplicado.OPERACION_NO_CONFORME.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("MD07", dto.getMotivo())) {
                // MD07 21
                return CodigosDesaplicado.DEUDOR_FALLECIDO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("MS02", dto.getMotivo())) {
                // MS02 22
                return CodigosDesaplicado.CLIENTE_RAZON_NO_ESP.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("MS03", dto.getMotivo())) {
                // MS03 23
                return CodigosDesaplicado.ENTIDAD_RAZON_NO_ESP.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("RC01", dto.getMotivo())) {
                // RC01 24
                return CodigosDesaplicado.BIC_INCORRECTO.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("RR01", dto.getMotivo())) {
                // RR01 26
                return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("RR02", dto.getMotivo())) {
                // RR02 26
                return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("RR03", dto.getMotivo())) {
                // RR03 26
                return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("RR04", dto.getMotivo())) {
                // RR04 26
                return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
            }
            if (StringUtils.equalsIgnoreCase("SL01", dto.getMotivo())) {
                // SL01 25
                return CodigosDesaplicado.SERVICIOS_ESPECIFICOS.getCodigo();
            }
        }

        try {
            return Long.parseLong(StringUtils.trim(dto.getMotivo())) + 10l;
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }

        return CodigosDesaplicado.MOTIVO_NO_ESPECIFICADO.getCodigo();
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
