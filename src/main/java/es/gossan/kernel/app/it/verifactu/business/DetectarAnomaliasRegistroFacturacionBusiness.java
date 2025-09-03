package es.gossan.kernel.app.it.verifactu.business;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.w3c.dom.Document;

import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.helpers.xml.XMLUtils;
import es.gossan.helpers.xml.signature.XmlSignature;
import es.gossan.it.aeat.verifactu.GeneradorHuella;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAltaTypeWrapper;
import es.gossan.it.aeat.verifactu.wrapper.RegistroFacturacionAnulacionTypeWrapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import jakarta.xml.bind.JAXBException;

public class DetectarAnomaliasRegistroFacturacionBusiness implements IDetectarAnomaliasRegistroBusiness<RegistroVFDTO> {

    @Autowired
    IRegistrosVFBusiness registrosVFBusiness;

    private static final String ID = "id";
    private static final String XML = "xml";
    private static final String PROCESO = "proceso";
    private static final String TIPO = "tipo";
    private static final String FECHA = "fecha";

    @Override
    public boolean integridadHuella(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getTipo() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, TIPO);

        if (registro.getXml() == null || registro.getXml().trim().isEmpty())
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, XML);

        return huellaCalculadaCoincideConHuellaRegistro(registro);
    }

    private boolean huellaCalculadaCoincideConHuellaRegistro(RegistroVFDTO registro) throws BusinessException {
        String huellaCalculada = null;
        String huellaregistro = null;

        try {
            switch (RegistroVFTipoEnum.fromValue(registro.getTipo().getValue())) {
                case ALTA:
                    RegistroFacturacionAltaTypeWrapper registroAlta = XMLUtils.convertStringToObject(registro.getXml(),
                            RegistroFacturacionAltaTypeWrapper.class);
                    huellaCalculada = GeneradorHuella.calcularHuellaAlta(registroAlta);
                    huellaregistro = registroAlta.getHuella();
                    break;

                case ANULACION:
                    RegistroFacturacionAnulacionTypeWrapper registroAnulacion = XMLUtils.convertStringToObject(registro.getXml(),
                            RegistroFacturacionAnulacionTypeWrapper.class);
                    huellaCalculada = GeneradorHuella.calcularHuellaAnulacion(registroAnulacion);
                    huellaregistro = registroAnulacion.getHuella();
                    break;

                default:
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Tipo de registro no soportado.");
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }

        if (huellaCalculada == null || huellaregistro == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "La huella calculada o la del registro es nula.");
        }

        return huellaCalculada.equals(huellaregistro);
    }

    @Override
    public boolean integridadFirma(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getXml() == null || registro.getXml().trim().isEmpty())
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, XML);

        if (registro.getProceso() == null || registro.getProceso().getValue() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, PROCESO);

        if (VerifactuProcesoEnum.fromValue(registro.getProceso().getValue()) == VerifactuProcesoEnum.REMISION) {
            return true;
        }

        try {
            Document registroDocument = XMLUtils.convertStringToDocument(registro.getXml());
            return XmlSignature.validate(registroDocument);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroAnterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esPrimerRegistro(registro)) {
            return true;
        } else {
            return hayRegistroAnterior(registro);
        }
    }

    private boolean esPrimerRegistro(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        RegistroVFDTO primerregistro = registrosVFBusiness.getFirst(registro);
        return primerregistro != null && primerregistro.getId().equals(registro.getId());
    }

    private boolean hayRegistroAnterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return registro.getRegistroAnterior() != null && registrosVFBusiness.findById(registro.getRegistroAnterior()) != null;
    }

    @Override
    public boolean trazabilidadCadenaRegistroFaltanteRegistroSiguiente(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esUltimoRegistro(registro)) {
            return true;
        } else {
            return hayRegistroSiguiente(registro);
        }
    }

    private boolean esUltimoRegistro(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        RegistroVFDTO ultimoregistro = registrosVFBusiness.getLast(registro);
        return ultimoregistro != null && ultimoregistro.getId().equals(registro.getId());
    }

    private boolean hayRegistroSiguiente(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        return registro.getRegistroSiguiente() != null && registrosVFBusiness.findById(registro.getRegistroSiguiente()) != null;
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroAnterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esPrimerRegistro(registro)) {
            return true;
        }

        if (registro.getRegistroAnterior() == null) {
            return false;
        }

        RegistroVFDTO registroAnterior = registrosVFBusiness.findById(registro.getRegistroAnterior());

        if (registroAnterior == null) {
            return false;
        }

        try {
            return huellaCalculadaCoincideConHuellaRegistro(registroAnterior);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }
    }

    @Override
    public boolean trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (esUltimoRegistro(registro)) {
            return true;
        }

        if (registro.getRegistroSiguiente() == null) {
            return false;
        }

        RegistroVFDTO registroSiguiente = registrosVFBusiness.findById(registro.getRegistroSiguiente());

        if (registroSiguiente == null) {
            return false;
        }

        try {
            return huellaCalculadaCoincideConHuellaRegistro(registroSiguiente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e.getMessage());
        }
    }

    @Override
    public boolean trazabilidadFechasRegistroAnterior(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (registro.getFecha() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, FECHA);

        if (esPrimerRegistro(registro)) {
            return true;
        }

        if (registro.getRegistroAnterior() == null) {
            return false;
        }

        RegistroVFDTO registroAnterior = registrosVFBusiness.findById(registro.getRegistroAnterior());

        if (registroAnterior == null) {
            return false;
        }

        return registro.getFecha().after(registroAnterior.getFecha());
    }

    @Override
    public boolean trazabilidadFechasRegistroSiguiente(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (registro.getFecha() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, FECHA);

        if (esUltimoRegistro(registro)) {
            return true;
        }

        if (registro.getRegistroSiguiente() == null) {
            return false;
        }

        RegistroVFDTO registroSiguiente = registrosVFBusiness.findById(registro.getRegistroSiguiente());

        if (registroSiguiente == null) {
            return false;
        }

        return registro.getFecha().before(registroSiguiente.getFecha());
    }

    @Override
    public boolean trazabilidadFechasFutura(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {

        if (registro == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (registro.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        if (registro.getFecha() == null)
            throw new ApiException(ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS, GenericErrorEnum.ERROR_0002, FECHA);

        return esFechaHusoGenRegistroValida(registro);
    }

    private String getFechaHusoGenRegistro(RegistroVFDTO registroVF) throws JAXBException, BusinessException {
        switch (registroVF.getTipo()) {
            case ALTA:
                RegistroFacturacionAltaTypeWrapper registroFacturacionAltaType = XMLUtils.convertStringToObject(registroVF.getXml(),
                        RegistroFacturacionAltaTypeWrapper.class);
                return registroFacturacionAltaType.getFechaHoraHusoGenRegistro();

            case ANULACION:
                RegistroFacturacionAnulacionTypeWrapper registroFacturacionAnulacionType = XMLUtils.convertStringToObject(registroVF.getXml(),
                        RegistroFacturacionAnulacionTypeWrapper.class);
                return registroFacturacionAnulacionType.getFechaHoraHusoGenRegistro();

            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "RegistroVFTipoEnum no válido: " + registroVF.getTipo());
        }
    }

    private boolean esFechaHusoGenRegistroValida(RegistroVFDTO registroVF) throws BusinessException {
        try {
            String fechaHusoGenRegistro = getFechaHusoGenRegistro(registroVF);
            Date fechaRegistro = parseISO8601ToDate(fechaHusoGenRegistro);
            return !fechaRegistro.after(new Date()); // Devuelve true si fechaHusoGenRegistro NO es posterior a la fecha actual
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public static Date parseISO8601ToDate(String isoDateString) {
        OffsetDateTime odt = OffsetDateTime.parse(isoDateString);
        return Date.from(odt.toInstant());
    }

    @Override
    public List<TipoAnomaliaEnum> verificar(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException {
        List<TipoAnomaliaEnum> anomalias = new ArrayList<>();

        if (!integridadHuella(registro)) {
            anomalias.add(TipoAnomaliaEnum.INTEGRIDAD_HUELLA);
        }
        if (!integridadFirma(registro)) {
            anomalias.add(TipoAnomaliaEnum.INTEGRIDAD_FIRMA);
        }
        if (!trazabilidadCadenaRegistroFaltanteRegistroAnterior(registro)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_REGISTRO_FALTANTE_REGISTRO_ANTERIOR);
        }
        if (!trazabilidadCadenaRegistroFaltanteRegistroSiguiente(registro)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_REGISTRO_FALTANTE_REGISTRO_POSTERIOR);
        }
        if (!trazabilidadCadenaHuellaNoCoincideRegistroAnterior(registro)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_HUELLA_NO_COINCIDE_REGISTRO_ANTERIOR);
        }
        if (!trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(registro)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_CADENA_HUELLA_NO_COINCIDE_REGISTRO_POSTERIOR);
        }
        if (!trazabilidadFechasRegistroAnterior(registro)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_REGISTRO_ANTERIOR);
        }
        if (!trazabilidadFechasRegistroSiguiente(registro)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_REGISTRO_POSTERIOR);
        }
        if (!trazabilidadFechasFutura(registro)) {
            anomalias.add(TipoAnomaliaEnum.TRAZABILIDAD_FECHAS_FUTURA);
        }
        return anomalias;
    }

    public void setRegistrosBiBusiness(IRegistrosVFBusiness registrosBiBusiness) {
        this.registrosVFBusiness = registrosBiBusiness;
    }
}
