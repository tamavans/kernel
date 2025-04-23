package es.gossan.kernel.app.co.cobros.business;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.SerializationUtils;
import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.dto.app.co.cajas.ConceptosCajaCODTO;
import es.gossan.common.dto.app.co.cajas.IndOperacionCajaEnum;
import es.gossan.common.dto.app.co.cajas.OperacionesCajaCODTO;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoSubTipoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.co.cobros.OperacionConceptosCajaEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.messages.MessagePagoManualDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.clientes.business.IClienteBloqueoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.co.cajas.business.ICabecerasCajaCOBusiness;
import es.gossan.kernel.app.co.cajas.business.ICajasCOBusiness;
import es.gossan.kernel.app.co.cajas.business.IOperacionesCajaCOBusiness;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.mq.business.IMessageMQBusiness;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CollectionCOBusiness implements ICollectionCOBusiness {

    private static final Logger logger = LoggerFactory.getLogger(CollectionCOBusiness.class);
    private static final FSync<Long, CollectionsCODTO, IntroCarteraCODTO> pagoSync = new FSync<>();
    private static final FSync<Long, CollectionsCODTO, Long> despSync = new FSync<>();
    private static final FSync<Long, CollectionsCODTO, Double> amortizaSync = new FSync<>();

    private IContextApp contextApp;
    private GosSecurity gosSecurity;
    private IClienteCCBusiness clienteCCBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private ICanceladoCOBusiness canceladoCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private ILogCCBusiness logCCBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private IOperacionesCajaCOBusiness operacionesCajaCOBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IMessageMQBusiness messageMQBusiness;
    private ICajasCOBusiness cajasCOBusiness;
    private IUtilsMessages utilsMessages;
    private IMailBusiness mailBusiness;

    public void init() {
        // No hacemos nada
    }

    private static final String COD_CLIENTE = "codCliente";
    private static final String COD_FORMA_PAGO = "codFormaPago";
    private static final String COD_PROCESO = "codProceso";
    private static final String IMPORTE = "importe";

    public enum ClassErrorEnum implements IClassErrorEnum {
        /**
         * Description: Forma de pago no válida
         */
        ERROR_1001("1001", "Forma de pago no válida"), //

        ;

        private final String code;
        private final String message;

        private ClassErrorEnum(String code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }

        @Override
        public String getLanguageTag() {
            return null;
        }
    }

    @Override
    public void desaplicarFacturaAbono(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {

        if (dto != null && dto.getNumfactinterno() != null) {
            IntroCarteraCODTO filtro = new IntroCarteraCODTO(dto.getNumfactinterno());
            filtro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.find(filtro);
            if (list != null && list.size() == 1) {
                CollectionsCODTO desaplicadto = new CollectionsCODTO();
                desaplicadto.setCodIntroCartera(list.get(0).getId());
                desaplicarPago(desaplicadto);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_DESAPLICAR_ABONO_NO_COBROS));
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    @Override
    public void desaplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {

        if (dto != null && dto.getNumfactinterno() != null) {
            IntroCarteraCODTO filtro = new IntroCarteraCODTO(dto.getNumfactinterno());
            filtro.setMovimientosPago(Boolean.TRUE);
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.find(filtro);
            if (list != null && !list.isEmpty()) {
                for (IntroCarteraCODTO ele : list) {
                    CollectionsCODTO desaplicadto = new CollectionsCODTO();
                    desaplicadto.setCodIntroCartera(ele.getId());
                    desaplicadto.setCheckBloqueaoCliente(dto.getCheckBloqueaoCliente());
                    desaplicarPago(desaplicadto);
                }
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_DESAPLICAR_ABONO_NO_COBROS));
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    /**
     * Si la caja ya se cerró el pago hay que mantenerlo, pero si la caja está abierta hay que eliminarlo
     */
    private void desaplicarPagoActualizarCaja(IntroCarteraCODTO intro) throws BusinessException, RuleException, ApiException {
        CabecerasCajaCODTO cabeceraCaja = findCabeceraCajaYControlBloqueo();
        if (intro.getCodCabeceraCaja() != null && cabeceraCaja != null) {
            if (cabecerasCajaCOBusiness.estaCabCajaCerrada(new CabecerasCajaCODTO(intro.getCodCabeceraCaja()))) {

                OperacionesCajaCODTO operacion = new OperacionesCajaCODTO();
                operacion.setImpOperacion(intro.getImpHaber() != null ? intro.getImpHaber() : intro.getImpDebe());
                operacion.setCabecera(cabecerasCajaCOBusiness.findById(cabeceraCaja));
                operacion.setConcepto(new ConceptosCajaCODTO(OperacionConceptosCajaEnum.ABONO.getValue()));
                operacion.setIndOperacion(IndOperacionCajaEnum.SALIDA.getValue());
                if (!StringUtils.isBlank(intro.getFactura().getNumFactura())) {
                    operacion.setDescription(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FACTURA_DESAPLICADA)
                            + intro.getFactura().getNumFactura());
                    operacion.setNumFactura(intro.getFactura().getNumFactura());
                } else {
                    operacion.setDescription(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FACTURA_DESAPLICADA) + "-");
                }
                operacionesCajaCOBusiness.create(operacion);
            } else {
                IntroCarteraCODTO introCarteraUpdate = new IntroCarteraCODTO();
                introCarteraUpdate.setCodIntroCartera(intro.getCodIntroCartera());
                introCarteraUpdate.setCodCabeceraCaja(null);
                introCarteraUpdate.setCodCtaPago(null);
                introCarteraCOBusiness.actualizarCaja(introCarteraUpdate);
            }
        }
    }

    private void desaplicarPagoIntroCartera(final CollectionsCODTO dto) throws BusinessException, ApiException {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        intro.setCodIntroCartera(dto.getCodIntroCartera());
        intro.setIndDesaplicado(dto.getIndDesaplicacion() != null ? dto.getIndDesaplicacion().longValue() : 1l);
        intro.setFecDesaplicacion(dto.getFecDesaplicacion() != null ? dto.getFecDesaplicacion() : new Date());
        intro.setTxtObsDesaplicado(StringUtils.trim(dto.getTxtObservaciones()));
        intro.setCodCtaDesaplicado(dto.getCodCtaDesaplicado());
        introCarteraCOBusiness.updateIntroCarteraDesplicar(intro);
    }

    @Override
    public long desaplicarPago(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {

        Long resultadoReturn = 0l;

        if (!gosSecurity.tienePermiso(GosPermisosEnum.DESAPLICAR_FACTURA)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto != null && dto.getCodIntroCartera() != null) {

            if (dto.getCheckBloqueaoCliente() == null) {
                dto.setCheckBloqueaoCliente(Boolean.TRUE);
            }

            resultadoReturn = despSync.execute(dto.getCodIntroCartera(), dto, dtoSync -> {

                IntroCarteraCODTO intro = new IntroCarteraCODTO();
                intro.setCodIntroCartera(dtoSync.getCodIntroCartera());
                intro = introCarteraCOBusiness.findById(intro);

                // Recuperamos el cliente
                ClienteCCDTO cliente = new ClienteCCDTO(intro.getCodCliente());
                cliente = clienteCCBusiness.findById(cliente);

                // check: obtenemos los datos del cliente y validamos que tenga permisos
                if (Boolean.TRUE.equals(dtoSync.getCheckBloqueaoCliente())
                        && clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(intro.getCodCliente())) > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                            String.valueOf((intro.getFactura() == null ? null : intro.getFactura().getId())), String.valueOf(intro.getCodCliente())));
                }

                Long resultado = 0l;

                if (intro.getCodOrigenIntroSubtipo() != null
                        && intro.getCodOrigenIntroSubtipo() == CodigoProcesoPagoSubTipoEnum.IMPORTE_COBRO_ADICIONAL.getValue().longValue()) {

                    desaplicarPagoActualizarCaja(intro);

                    desaplicarPagoIntroCartera(dtoSync);

                    return resultado;
                } else {
                    // check: esta en deuda
                    Long indDesaplicado = introCarteraCOBusiness
                            .obtenerIndDesaplicado(new IntroCarteraCODTO().setCodIntroCarteraObject(dtoSync.getCodIntroCartera()));

                    if (indDesaplicado != null && indDesaplicado.longValue() == 0) {

                        List<CanceladoCODTO> list = null;
                        CarteraCODTO cartera = null;
                        CanceladoCODTO deudaCancelada = null;

                        list = canceladoCOBusiness.obtenerDeudaCancelada(new CanceladoCODTO(dtoSync.getCodIntroCartera()));

                        // check: existen los dos movimientos de pago
                        if (list != null && list.size() == 2) {
                            deudaCancelada = list.get(0);

                            if (deudaCancelada.getCodConcepto() == null
                                    || deudaCancelada.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue()) {
                                deudaCancelada = list.get(1);
                            }

                            // 1 comprobar que exista
                            cartera = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(deudaCancelada.getCodIntroCartera()), false);

                            if (cartera != null && cartera.getId() != null) {
                                // caso existe: hacemos un update de la suma

                                if (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue()) {
                                    // caso es un abono o una factura normal pero con codigo concepto abono..
                                    // ha dejado cantidad de deuda
                                    // el importe a desaplicar es introcartera.impDeuda
                                    if (cartera.getImpDebe() != null && cartera.getImpDebe() > 0) {
                                        // comparamos con la cantidad a desaplicar
                                        if (cartera.getImpDebe() > deudaCancelada.getImpDebe()) {
                                            cartera.setImpDebe(cartera.getImpDebe() - deudaCancelada.getImpDebe());
                                            cartera.setImpHaber(0d);
                                        } else {
                                            cartera.setImpHaber(deudaCancelada.getImpDebe() - cartera.getImpDebe());
                                            cartera.setImpDebe(0d);
                                        }
                                    } else {
                                        // hay cantidad a cuenta del cliente
                                        cartera.setImpDebe(0d);
                                        cartera.setImpHaber(cartera.getImpHaber() + deudaCancelada.getImpDebe());
                                    }
                                } else {
                                    // es cargo, el importe a desaplicar es introcartera.impHaber
                                    if (cartera.getImpHaber() != null && cartera.getImpHaber() > 0) {
                                        if (cartera.getImpHaber() > deudaCancelada.getImpHaber()) {
                                            cartera.setImpHaber(cartera.getImpHaber() - deudaCancelada.getImpDebe());
                                            cartera.setImpDebe(0d);
                                        } else {
                                            cartera.setImpHaber(0d);
                                            cartera.setImpDebe(deudaCancelada.getImpDebe() - cartera.getImpHaber());
                                        }
                                    } else {
                                        cartera.setImpHaber(0d);
                                        cartera.setImpDebe(cartera.getImpDebe() + deudaCancelada.getImpHaber());
                                    }
                                }

                                cartera.setImpSaldo(Math.abs((cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d)
                                        - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d)));
                                carteraCOBusiness.updateImporte(cartera);
                            } else {
                                // caso no existe se crea
                                cartera = new CarteraCODTO();
                                cartera.setId(deudaCancelada.getCodIntroCartera());
                                cartera.setCodCliente(deudaCancelada.getCodCliente());
                                cartera.setCodAbonado(deudaCancelada.getCodAbonado());
                                cartera.setFactura(new FacturaBIDTO());
                                cartera.getFactura().setId(deudaCancelada.getNumFacInterno());
                                cartera.getFactura().setNumFactura(deudaCancelada.getNumFactura());
                                cartera.setTipDocum(deudaCancelada.getTipDocum());
                                cartera.setCodCentremi(deudaCancelada.getCodCentremi());
                                cartera.setCodConcepto(deudaCancelada.getCodConcepto());

                                if (deudaCancelada.getTipDocum() != null
                                        && deudaCancelada.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(deudaCancelada.getImpDebe());
                                    cartera.setImpSaldo(deudaCancelada.getImpDebe());
                                } else {
                                    cartera.setImpDebe(deudaCancelada.getImpDebe());
                                    cartera.setImpHaber(0d);
                                    cartera.setImpSaldo(deudaCancelada.getImpDebe());
                                }

                                cartera.setFecEfectividad(deudaCancelada.getFecEfectividad());
                                cartera.setFecAntiguedad(dtoSync.getFecDesaplicacion() != null ? dtoSync.getFecDesaplicacion() : new Date());
                                cartera.setFecVencimiento(deudaCancelada.getFecVencimiento());
                                cartera.setFecGeneracion(null);
                                cartera.setIndRefinanciacion(deudaCancelada.getIndRefinanciacion());

                                IntroCarteraCODTO movPago = new IntroCarteraCODTO();
                                movPago.setCodIntroCartera(dtoSync.getCodIntroCartera());
                                movPago = introCarteraCOBusiness.findById(movPago, false);

                                String titular = titular(cliente);

                                if (movPago != null && !StringUtils.isBlank(movPago.getTxtNumformatopago())) {
                                    cartera.setTxtTitular(StringUtils.isBlank(movPago.getTxtTitular()) ? titular : movPago.getTxtTitular());
                                    cartera.setTxtNumformatopago(movPago.getTxtNumformatopago());
                                    cartera.setIndFormapago(movPago.getIndFormapago());
                                } else {
                                    if (cliente != null) {
                                        cartera.setTxtTitular(titular);
                                        cartera.setIndFormapago(cliente.getFormapago().getId());
                                        cartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                                    }
                                }

                                carteraCOBusiness.create(cartera);
                            }

                            // borramos cancelado
                            canceladoCOBusiness.delete(new CanceladoCODTO().setIdObject(deudaCancelada.getId()));

                            // caso que sea una amorización o abono
                            if ((intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.AMORTIZACION.getValue()
                                    || intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.ABONO.getValue()) && list != null
                                    && list.size() == 2) {
                                CanceladoCODTO abonoCancelado = list.get(0);
                                if (abonoCancelado.getCodConcepto() == null
                                        || abonoCancelado.getCodConcepto().longValue() != ConceptoCobroEnum.ABONO.getValue()) {
                                    abonoCancelado = list.get(1);
                                }

                                // buscamos el abono en cartera.
                                cartera = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(abonoCancelado.getCodIntroCartera()), false);
                                if (cartera == null) {
                                    if (intro.getCodRefCartera() != null) {
                                        cartera = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(intro.getCodRefCartera()), false);
                                    }
                                    if (cartera == null && abonoCancelado.getNumFacInterno() != null && abonoCancelado.getNumFacInterno() != 0) {
                                        List<CarteraCODTO> tmpList = carteraCOBusiness
                                                .find(new CarteraCODTO(new FacturaBIDTO(abonoCancelado.getNumFacInterno())));
                                        if (tmpList != null && !tmpList.isEmpty()) {
                                            cartera = tmpList.get(0);
                                        }
                                    }
                                }

                                if (cartera != null) {
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(cartera.getImpHaber() + abonoCancelado.getImpHaber());
                                    cartera.setImpSaldo(cartera.getImpHaber());
                                    carteraCOBusiness.updateImporte(cartera);
                                } else {

                                    // caso no existe se crea
                                    cartera = new CarteraCODTO();
                                    if (intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.AMORTIZACION.getValue()
                                            && intro.getCodRefCartera() != null) {
                                        cartera.setId(intro.getCodRefCartera());
                                    } else {
                                        cartera.setId(abonoCancelado.getCodIntroCartera());
                                    }
                                    cartera.setCodCliente(abonoCancelado.getCodCliente());
                                    cartera.setCodAbonado(abonoCancelado.getCodAbonado());
                                    cartera.setFactura(new FacturaBIDTO());
                                    cartera.getFactura().setId(abonoCancelado.getNumFacInterno());
                                    cartera.getFactura().setNumFactura(abonoCancelado.getNumFactura());
                                    cartera.setCodCentremi(abonoCancelado.getCodCentremi());
                                    cartera.setCodConcepto(abonoCancelado.getCodConcepto());
                                    cartera.setTipDocum(abonoCancelado.getTipDocum());
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(abonoCancelado.getImpDebe());
                                    cartera.setImpSaldo(abonoCancelado.getImpDebe());
                                    cartera.setFecEfectividad(abonoCancelado.getFecEfectividad());
                                    cartera.setFecAntiguedad(abonoCancelado.getFecAntiguedad());
                                    cartera.setFecVencimiento(abonoCancelado.getFecVencimiento());
                                    cartera.setFecGeneracion(null);

                                    if (intro != null && !StringUtils.isBlank(intro.getTxtNumformatopago())) {
                                        cartera.setTxtTitular(intro.getTxtTitular());
                                        cartera.setTxtNumformatopago(intro.getTxtNumformatopago());
                                        cartera.setIndFormapago(intro.getIndFormapago());
                                    } else {
                                        if (cliente != null) {
                                            cartera.setTxtTitular(titular(cliente));
                                            cartera.setIndFormapago(cliente.getFormapago().getId());
                                            cartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                                        }
                                    }

                                    carteraCOBusiness.create(cartera);
                                }
                            }
                            // fin caso amortización

                            // gestion de cajas
                            desaplicarPagoActualizarCaja(intro);

                            desaplicarPagoIntroCartera(dtoSync);

                            resultado = cartera.getId();
                        } else {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(
                                    "Error al obtener la deuda en coCandelado para codIntroCartera %s. Las causas del error pueden ser que, no se han encontrado datos o, no se han encontrados los dos registos generados en el pago con el mismo numEjecucion.",
                                    dto.getCodIntroCartera()));
                        }

                        LogCCDTO log = new LogCCDTO();

                        log.setClass(CollectionCOBusiness.class);

                        if (cartera != null && cartera.getCodCliente() != null) {
                            log.setCodCliente(String.valueOf(cartera.getCodCliente()));
                        } else {
                            log.setCodCliente(String.valueOf(dtoSync.getCodCliente()));
                        }

                        log.setTxtOperacion(ILogCCBusiness.OPERACION.DESAPLICAR.name());
                        log.setDescription("[c intro cartera: " + dtoSync.getCodIntroCartera() + "] RESULTADO:  " + resultado);

                        logCCBusiness.create(log);
                    }

                    return resultado;
                }
            });
        }

        return resultadoReturn;
    }

    private String titular(ClienteCCDTO cliente) {
        StringBuilder titular = new StringBuilder();
        if (cliente != null) {
            if (!StringUtils.isBlank(cliente.getTxtNombre())) {
                titular.append(cliente.getTxtNombre());
            }
            if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                titular.append(" ").append(cliente.getTxtApellido());
            }
            if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                titular.append(" ").append(cliente.getTxtLastApellido());
            }
        }
        return titular.toString();
    }

    @Override
    public Long ingresoACuenta(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {
        Long codCartera = null;
        if (dto != null) {

            if (dto.getCodCliente() == null)
                throw new ApiException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, COD_CLIENTE);

            if (dto.getCodFormaPago() == null)
                throw new ApiException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, COD_FORMA_PAGO);

            if (dto.getCodProceso() == null)
                throw new ApiException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, COD_PROCESO);

            if (dto.getImporte() == null)
                throw new ApiException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, IMPORTE);

            IntroCarteraCODTO intro = new IntroCarteraCODTO();

            intro.setCodAbonado(null);
            intro.setCodCliente(dto.getCodCliente());
            intro.setCodIncidencia(null);
            intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getValue());

            if (dto.getCodProcesoSubtipo() == null) {
                if (Objects.equals(dto.getCodProceso(), CodigoProcesoPagoEnum.PAGO_MANUAL.getValue())) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getValue());
                } else if (Objects.equals(dto.getCodProceso(), CodigoProcesoPagoEnum.PAGO_TARJETA.getValue())) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TARJETA.getValue());
                } else if (Objects.equals(dto.getCodProceso(), CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getValue())) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TRANSFERENCIA.getValue());
                } else if (Objects.equals(dto.getCodProceso(), CodigoProcesoPagoEnum.PAGO_CHEQUE.getValue())) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_CHEQUE.getValue());
                } else if (Objects.equals(dto.getCodProceso(), CodigoProcesoPagoEnum.STRIPE.getValue())) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.STRIPE.getValue());
                } else if (Objects.equals(dto.getCodProceso(), CodigoProcesoPagoEnum.PAYPAL.getValue())) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYPAL.getValue());
                } else if (Objects.equals(dto.getCodProceso(), CodigoProcesoPagoEnum.PAYME.getValue())) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYME.getValue());
                } else {
                    throw new ApiException(ClassIdEnum.CLASS_0012, ClassErrorEnum.ERROR_1001);
                }
            } else {
                intro.setCodOrigenIntroSubtipo((long) dto.getCodProcesoSubtipo());
            }

            intro.setCodRemesa(null);
            intro.setFactura(new FacturaBIDTO(0l));
            intro.getFactura().setNumFactura(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AMORTIZAR_OP));
            intro.setFecDesaplicacion(null);
            intro.setFecIntro(new Date());
            intro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            intro.setImpDebe(0d);
            intro.setImpHaber(Math.abs(dto.getImporte()));
            intro.setImpImporte(intro.getImpHaber());
            intro.setIndContable(null);
            intro.setIndDesaplicado(0l);
            intro.setIndFormapago(dto.getCodFormaPago());
            intro.setTxtNumformatopago(dto.getTxtFormaPago());
            intro.setIndRefinanciacion(0l);
            intro.setTxtFicheroConta(null);
            intro.setTxtObservaciones(dto.getTxtObservaciones());
            intro.setTxtTitular(dto.getTitular());

            if (intro.getCodOrigenIntroSubtipo().intValue() == CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getValue()) {
                CabecerasCajaCODTO cabeceraCaja = findCabeceraCajaYControlBloqueo();

                if (cabeceraCaja != null) {
                    intro.setCodCabeceraCaja(cabeceraCaja.getId());
                    intro.setCodCtaPago(cajasCOBusiness.findById(cabeceraCaja.getCaja()).getCodCtaContable());
                }
            } else {
                intro.setCodCabeceraCaja(null);
                intro.setCodCtaPago(null);
            }

            CarteraCODTO cartera = new CarteraCODTO();

            cartera.setCodCliente(dto.getCodCliente());
            cartera.setCodAbonado(null);
            cartera.setFactura(intro.getFactura());
            cartera.setTipDocum(intro.getTipDocum());
            cartera.setCodCentremi(null);
            cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
            cartera.setImpDebe(0d);
            cartera.setImpHaber(intro.getImpHaber());
            cartera.setImpSaldo(intro.getImpHaber());
            cartera.setFecAntiguedad(new Date());
            cartera.setTxtTitular(dto.getTitular());
            cartera.setIndFormapago(dto.getCodFormaPago());
            cartera.setTxtNumformatopago(dto.getTxtFormaPago());
            cartera.setFecEfectividad(intro.getFecIntro());
            cartera.setFecVencimiento(intro.getFecIntro());

            try {
                introCarteraCOBusiness.create(intro);
                cartera.setId(intro.getCodIntroCartera());
                carteraCOBusiness.create(cartera);
                codCartera = cartera.getId();
            } catch (RuleException | ApiException re) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, re);
            }

            LogCCDTO log = new LogCCDTO();

            log.setClass(CollectionCOBusiness.class);
            log.setCodCliente(String.valueOf(dto.getCodCliente()));
            log.setTxtOperacion(ILogCCBusiness.OPERACION.INGRESO_A_CUENTA.name());
            log.setDescription("Ingreso a Cuenta [ codIntro: " + cartera.getId() + "] ");

            logCCBusiness.create(log);
        }

        return codCartera;
    }

    /**
     * Cuando el usuario decide amortizar una deuda el sistema intentan buscar el abono de esa deuda, si existe y se ajusta a la cantidad se realiza
     * se paga y se mete en cartera, si no se hace un pago de esa parte y se busca en el resto de abonos pendietes para ir pagando, cada abono produce
     * un pago de la deuda.
     * 
     * Las amortizaciones no van a caja.
     * 
     * @param dto
     *            {codIntroCartera, codCliente, ?numfactinterno, ?numFact, ?soloAbonoFactura, ?tipDocum, ?txtObservaciones)
     * @return Double Devuelve el importe amortizado
     * @throws BusinessException
     */
    @Override
    public Double amortizar(CollectionsCODTO dto) throws BusinessException {
        Double importeAmortizado = 0d;

        try {
            if (dto != null && dto.getCodIntroCartera() != null) {
                importeAmortizado = amortizaSync.execute(dto.getCodIntroCartera(), dto, noUse -> {
                    IntroCarteraCODTO intro = null;
                    StringBuilder sbuild = new StringBuilder();
                    Double impDeuda = null;
                    CarteraCODTO deuda = null;
                    CarteraCODTO deudaOriginal = null;
                    Double impDeudaInicial = null;

                    dto.setCodProceso(CodigoProcesoPagoEnum.AMORTIZACION.getValue());

                    deuda = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(dto.getCodIntroCartera()), false);

                    // comprobar que es un deuda en cartera
                    if (deuda != null && deuda.getImpDebe() != null && deuda.getImpDebe() > 0) {
                        deudaOriginal = SerializationUtils.clone(deuda);
                        // buscar en cartera abonos pendientes (obtener listado ordenado por fecha) (Primero intentar anular con la factura)
                        // carteraCOBusiness.
                        impDeudaInicial = deuda.getImpDebe();
                        impDeuda = deuda.getImpDebe();
                        CarteraCODTO abonoDeuda = null;

                        List<CarteraCODTO> listAbonos = null;
                        if (deuda.getFactura() != null && deuda.getFactura().getId() != null) {
                            listAbonos = carteraCOBusiness.obtenerAbonoCarteraPorIDFactura(deuda);
                            if (listAbonos != null && !listAbonos.isEmpty())
                                abonoDeuda = listAbonos.get(0);

                            if (abonoDeuda != null && abonoDeuda.getImpHaber() != null && abonoDeuda.getImpHaber() > 0) {
                                impDeuda = impDeuda - abonoDeuda.getImpHaber();
                                sbuild.append(abonoDeuda.getFactura() != null && !StringUtils.isBlank(abonoDeuda.getFactura().getNumFactura())
                                        ? abonoDeuda.getFactura().getNumFactura()
                                        : "");
                            }
                        }

                        // importe abono es sufuciente
                        if (impDeuda == 0) {
                            // 2 Insertamos en co_intro
                            intro = genIntroCarteraAmortizar(dto, abonoDeuda);
                            IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);
                            carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                            carteraCOBusiness.deleteByIntroCartera(deuda);
                            Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                            canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                            canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));

                            // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                            createMessagePago(deudaOriginal, introCarteraCreada);
                        } else {
                            if (impDeuda < 0) { // sobra importe del abono de la factura

                                carteraCOBusiness.deleteByIntroCartera(deuda);
                                abonoDeuda.setImpDebe(0d);
                                abonoDeuda.setImpHaber(abonoDeuda.getImpHaber() - deuda.getImpDebe());
                                abonoDeuda.setImpSaldo(abonoDeuda.getImpHaber());
                                carteraCOBusiness.updateImporte(abonoDeuda);

                                abonoDeuda.setImpDebe(0d);
                                abonoDeuda.setImpHaber(deuda.getImpDebe());
                                abonoDeuda.setImpSaldo(deuda.getImpDebe());
                                intro = genIntroCarteraAmortizar(dto, abonoDeuda);
                                IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                // preparamos para cancelado
                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));

                                // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                createMessagePago(deudaOriginal, introCarteraCreada);
                            } else {
                                // no existe el abono o la deuda es mayor, se buscará en otros abonos para completar la operación

                                if (abonoDeuda != null) {
                                    // da igual de lo que sea de la deuda es superior y se paga lo q tiene el abono, el resto está en impDeuda
                                    carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                                    // carteraCOBusiness.delete(deuda); --> no se borrará de cartera hasta que impDeuda sea 0<=
                                    listAbonos.remove(abonoDeuda);

                                    intro = genIntroCarteraAmortizar(dto, abonoDeuda);
                                    IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                    deuda.setImpDebe(abonoDeuda.getImpHaber());
                                    deuda.setImpSaldo(abonoDeuda.getImpHaber());
                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));

                                    // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                    createMessagePago(deudaOriginal, introCarteraCreada);
                                }

                                if (!Boolean.TRUE.equals(dto.getSoloAbonoFactura())) {
                                    List<CarteraCODTO> abonos;

                                    if (dto.getTipDocum() != null
                                            && TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId() == dto.getTipDocum().longValue()) {
                                        abonos = carteraCOBusiness
                                                .obtenerDarkSideCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dto.getCodCliente()));
                                    } else {
                                        abonos = carteraCOBusiness
                                                .obtenerAbonoCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dto.getCodCliente()));
                                    }

                                    if (listAbonos != null && !listAbonos.isEmpty())
                                        abonos.addAll(0, listAbonos);

                                    if (abonos != null && !abonos.isEmpty()) {
                                        double cantidadPendiente;
                                        for (CarteraCODTO item : abonos) {
                                            cantidadPendiente = impDeuda - item.getImpHaber();
                                            if (cantidadPendiente == 0) {
                                                // paga la deuda justo
                                                carteraCOBusiness.deleteByIntroCartera(item);

                                                intro = genIntroCarteraAmortizar(dto, item);
                                                IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                deuda.setImpDebe(impDeuda);
                                                deuda.setImpSaldo(0d);
                                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                impDeuda = 0d;

                                                // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                                createMessagePago(deudaOriginal, introCarteraCreada);
                                                break;
                                            } else {
                                                if (cantidadPendiente > 0) {
                                                    // falta mas importe por abonar
                                                    carteraCOBusiness.deleteByIntroCartera(item);

                                                    intro = genIntroCarteraAmortizar(dto, item);
                                                    IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(item.getImpHaber());
                                                    deuda.setImpSaldo(item.getImpHaber());
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = cantidadPendiente;

                                                    // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                                    createMessagePago(deudaOriginal, introCarteraCreada);
                                                } else {
                                                    // sobra importe

                                                    item.setImpDebe(0d);
                                                    item.setImpHaber(item.getImpHaber() - impDeuda);
                                                    item.setImpSaldo(item.getImpHaber());
                                                    carteraCOBusiness.updateImporte(item);

                                                    // preparamos para introcartera
                                                    item.setImpHaber(impDeuda);
                                                    item.setImpDebe(0d);
                                                    intro = genIntroCarteraAmortizar(dto, item);
                                                    IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(impDeuda);
                                                    deuda.setImpHaber(0d);
                                                    deuda.setImpSaldo(impDeuda);
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = 0d;

                                                    // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                                    createMessagePago(deudaOriginal, introCarteraCreada);
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                                if (impDeuda <= 0) {
                                    carteraCOBusiness.deleteByIntroCartera(deuda);
                                } else {
                                    deuda.setImpDebe(impDeuda);
                                    deuda.setImpSaldo(impDeuda);
                                    carteraCOBusiness.updateImporte(deuda);
                                }
                            }
                        }

                        LogCCDTO log = new LogCCDTO();

                        log.setClass(CollectionCOBusiness.class);
                        log.setCodCliente(String.valueOf(dto.getCodCliente()));
                        log.setTxtOperacion(ILogCCBusiness.OPERACION.AMORTIZAR.name());
                        log.setDescription(
                                "[ cliente: " + dto.getCodCliente() + "; cic:" + dto.getCodIntroCartera() + "; nf:" + dto.getNumfactinterno() + "] ");

                        logCCBusiness.create(log);
                    }

                    double impAmortizado;

                    if (impDeuda == null) {
                        impAmortizado = 0d;
                    } else if (impDeuda <= 0) {
                        impAmortizado = impDeudaInicial;
                    } else {
                        impAmortizado = impDeudaInicial - impDeuda;
                    }

                    if (impAmortizado > 0) {
                        dto.setImporte(impAmortizado);
                    }

                    return impAmortizado;
                });
            }

            return importeAmortizado;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * @param dto
     * @param cartera
     * @return
     */
    private IntroCarteraCODTO genIntroCarteraAmortizar(CollectionsCODTO dto, CarteraCODTO cartera) {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();

        intro.setCodCliente(cartera.getCodCliente() != null ? cartera.getCodCliente() : 0l);
        intro.setCodAbonado(cartera.getCodAbonado() != null ? cartera.getCodAbonado() : 0l);
        if (cartera.getFactura() != null) {
            intro.setFactura(cartera.getFactura());
        } else {
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(null);
            intro.getFactura().setNumFactura(null);
        }

        intro.setCodRefCartera(cartera.getId());
        intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.AMORTIZACION.getValue());
        intro.setTipDocum(cartera.getTipDocum());
        intro.setImpDebe(0d);
        // uno de los dos siempre será 0
        intro.setImpHaber(Math.abs(cartera.getImpDebe() - cartera.getImpHaber()));
        intro.setImpImporte(cartera.getImpHaber());
        intro.setIndFormapago(cartera.getIndFormapago());
        intro.setIndDesaplicado(0l);
        intro.setIndRefinanciacion(0l);

        intro.setTxtObservaciones(dto.getTxtObservaciones());
        intro.setNumFacturaAbonada(!StringUtils.isBlank(dto.getNumFact()) ? dto.getNumFact() : "");

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            intro.setUsuario(user.getUsername());
        }

        intro.setFecIntro(new Date());
        intro.setCodCabeceraCaja(null);
        return intro;
    }

    private CanceladoCODTO genCanceladoAmortizar(CarteraCODTO deuda, Long numEjecucion) {
        CanceladoCODTO cancelado = new CanceladoCODTO(deuda.getId());
        cancelado.setId(numEjecucion);
        cancelado.setCodCliente(deuda.getCodCliente());
        cancelado.setCodAbonado(deuda.getCodAbonado());
        if (deuda.getFactura() != null) {
            cancelado.setNumFacInterno(deuda.getFactura().getId());
            cancelado.setNumFactura(deuda.getFactura().getNumFactura());
        } else {
            cancelado.setNumFacInterno(null);
            cancelado.setNumFactura(null);
        }
        cancelado.setTipDocum(deuda.getTipDocum());
        cancelado.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
        cancelado.setIndRefinanciacion(deuda.getIndRefinanciacion());
        cancelado.setImpDebe(deuda.getImpDebe());
        cancelado.setImpHaber(deuda.getImpDebe());
        cancelado.setImpSaldo(0d);
        cancelado.setFecEfectividad(new Date());
        cancelado.setFecAntiguedad(new Date());
        cancelado.setFecVencimiento(new Date());
        cancelado.setFecPago(new Date());
        return cancelado;
    }

    private CanceladoCODTO genIntroCanceladoAmortizar(IntroCarteraCODTO deuda, Long numEjecucion) {
        CanceladoCODTO cancelado = new CanceladoCODTO(deuda.getCodIntroCartera());
        cancelado.setId(numEjecucion);
        cancelado.setCodCliente(deuda.getCodCliente());
        cancelado.setCodAbonado(deuda.getCodAbonado());
        if (deuda.getFactura() != null) {
            cancelado.setNumFacInterno(deuda.getFactura().getId());
            cancelado.setNumFactura(deuda.getFactura().getNumFactura());
        } else {
            cancelado.setNumFacInterno(null);
            cancelado.setNumFactura(null);
        }
        cancelado.setTipDocum(deuda.getTipDocum());
        cancelado.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
        cancelado.setImpDebe(deuda.getImpHaber());
        cancelado.setImpHaber(deuda.getImpHaber());
        cancelado.setImpSaldo(0d);
        cancelado.setFecEfectividad(new Date());
        cancelado.setFecAntiguedad(new Date());
        cancelado.setFecVencimiento(new Date());
        cancelado.setFecPago(new Date());
        return cancelado;
    }

    @Override
    public Double refinanciarDeuda(CollectionsCODTO dto) throws BusinessException, RuleException {
        Double resultado = null;
        try {
            if (dto != null && dto.getDeuda() != null && !dto.getDeuda().isEmpty() && dto.getNumMeses() != null) {

                synchronized (CollectionCOBusiness.class) {

                    FormaPagoCODTO formapago = formasPagoCOBusiness.findById(new FormaPagoCODTO(dto.getCodFormaPago()));
                    if (formapago == null) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMAS_PAGO_NAME_SINGULAR)));
                    }

                    if (formapago.getCodBancoN19() != null && formapago.getCodN19().getValue() > 0 && !IbanUtil.isValid(dto.getTxtFormaPago())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "NCC"));
                    }

                    Double total = 0.0;
                    StringBuilder sbuild = new StringBuilder();

                    Long codigoRefinanciacion = carteraCOBusiness.obtenerIdentificadorRefinanciacion();

                    for (CarteraCODTO c : dto.getDeuda()) {
                        c = carteraCOBusiness.findById(c, false);
                        if (c == null)
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL));

                        total += c.getImpDebe();
                        sbuild.append(String.valueOf(c.getId())).append(", ");
                        introCarteraCOBusiness.updateRefinanciacion(
                                new IntroCarteraCODTO().setCodIntroCarteraObject(c.getId()).setIndRefinanciacionObject(codigoRefinanciacion));
                        carteraCOBusiness.deleteByIntroCartera(c);

                        avanzarIncidencia(c);
                    }

                    // finalmente preparamos la nueva deuda.
                    IntroCarteraCODTO intro = new IntroCarteraCODTO();

                    intro.setCodAbonado(null);
                    intro.setCodCabeceraCaja(null);
                    intro.setCodCliente(dto.getCodCliente());
                    intro.setCodIncidencia(null);
                    intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.REFINANCIACION.getValue());
                    intro.setCodRemesa(null);
                    intro.setFactura(new FacturaBIDTO());
                    intro.setFecDesaplicacion(null);
                    intro.setFecIntro(new Date());
                    intro.setTipDocum(TipoDocumentoEnum.NO_FACTURABLE.getId());
                    intro.setImpDebe((double) Math.round((total / dto.getNumMeses()) * 100) / 100);
                    intro.setImpHaber(0d);
                    intro.setImpImporte(intro.getImpDebe());
                    intro.setIndContable(null);
                    intro.setIndDesaplicado(0l);
                    intro.setIndFormapago(dto.getCodFormaPago());
                    intro.setTxtNumformatopago(dto.getTxtFormaPago());
                    intro.setIndRefinanciacion(0l);
                    intro.setTxtFicheroConta(null);
                    intro.setTxtObservaciones(null);

                    CarteraCODTO cartera = new CarteraCODTO();

                    cartera.setCodCliente(dto.getCodCliente());
                    cartera.setCodAbonado(null);
                    cartera.setFactura(intro.getFactura());
                    cartera.setTipDocum(intro.getTipDocum());
                    cartera.setCodCentremi(null);
                    cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                    cartera.setImpDebe(intro.getImpDebe());
                    cartera.setImpHaber(0d);
                    cartera.setImpSaldo(cartera.getImpDebe());
                    cartera.setFecAntiguedad(new Date());
                    cartera.setFecGeneracion(new Date());
                    cartera.setTxtTitular(dto.getTitular());
                    cartera.setIndFormapago(dto.getCodFormaPago());
                    cartera.setTxtNumformatopago(dto.getTxtFormaPago());
                    cartera.setIndRefinanciacion(codigoRefinanciacion);

                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(dto.getFecIni());
                    for (int i = 0; i < dto.getNumMeses(); i++) {

                        if (i == dto.getNumMeses() - 1) {
                            intro.setImpDebe((double) Math.round((total - (intro.getImpDebe() * (dto.getNumMeses() - 1))) * 100) / 100);
                            intro.setImpImporte(intro.getImpDebe());
                            cartera.setImpDebe(intro.getImpDebe());
                            cartera.setImpSaldo(intro.getImpDebe());
                        }

                        if (i > 0) {
                            gc.add(Calendar.MONTH, +1);
                        }
                        intro.setFecIntro(UtilsEnum.instance.limpiarFecha(gc.getTime()));
                        cartera.setFecEfectividad(intro.getFecIntro());
                        cartera.setFecGeneracion(intro.getFecIntro());
                        cartera.setFecVencimiento(intro.getFecIntro());

                        intro.getFactura().setNumFactura(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_TEXTO_REFINANCIACION,
                                String.valueOf(codigoRefinanciacion), String.valueOf(i + 1), String.valueOf(dto.getNumMeses())));

                        introCarteraCOBusiness.create(intro);
                        cartera.setId(intro.getCodIntroCartera());
                        carteraCOBusiness.create(cartera);
                    }

                    LogCCDTO log = new LogCCDTO();

                    log.setClass(CollectionCOBusiness.class);
                    log.setCodCliente(String.valueOf(dto.getCodCliente()));
                    log.setTxtOperacion(ILogCCBusiness.OPERACION.REFINANCIAR.name());
                    log.setDescription("Refinanciar [ nf: " + sbuild.toString() + "; fpago:"
                            + (dto.getCodFormaPago() != null ? String.valueOf(dto.getCodFormaPago()) : "null") + "; ccc:"
                            + (StringUtils.isBlank(dto.getTxtFormaPago()) ? dto.getTxtFormaPago() : "null") + "] ");

                    logCCBusiness.create(log);
                }
            }
        } catch (RuleException | BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    new Exception(dto != null ? UtilsEnum.instance.toStringObject(dto) : " dto <- null", e));
        }

        return resultado;
    }

    @Override
    public Long vfnPagos(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException {

        validateFecCargo(dto.getFecCargo(), CodigoProcesoPagoEnum.fromValue(dto.getCodProceso()));

        IntroCarteraCODTO introCarteraReturn = null;

        logger.info("Inicio PAGO ##################################################################################### ");

        if (dto.getCodIntroCartera() != null && dto.getImporte() != null) {

            if (dto.getCheckBloqueaoCliente() == null) {
                dto.setCheckBloqueaoCliente(Boolean.TRUE);
            }

            logger.info("COD PAGO [{}]", dto.getCodIntroCartera());

            introCarteraReturn = pagoSync.execute(dto.getCodIntroCartera(), dto, dtoSync -> {

                IntroCarteraCODTO introCartera = null;

                logger.info("### Buscando deuda...");
                CarteraCODTO cartera = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(dtoSync.getCodIntroCartera()), false);

                if (cartera != null) {

                    logger.info("### validaciones....");

                    if (Boolean.TRUE.equals(dtoSync.getCheckBloqueaoCliente()) //
                            && cartera.getCodCliente() != null //
                            && clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cartera.getCodCliente())) > 0) {

                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                                (cartera.getFactura() != null && cartera.getFactura().getId() != null) ? String.valueOf(cartera.getFactura().getId())
                                        : "null",
                                String.valueOf(cartera.getCodCliente())));
                    }

                    if (dtoSync.getRealizaPago() == null || dtoSync.getRealizaPago().intValue() == 3) {
                        if (cartera.getTipDocum() != null && TipoDocumentoEnum.ABONO.getId() == cartera.getTipDocum().longValue()) {
                            if (dtoSync.getImporte() == null || dtoSync.getImporte().doubleValue() > 0) {
                                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_IMPORTE_NEGATIVO));
                            }
                        } else {
                            if (dtoSync.getImporte() == null || dtoSync.getImporte().doubleValue() <= 0) {
                                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_IMPORTE_POSTIVO));
                            }
                        }
                    }

                    logger.info("Validaciones [OK]");

                    CarteraCODTO carteraOriginal = SerializationUtils.clone(cartera);

                    double sobrante = 0;

                    // 1 Actualizamos Cartera
                    dtoSync.setImporte((double) Math.round(Math.abs(dtoSync.getImporte()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                            / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);
                    cartera.setImpSaldo((double) Math.round(Math.abs(
                            (cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d) - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d))
                            * GosFormatter.Numerics.Redondeo.DOS_DECIMALES) / GosFormatter.Numerics.Redondeo.DOS_DECIMALES);

                    if (dtoSync.getImporte() > cartera.getImpSaldo()) {
                        sobrante = (double) Math.round((dtoSync.getImporte() - cartera.getImpSaldo()) * GosFormatter.Numerics.Redondeo.DOS_DECIMALES)
                                / GosFormatter.Numerics.Redondeo.DOS_DECIMALES;
                        dtoSync.setImporte(cartera.getImpSaldo());
                    }

                    if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()
                            || (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue())) {
                        if (cartera.getImpSaldo() > dtoSync.getImporte()) {
                            cartera.setImpHaber(cartera.getImpSaldo() - dtoSync.getImporte());
                            cartera.setImpDebe(0d);
                            cartera.setImpSaldo(cartera.getImpHaber());
                            carteraCOBusiness.updateImporte(cartera);
                        } else {
                            carteraCOBusiness.deleteByIntroCartera(cartera);
                        }
                    } else {
                        if (cartera.getImpSaldo() > dtoSync.getImporte()) {
                            cartera.setImpDebe(cartera.getImpSaldo() - dtoSync.getImporte());
                            cartera.setImpHaber(0d);
                            cartera.setImpSaldo(cartera.getImpDebe());
                            carteraCOBusiness.updateImporte(cartera);
                        } else {
                            carteraCOBusiness.deleteByIntroCartera(cartera);
                        }
                    }

                    // 2 Insertamos en co_intro
                    introCartera = vfnPagosCreateIntroCartera(cartera, dtoSync, false);

                    // 2.1 Insertamos en co_intro el importe adicional
                    vfnPagosCreateIntroCartera(cartera, dtoSync, true);

                    // 3 Insertamos en co_cancelado
                    CanceladoCODTO cancelado = new CanceladoCODTO(introCartera.getCodIntroCartera());
                    cancelado.setId(canceladoCOBusiness.obtenerNumEjecucion());
                    cancelado.setCodCliente(cartera.getCodCliente());
                    cancelado.setCodAbonado(cartera.getCodAbonado());

                    if (cartera.getFactura() != null) {
                        cancelado.setNumFacInterno(cartera.getFactura().getId());
                        cancelado.setNumFactura(cartera.getFactura().getNumFactura());
                    } else {
                        cancelado.setNumFacInterno(null);
                        cancelado.setNumFactura(null);
                    }

                    cancelado.setTipDocum(cartera.getTipDocum());
                    cancelado.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
                    cancelado.setImpDebe(dtoSync.getImporte());
                    cancelado.setImpHaber(dtoSync.getImporte());
                    cancelado.setImpSaldo(0d);
                    cancelado.setFecEfectividad(new Date());
                    cancelado.setFecAntiguedad(new Date());
                    cancelado.setFecVencimiento(new Date());
                    cancelado.setFecPago(new Date());
                    canceladoCOBusiness.create(cancelado);

                    cancelado.setCodIntroCartera(dtoSync.getCodIntroCartera());
                    cancelado.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                    cancelado.setIndRefinanciacion(cartera.getIndRefinanciacion());
                    canceladoCOBusiness.create(cancelado);

                    if (sobrante > 0) {
                        CollectionsCODTO collectionIngresoACuenta = new CollectionsCODTO();

                        collectionIngresoACuenta.setCodCliente(cartera.getCodCliente());
                        collectionIngresoACuenta.setCodFormaPago(cartera.getIndFormapago());
                        collectionIngresoACuenta.setCodProceso(dtoSync.getCodProceso());
                        collectionIngresoACuenta.setImporte(sobrante);
                        collectionIngresoACuenta.setTitular(cartera.getTxtTitular());
                        collectionIngresoACuenta.setTxtFormaPago(cartera.getTxtNumformatopago());
                        collectionIngresoACuenta.setTxtObservaciones(dtoSync.getTxtObservaciones());

                        ingresoACuenta(collectionIngresoACuenta);
                    }

                    logger.info("Pago realizado.");

                    // 4 avanzar incidencias
                    avanzarIncidencia(cartera);

                    if (dtoSync.getCodProceso() != null //
                            && dtoSync.getCodProceso().intValue() != CodigoProcesoPagoEnum.PASO_COBROS.getValue()//
                            && dtoSync.getCodProceso().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getValue()//
                            && dtoSync.getCodProceso().intValue() != CodigoProcesoPagoEnum.NO_ESPECIFICADO.getValue()) {

                        notificarPago(cartera);
                    }

                    this.createMessagePago(carteraOriginal, introCartera);

                    LogCCDTO log = new LogCCDTO();
                    log.setClass(CollectionCOBusiness.class);
                    log.setCodCliente(String.valueOf(cartera.getCodCliente()));

                    if (dtoSync.getCodProceso() != null) {

                        switch (CodigoProcesoPagoEnum.fromValue(dtoSync.getCodProceso())) {
                            case PASO_COBROS:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PASO_COBRO.name());
                                break;
                            case AJUSTE_INTERNO:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.AJUSTE_INTERNO.name());
                                break;
                            case PAGO_MANUAL:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PAGO_MANUAL.name());
                                break;
                            case PAGO_BANCARIO:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PAGO_BANCARIO.name());
                                break;
                            case PAGO_TARJETA:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PAGO_TARJETA.name());
                                break;
                            case REFINANCIACION:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.REFINANCIAR.name());
                                break;
                            case PREPAGO_TELEFONICO:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PREPAGO_TELEFONICO.name());
                                break;
                            case PAGO_TRANSFERENCIA:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PAGO_TRANSFERENCIA.name());
                                break;
                            case PAGO_CHEQUE:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PAGO_CHEQUE.name());
                                break;
                            default:
                                log.setTxtOperacion(ILogCCBusiness.OPERACION.PAGO_SIN_ESPECIFICAR.name());
                                break;
                        }
                    } else {
                        log.setTxtOperacion(ILogCCBusiness.OPERACION.PAGO_SIN_ESPECIFICAR.name());
                    }

                    log.setDescription("[nf: "
                            + ((cartera.getFactura() != null && cartera.getFactura().getId() != null) ? String.valueOf(dtoSync.getNumfactinterno())
                                    : "null")
                            + "; importe: " + dtoSync.getImporte() + "] ");

                    logCCBusiness.create(log);
                }

                return introCartera;
            });
        }

        logger.info(">>> FIN PAGO ##################################################################################### ");

        return introCarteraReturn != null && introCarteraReturn.getCodIntroCartera() != null ? introCarteraReturn.getCodIntroCartera() : null;
    }

    private void validateFecCargo(Date fecCargo, CodigoProcesoPagoEnum codigoProcesoPago) throws RuleException {
        Date fechaUtil = fecCargo;
        Instant instant = fechaUtil.toInstant();
        LocalDate fechaLocalDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_FECHA_CARGO_PAGO_MANUAL) && !fechaLocalDate.isEqual(LocalDate.now())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (!codigoProcesoPago.equals(CodigoProcesoPagoEnum.PAGO_BANCARIO) && fechaLocalDate.isAfter(LocalDate.now())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FECHA_CARGO));
        }
    }

    /**
     * @param cartera
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>[codAbonado]</li>
     *            <li>[codCliente]</li>
     *            <li>[codConcepto] --> ConceptoCobroEnum</li>
     *            <li>[factura]</li>
     *            <li>indFormapago</li>
     *            <li>tipDocum --> TipoDocumentoEnum</li>
     *            <li>txtTitular</li>
     *            <li>txtNumformatopago</li>
     *            </ul>
     * @param dto
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>[codCtaPago]</li>
     *            <li>codProceso --> CodigoProcesoPagoEnum</li>
     *            <li>[codRemesa]</li>
     *            <li>fecCargo</li>
     *            <li>[importe] - Opcional si paraImporteAdicional = true</li>
     *            <li>[importeAdicional] - Opcional si paraImporteAdicional = true</li>
     *            <li>[txtObservaciones] - Opcional si paraImporteAdicional = false</li>
     *            <li>[txtObservacionesImporteAdicional] - Opcional si paraImporteAdicional = false</li>
     *            </ul>
     * @param paraImporteAdicional
     *            Si el valor es true genera la entrada en cartera tomando la información del importe adicional
     * @return IntroCartera generado
     */
    private IntroCarteraCODTO vfnPagosCreateIntroCartera(CarteraCODTO cartera, CollectionsCODTO dto, boolean paraImporteAdicional)
            throws BusinessException, RuleException, ApiException {

        if (paraImporteAdicional && (dto.getImporteAdicional() == null || dto.getImporteAdicional() <= 0))
            return null;

        IntroCarteraCODTO intro = new IntroCarteraCODTO();

        intro.setCodCliente(cartera.getCodCliente() != null ? cartera.getCodCliente() : 0l);
        intro.setCodAbonado(cartera.getCodAbonado() != null ? cartera.getCodAbonado() : 0l);
        if (cartera.getFactura() != null) {
            intro.setFactura(cartera.getFactura());
        } else {
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(null);
            intro.getFactura().setNumFactura(null);
        }

        intro.setCodOrigenIntro(dto.getCodProceso().longValue());
        intro.setTipDocum(cartera.getTipDocum());
        if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()
                || (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue())) {
            intro.setImpDebe(paraImporteAdicional ? dto.getImporteAdicional() : dto.getImporte());
            intro.setImpHaber(0d);
        } else {
            intro.setImpDebe(0d);
            intro.setImpHaber(paraImporteAdicional ? dto.getImporteAdicional() : dto.getImporte());
        }
        intro.setImpImporte(paraImporteAdicional ? dto.getImporteAdicional() : dto.getImporte());
        intro.setIndDesaplicado(0l);
        intro.setIndRefinanciacion(0l);

        intro.setTxtObservaciones(paraImporteAdicional ? dto.getTxtObservacionesImporteAdicional() : dto.getTxtObservaciones());

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            intro.setUsuario(user.getUsername());
        }

        if (dto.getFecCargo() != null && UtilsEnum.instance.compararFechas(dto.getFecCargo(), new Date()) != 0) {
            intro.setFecIntro(dto.getFecCargo());
        } else {
            intro.setFecIntro(new Date());
        }

        intro.setCodCtaPago(dto.getCodCtaPago());

        if (dto.getCodProceso() != null && dto.getCodProceso().intValue() == CodigoProcesoPagoEnum.PAGO_MANUAL.getValue()) {
            CabecerasCajaCODTO cabeceraCaja = findCabeceraCajaYControlBloqueo();

            if (cabeceraCaja != null) {
                intro.setCodCabeceraCaja(cabeceraCaja.getId());

                // Si no se ha establecido una cuenta de pago explícitamente, establecemos la cuenta asociada a la caja
                if (intro.getCodCtaPago() == null) {
                    intro.setCodCtaPago(cajasCOBusiness.findById(cabeceraCaja.getCaja()).getCodCtaContable());
                }
            }
        } else {
            intro.setCodCabeceraCaja(null);
        }

        intro.setTxtNumformatopago(cartera.getTxtNumformatopago());
        intro.setIndFormapago(cartera.getIndFormapago());
        intro.setTxtTitular(cartera.getTxtTitular());
        intro.setCodRemesa(dto.getCodRemesa());

        if (paraImporteAdicional)
            intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.IMPORTE_COBRO_ADICIONAL.getValue());

        introCarteraCOBusiness.create(intro);

        return intro;
    }

    private void avanzarIncidencia(CarteraCODTO cartera) throws BusinessException, RuleException, ApiException {
        if (cartera.getFactura() != null && cartera.getFactura().getId() != null) {
            String codigoTrabajosIncidenciaCerrar = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAGO_DEUDA_CERRAR_INCIDENCIA_EN_COD_TRABAJOS);

            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                codigoTrabajosIncidenciaCerrar = param.getValor();
            }

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setFactura(cartera.getFactura());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.obtenerCodIncidencias(intro);
            if (list != null && !list.isEmpty()) {
                for (IntroCarteraCODTO item : list) {

                    IncidenciasPasosSPDTO incidenciasPasos = incidenciasPasosSPBusiness.findById(new IncidenciasPasosSPDTO(item.getCodIncidencia()));

                    if (codigoTrabajosIncidenciaCerrar != null && //
                            (Objects.equals(incidenciasPasos.getEstado().getId(), EstadosSPEnum.FINAL.getValue()) //
                                    || !Arrays.asList(UtilsEnum.instance.tokenizer(codigoTrabajosIncidenciaCerrar))
                                            .contains(incidenciasPasos.getTrabajo().getId().toString()))) {
                        break;
                    }

                    incidenciasPasosSPBusiness.avanzarIncidencia(incidenciasPasos);
                }
            }
        }
    }

    private CabecerasCajaCODTO findCabeceraCajaYControlBloqueo() throws BusinessException, RuleException, ApiException {
        CabecerasCajaCODTO cabeceraCaja = cabecerasCajaCOBusiness.findCabeceraActiva();

        if (cabeceraCaja != null) {
            if (cajasCOBusiness.estaBloqueada(cabeceraCaja.getCaja().getId())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_AVISO_BLOQUEO));
            }
            return cabeceraCaja;
        } else {
            return null;
        }
    }

    /**
     * @param carteraOriginal
     *            Cartera original sobre la que se va a realizar el pago.
     * @param introCarteraCreado
     *            Nuevo registro creado en introCartera durante el pago.
     */
    private void createMessagePago(CarteraCODTO carteraOriginal, IntroCarteraCODTO introCarteraCreado)
            throws BusinessException, RuleException, ApiException {
        try {
            boolean create;
            ParamGSDTO param;

            /*
             * Ahora que los mensajes de MQ se crean directamente en BD, damos la opción de que se creen todos los mensajes de pago
             */
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CREATE_MESSAGE_PAGO_ALL_CODIGO_PROCESO_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                create = true;
            } else {
                create = introCarteraCreado.getCodOrigenIntro() != null
                        && introCarteraCreado.getCodOrigenIntro().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getValue();
            }

            if (create) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.setSerializationInclusion(Include.NON_NULL);

                MessagePagoManualDTO messagePagoManual = new MessagePagoManualDTO();
                messagePagoManual.setCodEjecucion(0);
                messagePagoManual.setCartera(carteraOriginal);
                messagePagoManual.setIntroCarteraCreado(introCarteraCreado);

                messageMQBusiness.create(new MessageMQDTO(mapper.writeValueAsString(messagePagoManual), new QueueMQDTO(ConstantesMQ.Queues.PAGO)));
            }
        } catch (JsonProcessingException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * <p>
     * El parametro que controla el funcionamiento de las notificaciones es RED_SYS_NOTIFICACION_PAGO_RECIBIDO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR.
     * </p>
     * 
     * <p>
     * Funcionamiento:
     * </p>
     * 
     * <lu>
     * 
     * <li>Si no existe se notificará todos los pagos.</li>
     * 
     * <li>Si existe y el pago no tiene asociada una incidencia no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia y está cerrada no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia, no está cerrada y no está en los trabajos indicados en el parámetro se cierra la
     * incidencia y no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia, no está cerrada y está en los trabajos indicados en el parámetro se notifica el
     * pago.</li>
     * 
     * </lu>
     */
    private void notificarPago(CarteraCODTO cartera) {
        try {
            if (cartera == null)
                return;

            if (cartera.getFactura() == null || cartera.getFactura().getId() == null)
                return;

            ParamGSDTO param = null;
            String asunto = null;
            String mails = null;
            String urlClienteGossan = null;
            String codigoTrabajosIncidenciaNotificar = null;
            MailDTO mail = new MailDTO();
            Map<String, String> params = new HashMap<>();
            boolean notificar = true;

            // Si no existe el parámetro con los mail de destino consideramos que no se quiere utilizar la funcionalidad
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_MAILS);
            if (param == null || StringUtils.isEmpty(param.getValor())) {
                return;
            } else {
                mails = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_ASUNTO);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                asunto = param.getValor();
            } else {
                logger.info("Falta el parámetro {}", FinalParamGSEnum.NOTIFICACION_PAGO_ASUNTO.name());
                return;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                urlClienteGossan = param.getValor();
            } else {
                logger.info("Falta el parámetro {}", FinalParamGSEnum.NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN.name());
                return;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                codigoTrabajosIncidenciaNotificar = param.getValor();
            }

            // Verifico los diferentes estado en los que se tiene que parar el proceso de notificación
            if (codigoTrabajosIncidenciaNotificar != null) {
                notificar = false;

                IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
                introCartera.setFactura(cartera.getFactura());
                List<IntroCarteraCODTO> listIntroCartera = introCarteraCOBusiness.obtenerCodIncidencias(introCartera);

                if (listIntroCartera != null && !listIntroCartera.isEmpty()) {

                    for (IntroCarteraCODTO iIntroCartera : listIntroCartera) {

                        IncidenciasPasosSPDTO incidenciasPasos = incidenciasPasosSPBusiness
                                .findById(new IncidenciasPasosSPDTO(iIntroCartera.getCodIncidencia()));

                        if (Arrays.asList(UtilsEnum.instance.tokenizer(codigoTrabajosIncidenciaNotificar))
                                .contains(incidenciasPasos.getTrabajo().getId().toString())) {
                            notificar = true;
                        }
                    }
                }
            }

            if (notificar) {
                mail.setSubject(asunto);
                mail.setTemplate(new FileDTO(MailBusiness.TEMPLATE_DISK_CLIENT_NOTIFICACION_PAGO));
                mail.setMails(new ArrayList<>());

                for (String m : UtilsEnum.instance.tokenizer(mails)) {
                    if (EmailValidator.instance.validarMail(m)) {
                        mail.getMails().add(m);
                    }
                }

                if (!mail.getMails().isEmpty()) {
                    ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));

                    params.put("codCliente", cliente.getId().toString());
                    params.put("cliente", cliente.getName());
                    params.put("numFactura", cartera.getFactura().getNumFactura());
                    params.put("impFactura", cartera.getImpSaldo().toString());
                    params.put("email", StringUtils.isBlank(cliente.getTxtEmail()) ? "" : cliente.getTxtEmail());
                    params.put("telefono1", StringUtils.isBlank(cliente.getTxtNumtelf1()) ? "" : cliente.getTxtNumtelf1());
                    params.put("telefono2", StringUtils.isBlank(cliente.getTxtNumtelf2()) ? "" : cliente.getTxtNumtelf2());
                    params.put("urlCliente", new StringBuilder(urlClienteGossan).append(cliente.getId()).toString());

                    mail.setParamsTemplate(params);

                    mailBusiness.config();
                    mailBusiness.sendMail(mail);
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setCanceladoCOBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        this.canceladoCOBusiness = canceladoCOBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    public void setOperacionesCajaCOBusiness(IOperacionesCajaCOBusiness operacionesCajaCOBusiness) {
        this.operacionesCajaCOBusiness = operacionesCajaCOBusiness;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public void setCajasCOBusiness(ICajasCOBusiness cajasCOBusiness) {
        this.cajasCOBusiness = cajasCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }
}
