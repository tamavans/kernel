package es.gossan.kernel.sepa.business;

import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.CountryCode;
import org.iban4j.Iban;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.GenDebitoDTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.dto.app.co.cobros.RemesaCODTO;
import es.gossan.common.dto.app.ge.BancosGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IRemesaCOBusiness;
import es.gossan.kernel.app.ge.data.business.IBancosGEBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.sepa.dto.ChargeBearerType1Code;
import es.gossan.kernel.sepa.dto.DirectDebitTransactionInformation9;
import es.gossan.kernel.sepa.dto.Document;
import es.gossan.kernel.sepa.dto.GenericOrganisationIdentification1;
import es.gossan.kernel.sepa.dto.GenericPersonIdentification1;
import es.gossan.kernel.sepa.dto.ObjectFactory;
import es.gossan.kernel.sepa.dto.PaymentInstructionInformation4;
import es.gossan.kernel.sepa.dto.PaymentMethod2Code;
import es.gossan.kernel.sepa.dto.SequenceType1Code;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GenDebitoBusiness implements Serializable, IGenDebitoBusiness {

    private static final long serialVersionUID = 2980645064939488313L;

    private static Logger logger = LoggerFactory.getLogger(GenDebitoBusiness.class);

    private IParamGSBusiness paramGSBusiness = null;
    private IFacturaBIBusiness facturaBIBusiness = null;
    private ICarteraCOBusiness carteraCOBusiness = null;
    private transient ICollectionCOBusiness collectionCOBusiness = null;
    private transient IMailBusiness mailBusiness = null;
    private IFormasPagoCOBusiness formasPagoCOBusiness = null;
    private IBancosGEBusiness bancosGEBusiness;
    private IRemesaCOBusiness remesaCOBusiness;
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    private transient IUtilsMessages utilsMessages;
    private transient IContextApp contextApp;

    private String directorioBase;
    private boolean forceRECURR;
    private boolean tipDocum8;

    private DecimalFormat formatoCodigoVerificacionIDSEPA = new DecimalFormat("00");
    private SimpleDateFormat formatoFechaFactura = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);
    private Map<String, String> bancos = null;
    private Set<String> noUEAccounts = Collections.emptySet();

    public void init() {
        try {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_GENDEBITO_TIPODOCUM_8);
            tipDocum8 = (p != null && StringUtils.equals("1", p.getValor()));

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_GENDEBITO);
            if (p != null)
                directorioBase = StringUtils.trim(p.getValor());

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_GENDEBITO_FORCE_RCURR);
            forceRECURR = (p != null && !StringUtils.isBlank(p.getValor()));

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_GENDEBITO_NO_UE_ACCOUNT);
            if (p != null && StringUtils.isNotBlank(p.getValor())) {
                noUEAccounts = new TreeSet<>();
                noUEAccounts.addAll(Arrays.asList(UtilsEnum.instance.tokenizer(p.getValor())));
            }

            bancos = new HashMap<>();
            List<BancosGEDTO> blist = bancosGEBusiness.findAll(null);
            if (blist != null && !blist.isEmpty()) {
                for (BancosGEDTO ele : blist) {
                    bancos.put(ele.getCodBanco(), ele.getTxtSWIFT());
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    public void doRemesa(GenDebitoDTO dto) throws BusinessException, RuleException {
        synchronized (GenDebitoBusiness.class) {

            GosUserDTO user = contextApp.getUser();

            long time = System.currentTimeMillis();
            SimpleDateFormat formatoFechaLarga = new SimpleDateFormat("yyyyMMddHHmmss");

            List<Path> remesasFiles = new ArrayList<>();

            logger.info("GENDEBITO-GB Iniciado");
            logger.info("GENDEBITO-GB params {nombre_fichero: '{}'}", dto.getNombreFichero());
            logger.info("GENDEBITO-GB params {forma_cobro: '{}'}", dto.getCodFormaPagoDestino());
            logger.info("GENDEBITO-GB params {forma_pago: '{}'}", dto.getCodFormaPago());
            logger.info("GENDEBITO-GB params {remesa_express: '{}'}", dto.isRemesaExpress());
            logger.info("GENDEBITO-GB params {simulacion: '{}'}", dto.isSimulacion());
            logger.info("GENDEBITO-GB params {tipoDocum8: '{}'}", tipDocum8);
            logger.info("GENDEBITO-GB params {fecha_cobro: '{}'}",
                    (dto.getFechaCobro() != null ? formatoFechaLarga.format(dto.getFechaCobro()) : "null"));
            logger.info("GENDEBITO-GB params {usuario: '{}'}", user != null ? user.getUsername() : "");

            try {

                // si se elige banco destino generamos una remesa única, si además se indica la forma de pago a remesar se filtrar en cartera y no
                // aquí.
                // si no se elige banco destino y si, forma pago a remesar, se filtrará aquí y despues tb en cartera.
                FormaPagoCODTO filtro = new FormaPagoCODTO();
                if (dto.getCodFormaPagoDestino() != null) {
                    filtro.setId(dto.getCodFormaPagoDestino());
                } else {
                    if (dto.getCodFormaPago() != null) {
                        filtro.setId(dto.getCodFormaPago());
                    }
                }
                filtro.setFiltroN19(Boolean.TRUE);
                List<FormaPagoCODTO> lfp = formasPagoCOBusiness.find(filtro);

                RemesaCODTO remesa = null;
                ObjectFactory objectFactory = new ObjectFactory();

                Document sepa = null;
                Path path = null;
                List<Path> resumenFicheros = new ArrayList<>();
                SimpleDateFormat formatoFechaEnRemesa = new SimpleDateFormat("yyyyMMdd");

                // contadores
                int numOperacionesTotales = 0;
                double sumTotal = 0;

                // datos presentador
                String presentadorNombre = null;
                String presentadorIdFis = null;
                String presentadorSufijo = null;
                boolean esPresentadorPersona = false;

                String auxNombre = "";
                for (FormaPagoCODTO formapago : lfp) {
                    numOperacionesTotales = 0;
                    sumTotal = 0;

                    if (StringUtils.isBlank(dto.getNombreFichero()))
                        dto.setNombreFichero(formatoFechaLarga.format(new Date()));
                    auxNombre = formapago.getName() + "_" + formapago.getCodCCCCobro() + "_" + dto.getNombreFichero();
                    path = Paths
                            .get(directorioBase + System.getProperty("file.separator") + ((dto.isSimulacion()) ? "SIM_" : "") + auxNombre + ".xml");
                    resumenFicheros.add(path);
                    int identificadorBloque = 0;

                    // creamos la información del pago. Por acreedor FIRST /RCURR
                    PaymentInstructionInformation4 acreedorFIRST = objectFactory.createPaymentInstructionInformation4();
                    PaymentInstructionInformation4 acreedorRECURR = objectFactory.createPaymentInstructionInformation4();

                    // si se indica una forma de pago general, solo usamos esa; si se indica una forma de pago destino (forma cobro) todos van al
                    // mismo
                    // fichero luego no filtramos por forma de pago, si es no se indica esata filtramos por la forma de pago que estamos trabajando.
                    List<CarteraCODTO> listadoCobros = carteraCOBusiness
                            .sepa(new CarteraCODTO().setIndFormapagoObject(dto.getCodFormaPago() != null ? dto.getCodFormaPago() :

                                    (dto.getCodFormaPagoDestino() != null ? null : formapago.getId())).setTipDocumObject(tipDocum8 ? 8l : null)
                                    .setIndRemesaExtraObject(dto.isRemesaExpress() ? 1 : null));
                    if (listadoCobros == null || listadoCobros.isEmpty()) {
                        continue;
                    } else {

                        if (Files.exists(path)) {
                            logger.warn("Ya existe un fichero con el mismo nombre {}", path.getFileName());
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_GEN_DEBITO_FILE_EXISTS) + " ("
                                    + path.getFileName() + ")");
                        }

                        // crear y obtener codigo remesa
                        if (!dto.isSimulacion()) {
                            remesa = new RemesaCODTO();
                            remesa.setFicheroRemesa(auxNombre);
                            remesa.setFecEnRemesa(formatoFechaEnRemesa.format(dto.getFechaCobro()));
                            if (user != null) {
                                remesa.setUsuario(user.getUsername());
                            }
                            remesaCOBusiness.create(remesa);
                        } else {
                            remesa = new RemesaCODTO();
                            remesa.setId(-1l);
                        }

                        // creamos el documento y la cabecera
                        sepa = objectFactory.createDocument();
                        sepa.setCstmrDrctDbtInitn(objectFactory.createCustomerDirectDebitInitiationV02());
                        sepa.getCstmrDrctDbtInitn().setGrpHdr(objectFactory.createGroupHeader39());
                        sepa.getCstmrDrctDbtInitn().getGrpHdr()
                                .setMsgId((Boolean.TRUE.equals(formapago.getBindFinanciacion()) ? "FSDD_" : "") + String.valueOf(remesa.getId()));
                        sepa.getCstmrDrctDbtInitn().getGrpHdr().setCreDtTm(new Date());

                        // presentador
                        if (!StringUtils.isBlank(formapago.getTxtPresentadorAlter()) && !StringUtils.isBlank(formapago.getIndFiscalAlter())) {
                            presentadorNombre = StringUtils.trim(formapago.getTxtPresentadorAlter());
                            presentadorIdFis = StringUtils.trim(formapago.getIndFiscalAlter());
                            presentadorSufijo = StringUtils.trim(formapago.getIndSufijoAlter());
                            esPresentadorPersona = Boolean.TRUE.equals(formapago.getBindPersonaAlter());
                        } else {
                            presentadorNombre = StringUtils.trim(formapago.getTxtPresentador());
                            presentadorIdFis = StringUtils.trim(formapago.getIndFiscal());
                            presentadorSufijo = StringUtils.trim(formapago.getIndSufijoEnvio());
                            esPresentadorPersona = formapago.getIndPersona() != null && formapago.getIndPersona().intValue() == 1;
                        }
                        sepa.getCstmrDrctDbtInitn().getGrpHdr().setInitgPty(objectFactory.createPartyIdentification32());
                        sepa.getCstmrDrctDbtInitn().getGrpHdr().getInitgPty().setNm(replaceNotAllowedCharacters(presentadorNombre));
                        sepa.getCstmrDrctDbtInitn().getGrpHdr().getInitgPty().setId(objectFactory.createParty6Choice());

                        if (!esPresentadorPersona) {
                            sepa.getCstmrDrctDbtInitn().getGrpHdr().getInitgPty().getId().setOrgId(objectFactory.createOrganisationIdentification4());
                            GenericOrganisationIdentification1 other = objectFactory.createGenericOrganisationIdentification1();
                            sepa.getCstmrDrctDbtInitn().getGrpHdr().getInitgPty().getId().getOrgId().getOthr().add(other);
                            if (dto.isSimulacion()) {
                                other.setId("SIMULACION");
                            } else {
                                other.setId(calcularIdentificador(presentadorIdFis, presentadorSufijo));
                            }
                            other.setSchmeNm(objectFactory.createOrganisationIdentificationSchemeName1Choice());
                        } else {
                            sepa.getCstmrDrctDbtInitn().getGrpHdr().getInitgPty().getId().setPrvtId(objectFactory.createPersonIdentification5());
                            GenericPersonIdentification1 other = objectFactory.createGenericPersonIdentification1();
                            sepa.getCstmrDrctDbtInitn().getGrpHdr().getInitgPty().getId().getPrvtId().getOthr().add(other);
                            if (dto.isSimulacion()) {
                                other.setId("SIMULACION");
                            } else {
                                other.setId(calcularIdentificador(presentadorIdFis, presentadorSufijo));
                            }
                            other.setSchmeNm(objectFactory.createPersonIdentificationSchemeName1Choice());
                        }

                        DirectDebitTransactionInformation9 cobro = null;
                        ReferenciasRemesaCODTO mandato = null;
                        List<ReferenciasRemesaCODTO> listaMandato = null;
                        FacturaBIDTO factura = null;
                        Map<Long, ReferenciasRemesaCODTO> cacheModificado = new HashMap<>();
                        Map<Long, ReferenciasRemesaCODTO> cacheNuevos = new HashMap<>();
                        for (CarteraCODTO cartera : listadoCobros) {
                            cobro = objectFactory.createDirectDebitTransactionInformation9();
                            cobro.setInstdAmt(objectFactory.createActiveOrHistoricCurrencyAndAmount());
                            numOperacionesTotales++;
                            sumTotal += cartera.getImpDebe();
                            cobro.getInstdAmt().setValue(cartera.getImpDebe());
                            cobro.getInstdAmt().setCcy("EUR");
                            cobro.setDrctDbtTx(objectFactory.createDirectDebitTransaction6());
                            cartera.setTxtNumformatopago(StringUtils.replace(StringUtils.replace(cartera.getTxtNumformatopago(), " ", ""), "-", ""));

                            // proposito
                            if (!StringUtils.isBlank(formapago.getPropositoPago())) {
                                cobro.setPurp(objectFactory.createPurpose2Choice());
                                cobro.getPurp().setCd(formapago.getPropositoPago());
                            }

                            // > Datos del mandato
                            cobro.getDrctDbtTx().setMndtRltdInf(objectFactory.createMandateRelatedInformation6());
                            mandato = null;
                            if (this.referenciasRemesaCOBusiness.tipoCliente(new ReferenciasRemesaCODTO(cartera.getCodCliente())) > 0) {
                                listaMandato = this.referenciasRemesaCOBusiness.find(new ReferenciasRemesaCODTO(cartera.getCodCliente()));
                                if (listaMandato != null && !listaMandato.isEmpty()) {
                                    for (ReferenciasRemesaCODTO rman : listaMandato) {
                                        if (StringUtils.equalsIgnoreCase(cartera.getTxtNumformatopago(), rman.getTxtCtaAct())) {
                                            mandato = rman;
                                            break;
                                        }
                                    }
                                }
                            } else {
                                mandato = this.referenciasRemesaCOBusiness.findById(new ReferenciasRemesaCODTO(cartera.getCodCliente()), false);
                            }

                            if (mandato != null) {
                                if (StringUtils.isBlank(mandato.getTxtCtaAct()))
                                    mandato.setTxtCtaAct(StringUtils.replace(StringUtils.replace(mandato.getTxtCtaAct(), " ", ""), "-", ""));
                                if (StringUtils.isBlank(mandato.getTxtCtaAnt()))
                                    mandato.setTxtCtaAnt(StringUtils.replace(StringUtils.replace(mandato.getTxtCtaAnt(), " ", ""), "-", ""));
                            }

                            // el mandato existe
                            if (mandato != null && !StringUtils.isBlank(mandato.getRefRemesa())
                                    && !cacheNuevos.containsKey(cartera.getCodCliente())) {
                                cobro.getDrctDbtTx().getMndtRltdInf().setMndtId(mandato.getRefRemesa());

                                // hay que comprobar si hay cambios en el num de cuenta.
                                if (!StringUtils.equals(cartera.getTxtNumformatopago(), StringUtils.trim(mandato.getTxtCtaAct()))
                                        || cacheModificado.containsKey(cartera.getCodCliente())) {
                                    // no son iguales va por FIRST
                                    if (cacheModificado.containsKey(cartera.getCodCliente())) {
                                        mandato = cacheModificado.get(cartera.getCodCliente());
                                    } else {
                                        mandato.setTxtCtaAnt(mandato.getTxtCtaAct());
                                        mandato.setTxtCtaAct(cartera.getTxtNumformatopago());
                                        if (mandato.getFecMandato() == null) {
                                            GregorianCalendar gc = new GregorianCalendar();
                                            gc.add(Calendar.DAY_OF_YEAR, -1);
                                            mandato.setFecMandato(gc.getTime());
                                        }
                                        mandato.setCodRemesa(remesa.getId());
                                        cacheModificado.put(cartera.getCodCliente(), mandato);
                                        if (!dto.isSimulacion()) {
                                            referenciasRemesaCOBusiness.actualizarCuenta(mandato);
                                        }
                                    }
                                    // detalle de la modificacion
                                    cobro.getDrctDbtTx().getMndtRltdInf().setAmdmntInd(Boolean.TRUE);
                                    cobro.getDrctDbtTx().getMndtRltdInf().setAmdmntInfDtls(objectFactory.createAmendmentInformationDetails6());

                                    if (mismaEntidad(mandato)) {
                                        cobro.getDrctDbtTx().getMndtRltdInf().getAmdmntInfDtls()
                                                .setOrgnlDbtrAcct(objectFactory.createCashAccount16());
                                        cobro.getDrctDbtTx().getMndtRltdInf().getAmdmntInfDtls().getOrgnlDbtrAcct()
                                                .setId(objectFactory.createAccountIdentification4Choice());
                                        cobro.getDrctDbtTx().getMndtRltdInf().getAmdmntInfDtls().getOrgnlDbtrAcct().getId()
                                                .setIBAN(mandato.getTxtCtaAnt());
                                        acreedorRECURR.getDrctDbtTxInf().add(cobro);
                                    } else {
                                        // diferente entidad bancaria.
                                        cobro.getDrctDbtTx().getMndtRltdInf().getAmdmntInfDtls()
                                                .setOrgnlDbtrAgt(objectFactory.createBranchAndFinancialInstitutionIdentification4());
                                        cobro.getDrctDbtTx().getMndtRltdInf().getAmdmntInfDtls().getOrgnlDbtrAgt()
                                                .setFinInstnId(objectFactory.createFinancialInstitutionIdentification7());
                                        cobro.getDrctDbtTx().getMndtRltdInf().getAmdmntInfDtls().getOrgnlDbtrAgt().getFinInstnId()
                                                .setOthr(objectFactory.createGenericFinancialIdentification1());
                                        // Same Mandate with new debtor agent
                                        cobro.getDrctDbtTx().getMndtRltdInf().getAmdmntInfDtls().getOrgnlDbtrAgt().getFinInstnId().getOthr()
                                                .setId("SMNDA");

                                        if (forceRECURR) {
                                            acreedorRECURR.getDrctDbtTxInf().add(cobro);
                                        } else {
                                            acreedorFIRST.getDrctDbtTxInf().add(cobro);
                                        }
                                    }
                                } else {
                                    // va por recurr no hay cambios.
                                    acreedorRECURR.getDrctDbtTxInf().add(cobro);
                                }
                            } else {
                                if (cacheNuevos.containsKey(cartera.getCodCliente())) {
                                    mandato = cacheNuevos.get(cartera.getCodCliente());
                                } else {
                                    mandato = new ReferenciasRemesaCODTO(cartera.getCodCliente());
                                    GregorianCalendar gc = new GregorianCalendar();
                                    gc.add(Calendar.DAY_OF_YEAR, -1);
                                    mandato.setFecMandato(gc.getTime());
                                    mandato.setTxtCtaAct(cartera.getTxtNumformatopago());
                                    mandato.setCodRemesa(remesa.getId());
                                    mandato.setCodCliente(cartera.getCodCliente());
                                    cacheNuevos.put(cartera.getCodAbonado(), mandato);
                                    if (!dto.isSimulacion()) {
                                        referenciasRemesaCOBusiness.create(mandato);
                                    }
                                }

                                cobro.getDrctDbtTx().getMndtRltdInf().setMndtId(mandato.getRefRemesa());
                                // No exsite va por first, lo creamos y lo apuntamos.
                                if (forceRECURR) {
                                    acreedorRECURR.getDrctDbtTxInf().add(cobro);
                                } else {
                                    acreedorFIRST.getDrctDbtTxInf().add(cobro);
                                }
                            }

                            cobro.getDrctDbtTx().getMndtRltdInf().setDtOfSgntr(mandato.getFecMandato());
                            // <Fin datos del mandato
                            if (!dto.isSimulacion()) {
                                cobro.setDbtrAgt(objectFactory.createBranchAndFinancialInstitutionIdentification4());
                                cobro.getDbtrAgt().setFinInstnId(objectFactory.createFinancialInstitutionIdentification7());

                                configBIC(cobro, cartera);
                            }

                            cobro.setDbtrAcct(objectFactory.createCashAccount16());
                            cobro.getDbtrAcct().setId(objectFactory.createAccountIdentification4Choice());
                            cobro.getDbtrAcct().getId().setIBAN(cartera.getTxtNumformatopago());

                            factura = null;
                            // datos de la factura.
                            if (cartera.getFactura() != null && cartera.getFactura().getId() != null) {
                                factura = facturaBIBusiness.findHeader(cartera.getFactura());
                            }
                            cobro.setRmtInf(objectFactory.createRemittanceInformation5());

                            if (factura != null) {
                                cobro.getRmtInf().getUstrd()
                                        .add(StringUtils.replace(
                                                StringUtils.replace(formapago.getTxtDescripcionDefecto(), "%NUMFACTURA%", factura.getNumFactura()),
                                                "%FECHA%", formatoFechaFactura.format(factura.getFecEmision())));
                            } else {
                                if (cartera.getFactura() != null && !StringUtils.isEmpty(cartera.getFactura().getNumFactura())) {
                                    cobro.getRmtInf().getUstrd().add(cartera.getFactura().getNumFactura());
                                } else {
                                    cobro.getRmtInf().getUstrd().add(formapago.getTxtPresentador());
                                }
                            }

                            // datos deudor
                            cobro.setDbtr(objectFactory.createPartyIdentification32());
                            String txtNm = cartera.getTxtTitular();
                            // si no existe titular buscar en factura, si no existe factura, poner un literal fijo.
                            if (StringUtils.isBlank(txtNm)) {
                                if (factura != null && !StringUtils.isBlank(factura.getTitular())) {
                                    txtNm = factura.getTitular();
                                } else {
                                    txtNm = "CLIENTE";
                                }
                            }
                            cobro.getDbtr().setNm(replaceNotAllowedCharacters(txtNm));
                            cobro.getDbtr().setCtctDtls(objectFactory.createContactDetails2());

                            addNoUEAccount(objectFactory, cobro, cartera);

                            if (!dto.isSimulacion()) {
                                CollectionsCODTO pago = new CollectionsCODTO();
                                pago.setCodIntroCartera(cartera.getId());
                                pago.setImporte(cartera.getImpDebe());
                                pago.setCodRemesa(remesa.getId());
                                pago.setCodCliente(cartera.getCodCliente());
                                pago.setCodProceso(CodigoProcesoPagoEnum.PAGO_BANCARIO.getValue());

                                pago.setCodFormaPago(cartera.getIndFormapago());
                                pago.setTxtFormaPago(cartera.getTxtNumformatopago());
                                if (cartera.getFactura() != null) {
                                    pago.setNumfactinterno(cartera.getFactura().getId());
                                    pago.setNumFact(cartera.getFactura().getNumFactura());
                                }
                                pago.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
                                pago.setFecCargo(dto.getFechaCobro());
                                pago.setFecIntro(new Date());
                                pago.setRealizaPago(3);
                                pago.setCheckBloqueaoCliente(false);
                                Long codIntro = collectionCOBusiness.vfnPagos(pago);
                                if (codIntro == null) {
                                    logger.error("Error al remesar  Cliente {} Deuda {} ", cartera.getCodCliente(), cartera.getId());
                                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO)
                                            + String.format(": Cliente %s Deuda %s ", String.valueOf(cartera.getCodCliente()),
                                                    String.valueOf(cartera.getId())));
                                }

                                cobro.setPmtId(objectFactory.createPaymentIdentification1());
                                cobro.getPmtId().setEndToEndId(String.valueOf(codIntro));
                            }

                        }
                    }

                    if (!acreedorFIRST.getDrctDbtTxInf().isEmpty()) {
                        acreedorFIRST.setPmtInfId(sepa.getCstmrDrctDbtInitn().getGrpHdr().getMsgId() + "-" + ++identificadorBloque);
                        acreedorFIRST.setPmtMtd(PaymentMethod2Code.DD);
                        acreedorFIRST.setBtchBookg(Boolean.TRUE);
                        acreedorFIRST.setPmtTpInf(objectFactory.createPaymentTypeInformation20());
                        acreedorFIRST.getPmtTpInf().setSvcLvl(objectFactory.createServiceLevel8Choice());
                        acreedorFIRST.getPmtTpInf().getSvcLvl().setCd("SEPA");
                        acreedorFIRST.getPmtTpInf().setLclInstrm(objectFactory.createLocalInstrument2Choice());
                        acreedorFIRST.getPmtTpInf().getLclInstrm().setCd(obtenerInstrumentoPago(formapago));

                        acreedorFIRST.setReqdColltnDt(dto.getFechaCobro());
                        acreedorFIRST.setCdtr(objectFactory.createPartyIdentification32());
                        acreedorFIRST.getCdtr().setNm(replaceNotAllowedCharacters(formapago.getTxtPresentador()));
                        acreedorFIRST.setCdtrAcct(objectFactory.createCashAccount16());
                        acreedorFIRST.getCdtrAcct().setId(objectFactory.createAccountIdentification4Choice());
                        acreedorFIRST.getCdtrAcct().getId()
                                .setIBAN(StringUtils.replace(StringUtils.replace(formapago.getCodCCCCobro(), " ", ""), "-", ""));
                        acreedorFIRST.getCdtrAcct().setCcy("EUR");
                        if (!dto.isSimulacion()) {
                            acreedorFIRST.setCdtrAgt(objectFactory.createBranchAndFinancialInstitutionIdentification4());
                            acreedorFIRST.getCdtrAgt().setFinInstnId(objectFactory.createFinancialInstitutionIdentification7());
                            acreedorFIRST.getCdtrAgt().getFinInstnId().setBIC(formapago.getBic());
                            acreedorFIRST.setChrgBr(ChargeBearerType1Code.SLEV);
                        }
                        acreedorFIRST.setCdtrSchmeId(objectFactory.createPartyIdentification32());
                        acreedorFIRST.getCdtrSchmeId().setNm(replaceNotAllowedCharacters(formapago.getTxtPresentador()));
                        acreedorFIRST.getCdtrSchmeId().setId(objectFactory.createParty6Choice());
                        acreedorFIRST.getCdtrSchmeId().getId().setPrvtId(objectFactory.createPersonIdentification5());
                        GenericPersonIdentification1 genericperson = objectFactory.createGenericPersonIdentification1();
                        acreedorFIRST.getCdtrSchmeId().getId().getPrvtId().getOthr().add(genericperson);
                        if (dto.isSimulacion()) {
                            genericperson.setId("SIMULAR");
                        } else {
                            genericperson.setId(calcularIdentificador(formapago.getIndFiscal(), formapago.getIndSufijoEnvio()));
                        }
                        genericperson.setSchmeNm(objectFactory.createPersonIdentificationSchemeName1Choice());
                        genericperson.getSchmeNm().setPrtry("SEPA");

                        acreedorFIRST.getPmtTpInf().setSeqTp(SequenceType1Code.FRST);

                        calcularTotales(acreedorFIRST);
                        sepa.getCstmrDrctDbtInitn().getPmtInf().add(acreedorFIRST);
                    }

                    if (!acreedorRECURR.getDrctDbtTxInf().isEmpty()) {
                        acreedorRECURR.setPmtInfId(sepa.getCstmrDrctDbtInitn().getGrpHdr().getMsgId() + "-" + ++identificadorBloque);
                        acreedorRECURR.setPmtMtd(PaymentMethod2Code.DD);
                        acreedorRECURR.setBtchBookg(Boolean.TRUE);
                        acreedorRECURR.setPmtTpInf(objectFactory.createPaymentTypeInformation20());
                        acreedorRECURR.getPmtTpInf().setSvcLvl(objectFactory.createServiceLevel8Choice());
                        acreedorRECURR.getPmtTpInf().getSvcLvl().setCd("SEPA");
                        acreedorRECURR.getPmtTpInf().setLclInstrm(objectFactory.createLocalInstrument2Choice());
                        acreedorRECURR.getPmtTpInf().getLclInstrm().setCd(obtenerInstrumentoPago(formapago));
                        acreedorRECURR.setReqdColltnDt(dto.getFechaCobro());
                        acreedorRECURR.setCdtr(objectFactory.createPartyIdentification32());
                        acreedorRECURR.getCdtr().setNm(replaceNotAllowedCharacters(formapago.getTxtPresentador()));
                        acreedorRECURR.setCdtrAcct(objectFactory.createCashAccount16());
                        acreedorRECURR.getCdtrAcct().setId(objectFactory.createAccountIdentification4Choice());
                        acreedorRECURR.getCdtrAcct().getId()
                                .setIBAN(StringUtils.replace(StringUtils.replace(formapago.getCodCCCCobro(), " ", ""), "-", ""));
                        acreedorRECURR.getCdtrAcct().setCcy("EUR");

                        if (!dto.isSimulacion()) {
                            acreedorRECURR.setCdtrAgt(objectFactory.createBranchAndFinancialInstitutionIdentification4());
                            acreedorRECURR.getCdtrAgt().setFinInstnId(objectFactory.createFinancialInstitutionIdentification7());
                            acreedorRECURR.getCdtrAgt().getFinInstnId().setBIC(formapago.getBic());
                            acreedorRECURR.setChrgBr(ChargeBearerType1Code.SLEV);
                        }

                        acreedorRECURR.setCdtrSchmeId(objectFactory.createPartyIdentification32());
                        acreedorRECURR.getCdtrSchmeId().setNm(replaceNotAllowedCharacters(formapago.getTxtPresentador()));
                        acreedorRECURR.getCdtrSchmeId().setId(objectFactory.createParty6Choice());
                        acreedorRECURR.getCdtrSchmeId().getId().setPrvtId(objectFactory.createPersonIdentification5());
                        GenericPersonIdentification1 genericperson = objectFactory.createGenericPersonIdentification1();
                        acreedorRECURR.getCdtrSchmeId().getId().getPrvtId().getOthr().add(genericperson);
                        if (dto.isSimulacion()) {
                            genericperson.setId("SIMULAR");
                        } else {
                            genericperson.setId(calcularIdentificador(formapago.getIndFiscal(), formapago.getIndSufijoEnvio()));
                        }
                        genericperson.setSchmeNm(objectFactory.createPersonIdentificationSchemeName1Choice());
                        genericperson.getSchmeNm().setPrtry("SEPA");

                        acreedorRECURR.getPmtTpInf().setSeqTp(SequenceType1Code.RCUR);

                        calcularTotales(acreedorRECURR);
                        sepa.getCstmrDrctDbtInitn().getPmtInf().add(acreedorRECURR);
                    }

                    sepa.getCstmrDrctDbtInitn().getGrpHdr().setNbOfTxs(String.valueOf(numOperacionesTotales));
                    sepa.getCstmrDrctDbtInitn().getGrpHdr().setCtrlSum(sumTotal);

                    volcarAFichero(sepa, path);
                    remesasFiles.add(path);
                }

                if (!StringUtils.isBlank(dto.getCorreoNotificacion())) {
                    new Thread(new Runnable() {

                        @Override
                        public void run() {
                            try {
                                Map<String, String> paramsTemplate = new HashMap<>();

                                StringBuilder sbuild = new StringBuilder(
                                        utilsMessages.getMessage("es.gossan.gosbilling.proceso.impresion.email.resumen.success"));
                                sbuild.append("<br/> Fichero: <br />");
                                for (Path p : resumenFicheros) {
                                    sbuild.append(p.getFileName()).append("<br />");
                                }

                                paramsTemplate.put("resumen", sbuild.toString());
                                paramsTemplate.put("proceso", "GOSBILLING COBROS SEPA XML");

                                MailDTO mailDto = new MailDTO();

                                mailDto.setSubject("Proceso SEPA finalizado");
                                mailDto.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(dto.getCorreoNotificacion())));
                                mailDto.setTemplate(new FileDTO(MailBusiness.TEMPLATE_RESOURCES_NOTIFICACION_CLIENTE));
                                mailDto.setParamsTemplate(paramsTemplate);

                                mailBusiness.config();
                                mailBusiness.sendMail(mailDto);
                            } catch (Exception ex) {
                                logger.error(ex.getMessage(), ex);
                            }
                        }
                    }).start();
                }
            } catch (RuleException rex) {
                logger.info("GENDEBITO-GB Se han producido errores");
                throw rex;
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

                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }

            logger.info("GENDEBITO-GB Finalizado");
            logger.info("GENDEBITO-GB TIEMPO TOTAL (s): {}", (double) (System.currentTimeMillis() - time) / 1000);
        }
    }

    private void addNoUEAccount(ObjectFactory objectFactory, DirectDebitTransactionInformation9 cobro, CarteraCODTO cartera) {
        // añadir direccion de cliente para reino unido
        String country = StringUtils.substring(cartera.getTxtNumformatopago(), 0, 2);
        if (noUEAccounts.contains(country)) {
            cobro.getDbtr().setPstlAdr(objectFactory.createPostalAddress6());
            cobro.getDbtr().getPstlAdr().setCtry(country);
            cobro.getDbtr().getPstlAdr().getAdrLine().add("WILLIAM ST");
        }
    }

    private String calcularIdentificador(String idFiscal, String sufijo) {
        String code = idFiscal.toUpperCase() + "ES00";
        StringBuilder sid = new StringBuilder();
        for (int i = 0, max = code.length(); i < max; i++) {
            sid.append(Character.getNumericValue(code.charAt(i)));
        }
        return "ES" + formatoCodigoVerificacionIDSEPA.format(98 - (Long.parseLong(sid.toString()) % 97)) + sufijo + idFiscal;
    }

    private String obtenerInstrumentoPago(FormaPagoCODTO formapago) {
        if (formapago.getCodN19().getValue() == 4)
            return "CORE";
        if (formapago.getCodN19().getValue() == 5)
            return "B2B";
        return "COR1";
    }

    private void volcarAFichero(Document sepa, Path path) throws BusinessException {
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(Document.class);
            Marshaller jaxbMarshaller = jaxbContext.createMarshaller();

            // output pretty printed
            jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

            jaxbMarshaller.marshal(sepa, path.toFile());
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private void calcularTotales(PaymentInstructionInformation4 acreedor) {
        Double sum = 0d;

        for (DirectDebitTransactionInformation9 cobro : acreedor.getDrctDbtTxInf()) {
            sum += cobro.getInstdAmt().getValue();
        }
        acreedor.setNbOfTxs(String.valueOf(acreedor.getDrctDbtTxInf().size()));
        acreedor.setCtrlSum(sum);
    }

    private boolean mismaEntidad(ReferenciasRemesaCODTO mandato) {
        if (StringUtils.startsWith(mandato.getTxtCtaAct(), "ES") && StringUtils.startsWith(mandato.getTxtCtaAnt(), "ES")) {
            return StringUtils.equalsIgnoreCase(StringUtils.substring(mandato.getTxtCtaAct(), 4, 8),
                    StringUtils.substring(mandato.getTxtCtaAnt(), 4, 8));
        }
        return false;
    }

    private String replaceNotAllowedCharacters(String cadena) {
        return cadena == null ? ""
                : StringUtils.stripAccents(StringUtils.replaceChars(StringUtils.replaceChars(StringUtils.upperCase(cadena), "Ñ", "N"), "Ç", "C"));
    }

    /**
     * <p>
     * Configura el BIC de una cuenta no española. Si no es posible encontrarlo o existe más de uno establece NOTPROVIDED.
     * </p>
     * <p>
     * Los códigos de banco deben estar formados por el código del país y código de la entidad bancaria.
     * </p>
     */
    private void configBIC(DirectDebitTransactionInformation9 cobro, CarteraCODTO cartera) {
        cobro.getDbtrAgt().getFinInstnId().setBIC("NOTPROVIDED");

        Iban iban = Iban.valueOf(cartera.getTxtNumformatopago());

        if (iban.getCountryCode() != CountryCode.ES) {
            String bic = null;

            for (Entry<String, String> entry : bancos.entrySet()) {

                if (iban.getCountryCode() == CountryCode.getByCode(StringUtils.substring(entry.getKey(), 0, 2))
                        && StringUtils.equals(iban.getBankCode(), StringUtils.substring(entry.getKey(), 2))) {

                    if (bic == null) {
                        bic = entry.getValue();
                    } else {
                        bic = null;
                        break;
                    }
                }
            }

            if (!StringUtils.isBlank(bic)) {
                cobro.getDbtrAgt().getFinInstnId().setBIC(bic);
            }
        }
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setBancosGEBusiness(IBancosGEBusiness bancosGEBusiness) {
        this.bancosGEBusiness = bancosGEBusiness;
    }

    public void setRemesaCOBusiness(IRemesaCOBusiness remesaCOBusiness) {
        this.remesaCOBusiness = remesaCOBusiness;
    }

    public void setReferenciasRemesaCOBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

}
