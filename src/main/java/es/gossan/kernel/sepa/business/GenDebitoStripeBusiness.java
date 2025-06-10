package es.gossan.kernel.sepa.business;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.stripe.Stripe;
import com.stripe.model.Charge;
import com.stripe.model.Customer;
import com.stripe.model.CustomerCollection;
import com.stripe.model.PaymentIntent;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.GenDebitoDTO;
import es.gossan.common.dto.app.co.cobros.RemesaCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IRemesaCOBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GenDebitoStripeBusiness implements IGenDebitoBusiness {

    private static final String CONFIRM_PARAM = "confirm";
    private static final String OFF_SESSION_PARAM = "off_session";
    private static final String DQUOTE = "\"";
    private static final String FULL_STOP = ".";
    private static final String COMMA = ",";
    private static final String SEMICOLON = ";";
    private static final String STRIPE = "STRIPE";
    private static final String SUCCEEDED_STATUS = "succeeded";
    private static final String EUR_CUR = "eur";
    private static final String EMAIL_PARAM = "email";
    private static final String DESCRIPTION_PARAM = "description";
    private static final String CUSTOMER_PARAM = "customer";
    private static final String CURRENCY_PARAM = "currency";
    private static final String AMOUNT_PARAM = "amount";

    private static final Logger logger = LoggerFactory.getLogger(GenDebitoStripeBusiness.class);

    private ICarteraCOBusiness carteraCOBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IMailBusiness mailBusiness;
    private IRemesaCOBusiness remesaCOBusiness;
    protected IUtilsMessages utilsMessages;
    private IContextApp contextApp;

    private String directorioBase;
    private double cargo;

    public void init() {
        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (p != null)
                directorioBase = StringUtils.trim(p.getValor());

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_STRIPE);
            if (p != null)
                Stripe.apiKey = p.getValor();

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_STRIPE_CARGO);
            if (p != null)
                try {
                    cargo = Double.parseDouble(p.getValor());
                } catch (Exception ex) {
                    cargo = 1;
                }
            else {
                cargo = 1;
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void doRemesa(GenDebitoDTO dto) throws BusinessException {
        GosUserDTO user = contextApp.getUser();
        long time = System.currentTimeMillis();
        SimpleDateFormat formatoFechaLarga = new SimpleDateFormat("yyyyMMddHHmmss");
        SimpleDateFormat formatoFechaEnRemesa = new SimpleDateFormat("yyyyMMdd");
        DecimalFormat df = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);

        List<Path> remesasFiles = new ArrayList<>();

        logger.info("GENDEBITO-GB Iniciado");
        logger.info("GENDEBITO-GB params {nombre_fichero: '{}'}", dto.getNombreFichero());
        logger.info("GENDEBITO-GB params {forma_pago: '{}'}", dto.getCodFormaPago());
        logger.info("GENDEBITO-GB params {simulacion: '{}'}", dto.isSimulacion());
        logger.info("GENDEBITO-GB params {remesa_express: '{}'}", dto.isRemesaExpress());
        logger.info("GENDEBITO-GB params {usuario: '{}'}", user.getUsername());

        String fileName = "";
        BufferedWriter writer = null;

        try {
            List<CarteraCODTO> listadoCobros = carteraCOBusiness.remesaStripe(
                    CarteraCODTO.builder().indFormapago(dto.getCodFormaPago()).indRemesaExpres(dto.isRemesaExpress() ? 1 : null).build());

            if (listadoCobros != null && !listadoCobros.isEmpty()) {

                fileName = ((dto.isSimulacion()) ? "SIM_" : "") + "PM" + formatoFechaLarga.format(new Date()) + dto.getNombreFichero() + ".csv";
                Path path = Paths.get(directorioBase + System.getProperty("file.separator") + fileName);

                writer = new BufferedWriter(new FileWriter(path.toFile()));

                StringBuilder sbuild = null;
                Long codIntro = null;
                Integer codError = null;
                String desError = "";
                ClienteCCDTO cliente = null;
                CollectionsCODTO pago = null;
                RemesaCODTO remesa = null;

                Map<String, Object> params = new HashMap<>();

                if (!dto.isSimulacion()) {
                    remesa = new RemesaCODTO();
                    remesa.setFicheroRemesa(fileName);
                    remesa.setFecEnRemesa(formatoFechaEnRemesa.format(new Date()));
                    remesa.setUsuario(user.getUsername());
                    remesaCOBusiness.create(remesa);
                } else {
                    remesa = new RemesaCODTO();
                    remesa.setId(-1l);
                }

                // cabecera fichero status
                writer.write(
                        "Estado;Codigo Error;Desc. Error;Referencia;NFactura;Fecha Generacion;Importe;Importe Con Recargo;Codigo Cliente;Nombre Cliente;Stripe ID;Stripe Forma Pago;Id Transaccion;Estado Transaccion;");
                writer.newLine();

                PaymentIntent paymentIntent = null;
                Charge charge = null;
                Customer c = null;
                CustomerCollection clients = null;
                List<Customer> clist = null;
                String descripcion = "";
                for (CarteraCODTO cartera : listadoCobros) {

                    try {
                        cliente = clienteCCBusiness.obtenerClienteMail(new ClienteCCDTO(cartera.getCodCliente()));

                        params.put(EMAIL_PARAM, cliente.getTxtEmail());
                        clients = Customer.list(params);

                        clist = null;
                        if (clients != null && clients.getData().size() == 1) {
                            clist = clients.getData();
                            if (clist != null && !clist.isEmpty()) {
                                c = clist.get(0);

                                if (dto.getCodFormaPago() != null) {
                                    if (!dto.isSimulacion()) {

                                        descripcion = "";
                                        if (cartera.getFactura() != null && !StringUtils.isEmpty(cartera.getFactura().getNumFactura())) {
                                            descripcion = "NF " + cartera.getFactura().getNumFactura() + " - ";
                                        }
                                        descripcion += String.valueOf(cartera.getId());

                                        Map<String, Object> paramsCharge = new HashMap<>();
                                        paramsCharge.put(AMOUNT_PARAM, (int) Math.round(cartera.getImpDebe() * cargo * 100));
                                        paramsCharge.put(CURRENCY_PARAM, EUR_CUR);
                                        paramsCharge.put(CUSTOMER_PARAM, c.getId());
                                        paramsCharge.put(DESCRIPTION_PARAM, descripcion);
                                        paramsCharge.put(OFF_SESSION_PARAM, true);
                                        paramsCharge.put(CONFIRM_PARAM, true);

                                        paymentIntent = PaymentIntent.create(paramsCharge);
                                        charge = getChargeFromPaymentIntent(paymentIntent);
                                        charge.setId("P " + cartera.getId());

                                        if (!SUCCEEDED_STATUS.equalsIgnoreCase(charge.getStatus())) {
                                            codError = Integer.valueOf(charge.getFailureCode());
                                            desError = charge.getFailureMessage();
                                        } else {
                                            codError = null;
                                            desError = "";
                                            pago = new CollectionsCODTO();
                                            pago.setCodIntroCartera(cartera.getId());
                                            pago.setImporte(cartera.getImpDebe());
                                            pago.setCodRemesa(remesa.getId());
                                            pago.setCodCliente(cartera.getCodCliente());
                                            pago.setCodProceso(CodigoProcesoPagoEnum.STRIPE.getValue());

                                            pago.setCodFormaPago(cartera.getIndFormapago());
                                            pago.setTxtFormaPago(cartera.getTxtNumformatopago());
                                            if (cartera.getFactura() != null) {
                                                pago.setNumfactinterno(cartera.getFactura().getId());
                                                pago.setNumFact(cartera.getFactura().getNumFactura());
                                            }
                                            pago.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
                                            pago.setFecCargo(new Date());
                                            pago.setFecIntro(new Date());
                                            pago.setRealizaPago(3);
                                            pago.setTxtObservaciones(STRIPE + " " + charge.getId());
                                            pago.setCheckBloqueaoCliente(false);
                                            codIntro = collectionCOBusiness.vfnPagos(pago);
                                            pago = null;
                                        }
                                    }
                                } else {
                                    codError = 2;
                                    desError = "El cliente no tiene ninguna forma de pago con tarjeta";
                                }
                            }
                        } else {
                            codError = 1;
                            desError = "El cliente no existe en Stripe";
                        }

                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        codError = 1;
                        desError = ex.getMessage();
                    }

                    // write status line:
                    sbuild = new StringBuilder();
                    sbuild.append(codError != null ? "Error" : "OK").append(SEMICOLON).append(codError != null ? String.valueOf(codError) : "")
                            .append(SEMICOLON).append(desError).append(SEMICOLON)

                            .append(codIntro != null ? codIntro : -1).append(SEMICOLON)

                            .append(cartera.getFactura().getNumFactura()).append(SEMICOLON)

                            .append(formatoFechaEnRemesa.format(cartera.getFecGeneracion())).append(SEMICOLON)

                            .append(StringUtils.replace(df.format(cartera.getImpDebe()), COMMA, FULL_STOP)).append(SEMICOLON)
                            .append(StringUtils.replace(df.format(cartera.getImpDebe() * cargo), COMMA, FULL_STOP)).append(SEMICOLON)

                            .append(cartera.getCodCliente()).append(SEMICOLON).append(DQUOTE).append(cliente.getName()).append(DQUOTE)
                            .append(SEMICOLON)

                            .append(c != null ? c.getId() : "-").append(SEMICOLON) //
                            .append(chargeIsNotNull(charge) ? charge.getSource().getId() : "-").append(SEMICOLON) //

                            .append(charge != null ? charge.getId() : "").append(SEMICOLON) //
                            .append(charge != null ? charge.getStatus() : "").append(SEMICOLON);
                    c = null;
                    codError = null;
                    desError = "";
                    cartera = null;
                    cliente = null;
                    codIntro = null;
                    charge = null;
                    paymentIntent = null;
                    writer.write(sbuild.toString());
                    writer.newLine();
                }
            }
        } catch (Exception ex) {
            logger.info("GENDEBITO-GB Se han producido errores");
            logger.error(ex.getMessage(), ex);

            if (remesasFiles != null && !remesasFiles.isEmpty()) {
                for (Path p : remesasFiles) {
                    try {
                        if (Files.exists(p, LinkOption.NOFOLLOW_LINKS)) {
                            logger.error("Se borra fichero por errore en remesa: [{}]", p);
                            Files.delete(p);
                        }
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
            remesasFiles = null;
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        logger.info("GENDEBITO-GB Finalizado");
        logger.info("GENDEBITO-GB TIEMPO TOTAL (s): {}", (double) (System.currentTimeMillis() - time) / 1000);

        if (!StringUtils.isBlank(dto.getCorreoNotificacion())) {
            Map<String, String> mapMail = new HashMap<>();

            mapMail.put("resumen",
                    utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success") + "<br/> Fichero: " + fileName);
            mapMail.put("proceso", "GOSBILLING COBROS STRIPE");

            MailDTO mailDto = new MailDTO();

            mailDto.setSubject("Proceso Stripe finalizado");
            mailDto.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(dto.getCorreoNotificacion())));
            mailDto.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_RESOURCES_NOTIFICACION_CLIENTE));
            mailDto.setParamsTemplate(mapMail);

            try {
                mailBusiness.configFromSystem();
                mailBusiness.sendMail(mailDto);
            } catch (ApiMailException | BusinessMailException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private boolean chargeIsNotNull(Charge charge) {
        return charge != null && charge.getSource() != null && charge.getSource().getId() != null;
    }

    private Charge getChargeFromPaymentIntent(PaymentIntent paymentIntent) {
        Charge charge = null;
        if (paymentIntent != null && paymentIntent.getCharges() != null && paymentIntent.getCharges().getData() != null
                && !paymentIntent.getCharges().getData().isEmpty()) {
            charge = paymentIntent.getCharges().getData().get(0);
        }
        return charge;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setRemesaCOBusiness(IRemesaCOBusiness remesaCOBusiness) {
        this.remesaCOBusiness = remesaCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}
