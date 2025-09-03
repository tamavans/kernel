package es.gossan.kernel.app.it.verifactu.business;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Calendar;
import java.util.Date;

import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFTipoEnum;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class DetectarAnomaliasRegistroFacturacionBusinessTest {

    private static final String ID = "id";
    private static final String TIPO = "tipo";
    private static final String PROCESO = "proceso";
    private static final String XML = "xml";
    private static final String FECHA = "fecha";

    @InjectMocks
    private DetectarAnomaliasRegistroFacturacionBusiness detectarAnomaliasRegistroFacturacionBusiness;

    @Mock
    private IRegistrosVFBusiness registrosVFBusiness;

    @Before
    public void setUp() {
        detectarAnomaliasRegistroFacturacionBusiness = new DetectarAnomaliasRegistroFacturacionBusiness();
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TEST 'integridadHuella'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'xml' del DTO no es nulo.
     * 
     * 3: Verificar que la huella calculada coincide con la almacenada.
     * 
     * 4: Verificar que la huella calculada NO coincide con la Valmacenada.
     */

    @Test
    public void integridadHuella_RegistroDtoObligatorio() {
        final RegistroVFDTO registro = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.integridadHuella(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void integridadHuella_RegistroTipoObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setTipo(null);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.integridadHuella(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(TIPO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void integridadHuella_RegistroXmlObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setTipo(RegistroVFTipoEnum.ALTA);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.integridadHuella(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(XML);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void integridadHuella_HuellaCoincide_Alta() throws Exception {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setTipo(RegistroVFTipoEnum.ALTA);
        registro.setXml(XmlTestConstants.REGISTRO_XML_VALIDO);

        boolean resultado = detectarAnomaliasRegistroFacturacionBusiness.integridadHuella(registro);

        assertTrue(resultado);
    }

    @Test
    public void integridadHuella_HuellaNoCoincide_Alta() throws Exception {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setTipo(RegistroVFTipoEnum.ALTA);
        registro.setXml(XmlTestConstants.REGISTRO_XML_NO_VALIDO);

        boolean resultado = detectarAnomaliasRegistroFacturacionBusiness.integridadHuella(registro);

        assertFalse(resultado);
    }

    /**
     * TEST 'integridadFirma'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'xml' del DTO no es nulo.
     * 
     * 3: Verificar que si es un proceso de REMISIÓN devuelve 'true'
     * 
     * 3: Verificar que si es un proceso de otro tipo la firma calculada coincide con la almacenada.
     * 
     * 4: Verificar que si es un proceso de otro tipo la firma calculada NO coincide con la Valmacenada.
     */

    @Test
    public void integridadFirma_RegistroDtoObligatorio() {
        final RegistroVFDTO registro = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.integridadFirma(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void integridadFirma_RegistroXmlObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.integridadFirma(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(XML);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void integridadFirma_RegistroProcesoObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setXml(XmlTestConstants.REGISTRO_XML_VALIDO);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.integridadFirma(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(PROCESO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void integridadFirma_ShouldReturnTrueIfProcesoRemision() throws Exception {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setXml(XmlTestConstants.REGISTRO_XML_VALIDO);
        registro.setTipo(RegistroVFTipoEnum.ALTA);
        registro.setProceso(VerifactuProcesoEnum.REMISION);

        boolean resultado = detectarAnomaliasRegistroFacturacionBusiness.integridadFirma(registro);

        assertTrue(resultado);
    }

    @Test
    public void integridadFirma_XmlValido_FirmaCorrecta() throws Exception {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setTipo(RegistroVFTipoEnum.ALTA);
        registro.setXml(XmlTestConstants.REGISTRO_XML_VALIDO);
        registro.setProceso(VerifactuProcesoEnum.REGISTRO);

        boolean resultado = detectarAnomaliasRegistroFacturacionBusiness.integridadFirma(registro);

        assertTrue(resultado);
    }

    @Test
    public void integridadFirma_XmlValido_FirmaIncorrecta() throws Exception {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setTipo(RegistroVFTipoEnum.ALTA);
        registro.setXml(XmlTestConstants.REGISTRO_XML_NO_VALIDO);
        registro.setProceso(VerifactuProcesoEnum.REGISTRO);

        boolean resultado = detectarAnomaliasRegistroFacturacionBusiness.integridadFirma(registro);

        assertFalse(resultado);
    }

    /**
     * TEST 'trazabilidadCadenaRegistroFaltanteRegistroAnterior'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es PRIMER registro devuelve 'true'
     * 
     * 3: Verificar que si NO es PRIMER registro y hay registro anterior devuelve 'true'.
     * 
     * 4: Verificar que si NO es PRIMER registro y NO hay registro anterior devuelve 'false'.
     */

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_RegistroDtoObligatorio() {
        final RegistroVFDTO registro = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_RegistroIdObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_shouldReturnTrueWhenRegistroIsFirst()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);

        when(registrosVFBusiness.getFirst(registro)).thenReturn(registro);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(registro);

        assertTrue(result);
        verify(registrosVFBusiness).getFirst(registro);
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_shouldReturnTrueWhenRegistroHasPrevious()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registroAnterior = new RegistroVFDTO();
        registroAnterior.setId(1L);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setRegistroAnterior(registroAnterior);

        when(registrosVFBusiness.findById(registro.getRegistroAnterior())).thenReturn(registroAnterior);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(registro);

        assertTrue(result);
        verify(registrosVFBusiness).findById(registro.getRegistroAnterior());
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_shouldReturnFalseWhenRegistroHasNoPrevious()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);

        when(registrosVFBusiness.getFirst(registro)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(registro);

        assertFalse(result);
        verify(registrosVFBusiness).getFirst(registro);
    }

    /**
     * TEST 'trazabilidadCadenaRegistroFaltanteRegistroSiguiente'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es ÚLTIMO registro devuelve 'true'
     * 
     * 3: Verificar que si NO es ÚLTIMO registro y hay registro anterior devuelve 'true'.
     * 
     * 4: Verificar que si NO es ÚLTIMO registro y NO hay registro anterior devuelve 'false'.
     */

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_RegistroDtoObligatorio() {
        final RegistroVFDTO registro = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_RegistroIdObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_shouldReturnTrueWhenRegistroIsLast()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);

        when(registrosVFBusiness.getLast(registro)).thenReturn(registro);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(registro);

        assertTrue(result);
        verify(registrosVFBusiness).getLast(registro);
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_shouldReturnTrueWhenRegistroHasNext()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registroSiguiente = new RegistroVFDTO();
        registroSiguiente.setId(1L);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setRegistroSiguiente(registroSiguiente);

        when(registrosVFBusiness.findById(registro.getRegistroSiguiente())).thenReturn(registroSiguiente);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(registro);

        assertTrue(result);
        verify(registrosVFBusiness).findById(registro.getRegistroSiguiente());
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_shouldReturnFalseWhenRegistroHasNoNext()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);

        when(registrosVFBusiness.getLast(registro)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(registro);

        assertFalse(result);
        verify(registrosVFBusiness).getLast(registro);
    }

    /**
     * TEST 'trazabilidadCadenaHuellaNoCoincideRegistroAnterior'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es PRIMER registro devuelve 'true'
     * 
     * 4: Verificar que si NO es PRIMER registro y NO hay registro anterior devuelve 'false'.
     * 
     * 5: Verificar que si NO es PRIMER registro y hay registro anterior y la huella almacenada coincide con la generada devuelve 'true'.
     * 
     * 6: Verificar que si NO es PRIMER registro y NO hay registro anterior y la huella almacenada NO coincide con la generada devuelve 'false'.
     */

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_RegistroDtoObligatorio() {

        final RegistroVFDTO registro = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_RegistroIdObligatorio() {

        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnTrueWhenRegistroIsFirst()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getFirst(registro)).thenReturn(registro);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(registro);

        assertTrue(result);
        verify(registrosVFBusiness).getFirst(registro);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnFalseWhenRegistroIsNotFirstAndHasNoPrevious()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getFirst(registro)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(registro);

        assertFalse(result);
        verify(registrosVFBusiness).getFirst(registro);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnTrueWhenRegistroIsNotFirstAndHasPreviousAndHuellaCoincide()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registroAnterior = new RegistroVFDTO();
        registroAnterior.setId(1L);
        registroAnterior.setTipo(RegistroVFTipoEnum.ALTA);
        registroAnterior.setXml(XmlTestConstants.REGISTRO_XML_VALIDO);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());
        registro.setRegistroAnterior(registroAnterior);

        when(registrosVFBusiness.findById(registro.getRegistroAnterior())).thenReturn(registroAnterior);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(registro);

        assertTrue(result);
        verify(registrosVFBusiness).findById(registro.getRegistroAnterior());
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnFalseWhenRegistroIsNotFirstHasPreviousAndHuellaNoCoincide()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registroAnterior = new RegistroVFDTO();
        registroAnterior.setId(1L);
        registroAnterior.setTipo(RegistroVFTipoEnum.ALTA);
        registroAnterior.setXml(XmlTestConstants.REGISTRO_XML_NO_VALIDO);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());
        registro.setRegistroAnterior(registroAnterior);

        when(registrosVFBusiness.findById(registro.getRegistroAnterior())).thenReturn(registroAnterior);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(registro);

        assertFalse(result);
        verify(registrosVFBusiness).findById(registro.getRegistroAnterior());
    }

    /**
     * TEST 'trazabilidadCadenaHuellaNoCoincideRegistroSiguiente'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es ÚLTIMO registro devuelve 'true'
     * 
     * 4: Verificar que si NO es ÚLTIMO registro y NO hay registro anterior devuelve 'false'.
     * 
     * 5: Verificar que si NO es ÚLTIMO registro y hay registro anterior y la huella almacenada coincide con la generada devuelve 'true'.
     * 
     * 6: Verificar que si NO es ÚLTIMO registro y NO hay registro anterior y la huella almacenada NO coincide con la generada devuelve 'false'.
     */

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_RegistroDtoObligatorio() {
        final RegistroVFDTO registro = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_RegistroIdObligatorio() {

        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnTrueWhenRegistroIsLast()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getLast(registro)).thenReturn(registro);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(registro);

        assertTrue(result);
        verify(registrosVFBusiness).getLast(registro);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnFalseWhenRegistroIsNotLastAndHasNoNext()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getLast(registro)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(registro);

        assertFalse(result);
        verify(registrosVFBusiness).getLast(registro);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnTrueWhenRegistroIsNotFirstAndHasPreviousAndHuellaCoincide()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registroSiguiente = new RegistroVFDTO();
        registroSiguiente.setId(1L);
        registroSiguiente.setTipo(RegistroVFTipoEnum.ALTA);
        registroSiguiente.setXml(XmlTestConstants.REGISTRO_XML_VALIDO);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());
        registro.setRegistroSiguiente(registroSiguiente);

        when(registrosVFBusiness.findById(registro.getRegistroSiguiente())).thenReturn(registroSiguiente);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(registro);

        assertTrue(result);
        verify(registrosVFBusiness).findById(registro.getRegistroSiguiente());
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnFalseWhenRegistroIsNotFirstHasPreviousAndHuellaNoCoincide()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registroSiguiente = new RegistroVFDTO();
        registroSiguiente.setId(1L);
        registroSiguiente.setTipo(RegistroVFTipoEnum.ALTA);
        registroSiguiente.setXml(XmlTestConstants.REGISTRO_XML_NO_VALIDO);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());
        registro.setRegistroSiguiente(registroSiguiente);

        when(registrosVFBusiness.findById(registro.getRegistroSiguiente())).thenReturn(registroSiguiente);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(registro);

        assertFalse(result);
        verify(registrosVFBusiness).findById(registro.getRegistroSiguiente());
    }

    /**
     * TEST 'trazabilidadFechasRegistroAnterior'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que campo 'fecha' del DTO no es nulo.
     * 
     * 4: Verificar que si es PRIMER registro devuelve 'true'.
     * 
     * 5: Verificar que si NO es PRIMER registro y NO hay registro anterior devuelve 'false'.
     * 
     * 6: Verificar que si NO es PRIMER registro y SI hay registro anterior, y la fecha del registro es POSTERIOR a la del registro anterior devuelve
     * 'true'.
     * 
     * 7: Verificar que si NO es PRIMER registro y SI hay registro anterior, y la fecha del registro es ANTERIOR a la del registro anterior devuelve
     * 'false'.
     */

    @Test
    public void trazabilidadFechaRegistroAnterior_RegistroDtoObligatorio() {

        final RegistroVFDTO registro = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroAnterior(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_RegistroIdObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroAnterior(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_RegistroFechaObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroAnterior(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FECHA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnTrueWhenRegistroIsFirst() throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getFirst(registro)).thenReturn(registro);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroAnterior(registro);

        assertTrue(result);
        verify(registrosVFBusiness).getFirst(registro);
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnFalseWhenRegistroIsNotFirstAndHasNoPrevious()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getFirst(registro)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroAnterior(registro);

        assertFalse(result);
        verify(registrosVFBusiness).getFirst(registro);
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnTrueWhenRegistroIsNotFirstAndHasPreviousAndFechaRegistroIsAfter()
            throws BusinessException, RuleException, ApiException {

        Date fechaAnterior = calcularFechaAnterior();

        final RegistroVFDTO registroAnterior = new RegistroVFDTO();
        registroAnterior.setId(1L);
        registroAnterior.setFecha(fechaAnterior);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());
        registro.setRegistroAnterior(registroAnterior);

        when(registrosVFBusiness.findById(registro.getRegistroAnterior())).thenReturn(registroAnterior);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroAnterior(registro);

        assertTrue(result);
        verify(registrosVFBusiness).findById(registro.getRegistroAnterior());
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnFalseWhenRegistroHasPreviousAndFechaRegistroIsBefore()
            throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final RegistroVFDTO registroAnterior = new RegistroVFDTO();
        registroAnterior.setId(1L);
        registroAnterior.setFecha(fechaPosterior);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());
        registro.setRegistroAnterior(registroAnterior);

        when(registrosVFBusiness.findById(registro.getRegistroAnterior())).thenReturn(registroAnterior);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroAnterior(registro);

        assertFalse(result);
        verify(registrosVFBusiness).findById(registro.getRegistroAnterior());
    }

    /**
     * TEST 'trazabilidadFechasRegistroSiguiente'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que campo 'fecha' del DTO no es nulo.
     * 
     * 4: Verificar que si es PRIMER registro devuelve 'true'.
     * 
     * 5: Verificar que si NO es PRIMER registro y NO hay registro anterior devuelve 'false'.
     * 
     * 6: Verificar que si NO es PRIMER registro y SI hay registro anterior, y la fecha del registro es POSTERIOR a la del registro anterior devuelve
     * 'true'.
     * 
     * 7: Verificar que si NO es PRIMER registro y SI hay registro anterior, y la fecha del registro es ANTERIOR a la del registro anterior devuelve
     * 'false'.
     */

    @Test
    public void trazabilidadFechaRegistroSiguiente_RegistroDtoObligatorio() {
        final RegistroVFDTO registro = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroSiguiente(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_RegistroIdObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroSiguiente(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_RegistroFechaObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroSiguiente(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FECHA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnTrueWhenRegistroIsLast() throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getLast(registro)).thenReturn(registro);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroSiguiente(registro);

        assertTrue(result);
        verify(registrosVFBusiness).getLast(registro);
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnFalseWhenRegistroIsNotLastAndHasNoNext()
            throws BusinessException, RuleException, ApiException {

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());

        when(registrosVFBusiness.getLast(registro)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroSiguiente(registro);

        assertFalse(result);
        verify(registrosVFBusiness).getLast(registro);
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnTrueWhenRegistroIsNotLastAndHasNextAndFechaRegistroIsBefore()
            throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final RegistroVFDTO registroSiguiente = new RegistroVFDTO();
        registroSiguiente.setId(1L);
        registroSiguiente.setFecha(fechaPosterior);

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(new Date());
        registro.setRegistroSiguiente(registroSiguiente);

        when(registrosVFBusiness.findById(registro.getRegistroSiguiente())).thenReturn(registroSiguiente);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroSiguiente(registro);

        assertTrue(result);
        verify(registrosVFBusiness).findById(registro.getRegistroSiguiente());
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnFalseWhenRegistroHasNextAndFechaRegistroIsAfter()
            throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final RegistroVFDTO registroSiguiente = new RegistroVFDTO();
        registroSiguiente.setId(1L);
        registroSiguiente.setFecha(new Date());

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(fechaPosterior);
        registro.setRegistroSiguiente(registroSiguiente);

        when(registrosVFBusiness.findById(registro.getRegistroSiguiente())).thenReturn(registroSiguiente);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasRegistroSiguiente(registro);

        assertFalse(result);
        verify(registrosVFBusiness).findById(registro.getRegistroSiguiente());
    }

    /**
     * TEST 'trazabilidadFechasFutura'.
     * 
     * 1: Verificar que DTO del registro no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que campo 'fecha' del DTO no es nulo.
     * 
     * 4: Verifica que si la propiedad 'fecha' NO es posterior a la hora actual del sistema devuelve 'true'.
     * 
     * 5: Verifica que si la propiedad 'fecha' SI es posterior a la hora actual del sistema devuelve 'false'.
     */

    @Test
    public void trazabilidadFechaFutura_RegistroDtoObligatorio() {
        final RegistroVFDTO registro = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadFechaFutura_RegistroIdObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaFutura_RegistroFechaObligatorio() {
        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FECHA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaFutura_ShouldReturnTrueIfRegistroFechaBeforeSysDate() throws BusinessException, RuleException, ApiException {

        Date fechaAnterior = calcularFechaAnterior();

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(fechaAnterior);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro);

        assertTrue(result);
    }

    @Test
    public void trazabilidadFechaFutura_ShouldReturnTrueIfRegistroFechaAfterSysDate() throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final RegistroVFDTO registro = new RegistroVFDTO();
        registro.setId(1L);
        registro.setFecha(fechaPosterior);

        boolean result = detectarAnomaliasRegistroFacturacionBusiness.trazabilidadFechasFutura(registro);

        assertFalse(result);
    }

    private Date calcularFechaPosterior() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, +1);
        Date fechaPosterior = calendar.getTime();
        return fechaPosterior;
    }

    private Date calcularFechaAnterior() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MONTH, -1);
        Date fechaAnterior = calendar.getTime();
        return fechaAnterior;
    }
}
