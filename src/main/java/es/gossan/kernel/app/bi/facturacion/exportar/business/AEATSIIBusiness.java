package es.gossan.kernel.app.bi.facturacion.exportar.business;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.EstadoIvaFactura;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.pr.aeat.AEATSIIResponse;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.app.pr.aeat.SIILogStatus;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.it.aeat.sii.AEATService;
import es.gossan.it.aeat.sii.AEATServiceBuilder;
import es.gossan.it.aeat.sii.AEATServiceBuilder.EndPoint;
import es.gossan.it.aeat.sii.DataException;
import es.gossan.it.aeat.sii.NotServiceAvailable;
import es.gossan.it.aeat.sii.model.BodySiiResponse;
import es.gossan.it.aeat.sii.model.EnvelopeSII;
import es.gossan.it.aeat.sii.model.EnvelopeSIIResponse;
import es.gossan.it.aeat.sii.respuestasuministro.EstadoRegistroType;
import es.gossan.it.aeat.sii.respuestasuministro.RespuestaExpedidaType;
import es.gossan.it.aeat.sii.respuestasuministro.RespuestaLRFEmitidasType;
import es.gossan.it.aeat.sii.suministroinformacion.ClaveTipoComunicacionType;
import es.gossan.it.aeat.sii.suministrolr.SuministroLRFacturasEmitidas;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.pr.business.ISIILogManualPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import jakarta.xml.bind.JAXB;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AEATSIIBusiness implements IAEATSIIBusiness {

    private static final int ERROR_FACTURA_DUPLICADA = 3000;
    private static final Logger logger = LoggerFactory.getLogger(AEATSIIBusiness.class);
    private static final int MAX_REGISTROS = 10_000;

    public static final String GEN_DIR = "/generados/";
    public static final String REC_DIR = "/recibidos/";

    private IAEATGenerarSII aeatGenerarSII;
    private IParamGSBusiness paramGSBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private ISIILogManualPRBusiness siiLogManualPRBusiness;
    private IEmpresaBIBusiness empresaBIBusiness;
    private IUtilsMessages utilsMessages;

    private String urlCert = null;
    private String siiPath = null;
    private EndPoint endPoint = null;

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SII_URL_CERT);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlCert = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SII_PATH);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                siiPath = param.getValor();

            endPoint = EndPoint.valueOf(paramGSBusiness.obtenerValor(FinalParamGSEnum.SII_END_POINT, EndPoint.PRODUCT.name()));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    public List<WrapperDTO<String, String>> obtenerPeriodos() {
        List<WrapperDTO<String, String>> listaPeriodos = new ArrayList<>(12);
        listaPeriodos.add(new WrapperDTO<>("01", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "0")));
        listaPeriodos.add(new WrapperDTO<>("02", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "1")));
        listaPeriodos.add(new WrapperDTO<>("03", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "2")));
        listaPeriodos.add(new WrapperDTO<>("04", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "3")));
        listaPeriodos.add(new WrapperDTO<>("05", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "4")));
        listaPeriodos.add(new WrapperDTO<>("06", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "5")));
        listaPeriodos.add(new WrapperDTO<>("07", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "6")));
        listaPeriodos.add(new WrapperDTO<>("08", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "7")));
        listaPeriodos.add(new WrapperDTO<>("09", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "8")));
        listaPeriodos.add(new WrapperDTO<>("10", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "9")));
        listaPeriodos.add(new WrapperDTO<>("11", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "10")));
        listaPeriodos.add(new WrapperDTO<>("12", utilsMessages.getMessage(FinalKeyPropertiesEnum.MONTH_ + "11")));

        return listaPeriodos;
    }

    @Override
    public List<WrapperDTO<String, String>> obtenerTiposComunicacion() {
        ClaveTipoComunicacionType[] listc = ClaveTipoComunicacionType.values();
        List<WrapperDTO<String, String>> list = new ArrayList<>(listc.length);
        list.add(new WrapperDTO<>(ClaveTipoComunicacionType.A_0.value(),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SII_TIPO_COMUNICACION + ClaveTipoComunicacionType.A_0.value())));
        list.add(new WrapperDTO<>(ClaveTipoComunicacionType.A_1.value(),
                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SII_TIPO_COMUNICACION + ClaveTipoComunicacionType.A_1.value())));

        return list;
    }

    @Override
    public AEATSIIResponse send(SIILogManualPRDTO file, String passwdCert) throws BusinessException, RuleException, ApiException {
        try {
            AEATService service = new AEATServiceBuilder(endPoint).certificatePath(urlCert).password(passwdCert).build();
            EnvelopeSII document = loadSupplyFile(file.getId());
            RespuestaLRFEmitidasType respuesta = service.send(document.getBody().getSuministroLRFacturasEmitidas());
            StringWriter xml = serializeResponseEnvelope(respuesta);

            markAsSended(file);

            return new AEATSIIResponse(saveFileLog(file.getId(), null, xml.toString().getBytes()), processInvoicesResponse(respuesta));
        } catch (DataException e) {
            throw new RuleException(e, e.getLocalizedMessage());
        } catch (NotServiceAvailable ns) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.AEAT_SII_CERT_ERR_MESSAGE));
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private StringWriter serializeResponseEnvelope(RespuestaLRFEmitidasType respuesta) {
        EnvelopeSIIResponse envelope = new EnvelopeSIIResponse();
        envelope.setBody(new BodySiiResponse());
        envelope.getBody().setRespuestaLRFEmitidasType(respuesta);

        StringWriter xml = new StringWriter();
        JAXB.marshal(envelope, xml);
        return xml;
    }

    private EnvelopeSII loadSupplyFile(Long id) throws BusinessException, RuleException, ApiException {
        SIILogManualPRDTO genFile = siiLogManualPRBusiness.findById(new SIILogManualPRDTO(id));
        Path path = Paths.get(siiPath + AEATSIIBusiness.GEN_DIR + genFile.getFichero());
        try (InputStream reader = Files.newInputStream(path)) {
            return JAXB.unmarshal(reader, EnvelopeSII.class);
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void markAsSended(SIILogManualPRDTO file) throws BusinessException, RuleException, ApiException {
        SIILogManualPRDTO markDto = new SIILogManualPRDTO(file.getId());
        markDto.setStatus(SIILogStatus.SENDED.getValue());
        siiLogManualPRBusiness.modify(markDto);
    }

    @Override
    public List<SIILogManualPRDTO> generarXMLSii(Integer ejercicio, String periodo, String numFactura, Long numSerie, String fileName)
            throws BusinessException, RuleException, ApiException {

        synchronized (AEATSIIBusiness.class) {

            List<SIILogManualPRDTO> resultados = null;
            FacturaBIDTO filtroFacturasSii = crearFiltroFacturasSii(ejercicio, periodo, numFactura, numSerie);

            long total = facturaBIBusiness.totalFacturasFormatoSII(filtroFacturasSii);

            if (total > 0) {

                EmpresaBIDTO empresa = recuperarEmpresa(numSerie);
                SIILogManualPRDTO registroFicheroSii = setInfoRegistroFicheroSii(ejercicio, periodo, numSerie);

                int numeroFichero = 0;
                while (total > 0) {
                    registroFicheroSii.setFichero(String.format("%s_%d.xml", fileName, ++numeroFichero));
                    siiLogManualPRBusiness.create(registroFicheroSii);

                    List<FacturaBIDTO> facturas = facturaBIBusiness.facturasFormatoSII(filtroFacturasSii);
                    SuministroLRFacturasEmitidas suministro = aeatGenerarSII.generar(ClaveTipoComunicacionType.A_0, empresa,
                            registroFicheroSii.getId().intValue(), facturas);

                    if (suministro != null && !suministro.getRegistroLRFacturasEmitidas().isEmpty()) {
                        saveDiskFile(suministro, registroFicheroSii);

                        total -= MAX_REGISTROS;
                        if (resultados == null)
                            resultados = new ArrayList<>();
                        SIILogManualPRDTO aux = new SIILogManualPRDTO();
                        aux.setId(registroFicheroSii.getId());
                        aux.setFichero(registroFicheroSii.getFichero());
                        aux.setIndEjercicio(registroFicheroSii.getIndEjercicio());
                        aux.setIndPeriodo(registroFicheroSii.getIndPeriodo());
                        aux.setStatus(registroFicheroSii.getStatus());
                        resultados.add(aux);
                    } else {
                        break;
                    }
                }
            }

            return resultados;
        }
    }

    private SIILogManualPRDTO setInfoRegistroFicheroSii(Integer ejercicio, String periodo, Long numSerie) {
        SIILogManualPRDTO registroFicheroSii = new SIILogManualPRDTO();
        if (numSerie != null) {
            registroFicheroSii.setNumSerie(numSerie);
        }
        registroFicheroSii.setIndEjercicio(ejercicio);
        if (!StringUtils.isBlank(periodo)) {
            registroFicheroSii.setIndPeriodo(Integer.parseInt(periodo));
        }
        registroFicheroSii.setIndTipo(0);
        return registroFicheroSii;
    }

    private EmpresaBIDTO recuperarEmpresa(Long numSerie) throws BusinessException, RuleException, ApiException {
        if (numSerie != null) {
            EmpresaBIDTO filtroEmpresa = new EmpresaBIDTO();
            filtroEmpresa.setNumSerie(numSerie);
            List<EmpresaBIDTO> listadoEmpresa = empresaBIBusiness.find(filtroEmpresa);
            if (listadoEmpresa != null && !listadoEmpresa.isEmpty()) {
                return listadoEmpresa.get(0);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            }
        } else {

            EmpresaBIDTO empresa = new EmpresaBIDTO();

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_NOMBRE_DECLARANTE);
            empresa.setName(StringUtils.trim(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.M340_NIF_DECLARANTE);
            empresa.setCif(StringUtils.trim(param.getValor()));
            return empresa;
        }
    }

    private FacturaBIDTO crearFiltroFacturasSii(Integer ejercicio, String periodo, String numFactura, Long numSerie) {
        FacturaBIDTO filtro = new FacturaBIDTO();

        if (!StringUtils.isBlank(numFactura)) {
            filtro.setNumFactura(numFactura);
        } else {
            GregorianCalendar gc = new GregorianCalendar();
            gc.set(Calendar.YEAR, ejercicio);
            if (!StringUtils.isBlank(periodo)) {
                gc.set(Calendar.MONTH, Integer.parseInt(periodo) - 1);
            } else {
                gc.set(Calendar.MONTH, Calendar.JANUARY);
            }
            gc.set(Calendar.DAY_OF_MONTH, 1);
            gc.set(Calendar.MILLISECOND, 0);
            gc.set(Calendar.SECOND, 0);
            gc.set(Calendar.MINUTE, 0);
            gc.set(Calendar.HOUR_OF_DAY, 0);

            filtro.setFecEmisionDesde(gc.getTime());

            if (!StringUtils.isBlank(periodo)) {
                gc.add(Calendar.MONTH, 1);
                gc.add(Calendar.MILLISECOND, -1);
                filtro.setFecEmisionHasta(gc.getTime());
            } else {
                gc.add(Calendar.YEAR, 1);
                gc.add(Calendar.MILLISECOND, -1);
                filtro.setFecEmisionHasta(gc.getTime());
            }
        }

        if (numSerie != null) {
            filtro.setNumSerieBIDTO(new NumSerieBIDTO());
            filtro.getNumSerieBIDTO().setId(numSerie);
        }
        return filtro;
    }

    private void saveDiskFile(SuministroLRFacturasEmitidas suministro, SIILogManualPRDTO registroFicheroSii) throws BusinessException {
        Path path = Paths.get(siiPath + AEATSIIBusiness.GEN_DIR + registroFicheroSii.getFichero());
        try (OutputStream writer = Files.newOutputStream(path)) {
            StringWriter xml = new StringWriter();

            JAXB.marshal(new EnvelopeSII(suministro), xml);
            writer.write(xml.toString().getBytes());
        } catch (IOException e) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException e1) {
                logger.error(e1.getMessage());
            }
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<String> procesarRespuestaXMLSii(String nombreFichero, byte[] responseByte) throws BusinessException, ApiException {

        saveFileLog(null, nombreFichero, responseByte);

        EnvelopeSIIResponse respuesta = JAXB.unmarshal(new ByteArrayInputStream(responseByte), EnvelopeSIIResponse.class);

        List<String> facturasEstados = Collections.emptyList();

        if (respuesta != null && respuesta.getBody() != null) {
            facturasEstados = processInvoicesResponse(respuesta.getBody().getRespuestaLRFEmitidasType());
        }

        return facturasEstados;
    }

    private SIILogManualPRDTO saveFileLog(Long codFileRequest, String nombreFichero, byte[] responseByte) throws BusinessException, ApiException {

        SIILogManualPRDTO dto = new SIILogManualPRDTO();
        dto.setFecIntro(new Date());
        dto.setFichero("rec_" + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date()) + ".xml");
        dto.setNombreFichero(nombreFichero);
        dto.setIndTipo(1);

        Path path = Paths.get(siiPath + AEATSIIBusiness.REC_DIR + dto.getFichero());
        try (OutputStream writer = Files.newOutputStream(path)) {
            writer.write(responseByte);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException e1) {
                logger.error(e.getMessage());
            }
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        try {
            dto.setCodOrigen(codFileRequest);
            siiLogManualPRBusiness.create(dto);
        } catch (RuleException re) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, re);
        }
        return dto;
    }

    private List<String> processInvoicesResponse(RespuestaLRFEmitidasType invoicesResponse) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        List<String> facturasEstados = new ArrayList<>();
        if (invoicesResponse != null && invoicesResponse.getRespuestaLinea() != null) {
            for (RespuestaExpedidaType f : invoicesResponse.getRespuestaLinea()) {
                if (f.getEstadoRegistro().equals(EstadoRegistroType.INCORRECTO)) {
                    if (f.getCodigoErrorRegistro() == null || f.getCodigoErrorRegistro().longValue() != ERROR_FACTURA_DUPLICADA) {
                        try {
                            FacturaBIDTO fgos = new FacturaBIDTO();
                            fgos.setIndLibroIva(EstadoIvaFactura.NO_ENVIADO.getValue());

                            // lo intentamos por id
                            try {
                                fgos.setId(Long.parseLong(f.getRefExterna()));
                            } catch (Exception ex) {
                                fgos.setId(null);
                            }
                            if (fgos.getId() != null) {
                                int result = facturaBIBusiness.actualizarFacturasLibroIva(fgos);
                                if (result <= 0)
                                    fgos.setId(null);
                            }

                            if (fgos.getId() == null) {
                                // lo intentamos por numfact
                                fgos.setNumFactura(f.getIDFactura().getNumSerieFacturaEmisor());
                                fgos.setFecEmision(sdf.parse(f.getIDFactura().getFechaExpedicionFacturaEmisor()));
                                facturaBIBusiness.actualizarFacturasLibroIva(fgos);
                            }
                        } catch (BusinessException | ParseException e) {
                            logger.error(e.getMessage(), e);
                            facturasEstados.add(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_SII_TIPO_COMUNICACION_MANUAL_ERROR,
                                    f.getIDFactura().getNumSerieFacturaEmisor()));
                        }
                    }
                }
            }
        }
        return facturasEstados;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setSiiLogManualPRBusiness(ISIILogManualPRBusiness siiLogManualPRBusiness) {
        this.siiLogManualPRBusiness = siiLogManualPRBusiness;
    }

    public void setEmpresaBIBusiness(IEmpresaBIBusiness empresaBIBusiness) {
        this.empresaBIBusiness = empresaBIBusiness;
    }

    public void setAeatGenerarSII(IAEATGenerarSII aeatGenerarSII) {
        this.aeatGenerarSII = aeatGenerarSII;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
