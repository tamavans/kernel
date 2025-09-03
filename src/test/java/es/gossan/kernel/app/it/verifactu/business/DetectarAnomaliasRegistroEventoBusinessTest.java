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

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.it.aeat.verifactu.eventossif.RegistroEvento;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class DetectarAnomaliasRegistroEventoBusinessTest {

    private static final String ID = "id";
    private static final String XML = "xml";
    private static final String PROCESO = "proceso";
    private static final String FECHA = "fecha";

    @InjectMocks
    private DetectarAnomaliasRegistroEventoBusiness detectarAnomaliasRegistroEventoBusiness;

    @Mock
    private IEventosVFBusiness eventosVFBusiness;

    @Mock
    private RegistroEvento registroEventoMock;

    @Before
    public void setUp() {
        detectarAnomaliasRegistroEventoBusiness = new DetectarAnomaliasRegistroEventoBusiness();
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TEST 'integridadHuella'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
     * 
     * 2: Verificar que campo 'xml' del DTO no es nulo.
     * 
     * 3: Verificar que la huella calculada coincide con la almacenada.
     * 
     * 4: Verificar que la huella calculada NO coincide con la Valmacenada.
     */

    @Test
    public void integridadHuella_EventoDtoObligatorio() {
        final EventoVFDTO evento = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.integridadHuella(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void integridadHuella_EventoXmlObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.integridadHuella(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(XML);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void integridadHuella_HuellaCoincide() throws Exception {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setXml(XmlTestConstants.EVENTO_XML_VALIDO);

        boolean resultado = detectarAnomaliasRegistroEventoBusiness.integridadHuella(evento);

        assertTrue(resultado);
    }

    @Test
    public void integridadHuella_HuellaNoCoincide() throws Exception {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setXml(XmlTestConstants.EVENTO_XML_NO_VALIDO);

        boolean resultado = detectarAnomaliasRegistroEventoBusiness.integridadHuella(evento);

        assertFalse(resultado);
    }

    /**
     * TEST 'integridadFirma'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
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
    public void integridadFirma_EventoDtoObligatorio() {
        final EventoVFDTO evento = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.integridadFirma(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void integridadFirma_EventoXmlObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.integridadFirma(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(XML);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void integridadFirma_ShouldReturnTrueIfProcesoRemision() throws Exception {
        final EventoVFDTO evento = new EventoVFDTO();
        evento.setXml(XmlTestConstants.EVENTO_XML_VALIDO);
        evento.setProceso(VerifactuProcesoEnum.REMISION);

        boolean resultado = detectarAnomaliasRegistroEventoBusiness.integridadFirma(evento);

        assertTrue(resultado);
    }

    @Test
    public void integridadFirma_XmlValido_FirmaCorrecta() throws Exception {
        final EventoVFDTO evento = new EventoVFDTO();
        evento.setXml(XmlTestConstants.EVENTO_XML_VALIDO);
        evento.setProceso(VerifactuProcesoEnum.REGISTRO);

        boolean resultado = detectarAnomaliasRegistroEventoBusiness.integridadFirma(evento);

        assertTrue(resultado);
    }

    @Test
    public void integridadFirma_XmlValido_FirmaIncorrecta() throws Exception {
        final EventoVFDTO evento = new EventoVFDTO();
        evento.setXml(XmlTestConstants.EVENTO_XML_NO_VALIDO);
        evento.setProceso(VerifactuProcesoEnum.REGISTRO);

        boolean resultado = detectarAnomaliasRegistroEventoBusiness.integridadFirma(evento);

        assertFalse(resultado);
    }

    /**
     * TEST 'trazabilidadCadenaRegistroFaltanteRegistroAnterior'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es PRIMER evento devuelve 'true'
     * 
     * 3: Verificar que si NO es PRIMER evento y hay evento anterior devuelve 'true'.
     * 
     * 4: Verificar que si NO es PRIMER evento y NO hay evento anterior devuelve 'false'.
     */

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_EventoDtoObligatorio() {
        final EventoVFDTO evento = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_EventoIdObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_shouldReturnTrueWhenEventoIsFirst()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);

        when(eventosVFBusiness.getFirst(evento)).thenReturn(evento);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(evento);

        assertTrue(result);
        verify(eventosVFBusiness).getFirst(evento);
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_shouldReturnTrueWhenEventoHasPrevious()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO eventoAnterior = new EventoVFDTO();
        eventoAnterior.setId(1L);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setEventoAnterior(eventoAnterior);

        when(eventosVFBusiness.findById(evento.getEventoAnterior())).thenReturn(eventoAnterior);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(evento);

        assertTrue(result);
        verify(eventosVFBusiness).findById(evento.getEventoAnterior());
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroAnterior_shouldReturnFalseWhenEventoHasNoPrevious()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);

        when(eventosVFBusiness.getFirst(evento)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroAnterior(evento);

        assertFalse(result);
        verify(eventosVFBusiness).getFirst(evento);
    }

    /**
     * TEST 'trazabilidadCadenaRegistroFaltanteRegistroSiguiente'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es ÚLTIMO evento devuelve 'true'
     * 
     * 3: Verificar que si NO es ÚLTIMO evento y hay evento anterior devuelve 'true'.
     * 
     * 4: Verificar que si NO es ÚLTIMO evento y NO hay evento anterior devuelve 'false'.
     */

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_EventoDtoObligatorio() {
        final EventoVFDTO evento = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_EventoIdObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_shouldReturnTrueWhenEventoIsLast()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);

        when(eventosVFBusiness.getLast(evento)).thenReturn(evento);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(evento);

        assertTrue(result);
        verify(eventosVFBusiness).getLast(evento);
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_shouldReturnTrueWhenEventoHasNext()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO eventoSiguiente = new EventoVFDTO();
        eventoSiguiente.setId(1L);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setEventoSiguiente(eventoSiguiente);

        when(eventosVFBusiness.findById(evento.getEventoSiguiente())).thenReturn(eventoSiguiente);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(evento);

        assertTrue(result);
        verify(eventosVFBusiness).findById(evento.getEventoSiguiente());
    }

    @Test
    public void trazabilidadRegistroFaltanteRegistroSiguiente_shouldReturnFalseWhenEventoHasNoNext()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);

        when(eventosVFBusiness.getLast(evento)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaRegistroFaltanteRegistroSiguiente(evento);

        assertFalse(result);
        verify(eventosVFBusiness).getLast(evento);
    }

    /**
     * TEST 'trazabilidadCadenaHuellaNoCoincideRegistroAnterior'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es PRIMER evento devuelve 'true'
     * 
     * 4: Verificar que si NO es PRIMER evento y NO hay evento anterior devuelve 'false'.
     * 
     * 5: Verificar que si NO es PRIMER evento y hay evento anterior y la huella almacenada coincide con la generada devuelve 'true'.
     * 
     * 6: Verificar que si NO es PRIMER evento y NO hay evento anterior y la huella almacenada NO coincide con la generada devuelve 'false'.
     */

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_EventoDtoObligatorio() {

        final EventoVFDTO evento = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_EventoIdObligatorio() {

        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnTrueWhenEventoIsFirst()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getFirst(evento)).thenReturn(evento);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(evento);

        assertTrue(result);
        verify(eventosVFBusiness).getFirst(evento);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnFalseWhenEventoIsNotFirstAndHasNoPrevious()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getFirst(evento)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(evento);

        assertFalse(result);
        verify(eventosVFBusiness).getFirst(evento);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnTrueWhenEventoIsNotFirstAndHasPreviousAndHuellaCoincide()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO eventoAnterior = new EventoVFDTO();
        eventoAnterior.setId(1L);
        eventoAnterior.setXml(XmlTestConstants.EVENTO_XML_VALIDO);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());
        evento.setEventoAnterior(eventoAnterior);

        when(eventosVFBusiness.findById(evento.getEventoAnterior())).thenReturn(eventoAnterior);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(evento);

        assertTrue(result);
        verify(eventosVFBusiness).findById(evento.getEventoAnterior());
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroAnterior_shouldReturnFalseWhenEventoIsNotFirstHasPreviousAndHuellaNoCoincide()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO eventoAnterior = new EventoVFDTO();
        eventoAnterior.setId(1L);
        eventoAnterior.setXml(XmlTestConstants.EVENTO_XML_NO_VALIDO);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());
        evento.setEventoAnterior(eventoAnterior);

        when(eventosVFBusiness.findById(evento.getEventoAnterior())).thenReturn(eventoAnterior);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroAnterior(evento);

        assertFalse(result);
        verify(eventosVFBusiness).findById(evento.getEventoAnterior());
    }

    /**
     * TEST 'trazabilidadCadenaHuellaNoCoincideRegistroSiguiente'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que si es ÚLTIMO evento devuelve 'true'
     * 
     * 4: Verificar que si NO es ÚLTIMO evento y NO hay evento anterior devuelve 'false'.
     * 
     * 5: Verificar que si NO es ÚLTIMO evento y hay evento anterior y la huella almacenada coincide con la generada devuelve 'true'.
     * 
     * 6: Verificar que si NO es ÚLTIMO evento y NO hay evento anterior y la huella almacenada NO coincide con la generada devuelve 'false'.
     */

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_EventoDtoObligatorio() {
        final EventoVFDTO evento = null;

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_EventoIdObligatorio() {

        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions
                .catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnTrueWhenEventoIsLast()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getLast(evento)).thenReturn(evento);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(evento);

        assertTrue(result);
        verify(eventosVFBusiness).getLast(evento);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnFalseWhenEventoIsNotLastAndHasNoNext()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getLast(evento)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(evento);

        assertFalse(result);
        verify(eventosVFBusiness).getLast(evento);
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnTrueWhenEventoIsNotFirstAndHasPreviousAndHuellaCoincide()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO eventoSiguiente = new EventoVFDTO();
        eventoSiguiente.setId(1L);
        eventoSiguiente.setXml(XmlTestConstants.EVENTO_XML_VALIDO);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());
        evento.setEventoSiguiente(eventoSiguiente);

        when(eventosVFBusiness.findById(evento.getEventoSiguiente())).thenReturn(eventoSiguiente);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(evento);

        assertTrue(result);
        verify(eventosVFBusiness).findById(evento.getEventoSiguiente());
    }

    @Test
    public void trazabilidadHuellaNoCoincideRegistroSiguiente_shouldReturnFalseWhenEventoIsNotFirstHasPreviousAndHuellaNoCoincide()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO eventoSiguiente = new EventoVFDTO();
        eventoSiguiente.setId(1L);
        eventoSiguiente.setXml(XmlTestConstants.EVENTO_XML_NO_VALIDO);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());
        evento.setEventoSiguiente(eventoSiguiente);

        when(eventosVFBusiness.findById(evento.getEventoSiguiente())).thenReturn(eventoSiguiente);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadCadenaHuellaNoCoincideRegistroSiguiente(evento);

        assertFalse(result);
        verify(eventosVFBusiness).findById(evento.getEventoSiguiente());
    }

    /**
     * TEST 'trazabilidadFechasRegistroAnterior'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que campo 'fecha' del DTO no es nulo.
     * 
     * 4: Verificar que si es PRIMER evento devuelve 'true'.
     * 
     * 5: Verificar que si NO es PRIMER evento y NO hay evento anterior devuelve 'false'.
     * 
     * 6: Verificar que si NO es PRIMER evento y SI hay evento anterior, y la fecha del evento es POSTERIOR a la del evento anterior devuelve 'true'.
     * 
     * 7: Verificar que si NO es PRIMER evento y SI hay evento anterior, y la fecha del evento es ANTERIOR a la del evento anterior devuelve 'false'.
     */

    @Test
    public void trazabilidadFechaRegistroAnterior_EventoDtoObligatorio() {

        final EventoVFDTO evento = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroAnterior(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_EventoIdObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroAnterior(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_EventoFechaObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroAnterior(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FECHA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnTrueWhenEventoIsFirst() throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getFirst(evento)).thenReturn(evento);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroAnterior(evento);

        assertTrue(result);
        verify(eventosVFBusiness).getFirst(evento);
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnFalseWhenEventoIsNotFirstAndHasNoPrevious()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getFirst(evento)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroAnterior(evento);

        assertFalse(result);
        verify(eventosVFBusiness).getFirst(evento);
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnTrueWhenEventoIsNotFirstAndHasPreviousAndFechaEventoIsAfter()
            throws BusinessException, RuleException, ApiException {

        Date fechaAnterior = calcularFechaAnterior();

        final EventoVFDTO eventoAnterior = new EventoVFDTO();
        eventoAnterior.setId(1L);
        eventoAnterior.setFecha(fechaAnterior);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());
        evento.setEventoAnterior(eventoAnterior);

        when(eventosVFBusiness.findById(evento.getEventoAnterior())).thenReturn(eventoAnterior);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroAnterior(evento);

        assertTrue(result);
        verify(eventosVFBusiness).findById(evento.getEventoAnterior());
    }

    @Test
    public void trazabilidadFechaRegistroAnterior_shouldReturnFalseWhenEventoHasPreviousAndFechaEventoIsBefore()
            throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final EventoVFDTO eventoAnterior = new EventoVFDTO();
        eventoAnterior.setId(1L);
        eventoAnterior.setFecha(fechaPosterior);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());
        evento.setEventoAnterior(eventoAnterior);

        when(eventosVFBusiness.findById(evento.getEventoAnterior())).thenReturn(eventoAnterior);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroAnterior(evento);

        assertFalse(result);
        verify(eventosVFBusiness).findById(evento.getEventoAnterior());
    }

    /**
     * TEST 'trazabilidadFechasRegistroSiguiente'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
     * 
     * 2: Verificar que campo 'id' del DTO no es nulo.
     * 
     * 3: Verificar que campo 'fecha' del DTO no es nulo.
     * 
     * 4: Verificar que si es PRIMER evento devuelve 'true'.
     * 
     * 5: Verificar que si NO es PRIMER evento y NO hay evento anterior devuelve 'false'.
     * 
     * 6: Verificar que si NO es PRIMER evento y SI hay evento anterior, y la fecha del evento es POSTERIOR a la del evento anterior devuelve 'true'.
     * 
     * 7: Verificar que si NO es PRIMER evento y SI hay evento anterior, y la fecha del evento es ANTERIOR a la del evento anterior devuelve 'false'.
     */

    @Test
    public void trazabilidadFechaRegistroSiguiente_EventoDtoObligatorio() {
        final EventoVFDTO evento = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroSiguiente(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_EventoIdObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroSiguiente(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_EventoFechaObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroSiguiente(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FECHA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnTrueWhenEventoIsLast() throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getLast(evento)).thenReturn(evento);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroSiguiente(evento);

        assertTrue(result);
        verify(eventosVFBusiness).getLast(evento);
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnFalseWhenEventoIsNotLastAndHasNoNext()
            throws BusinessException, RuleException, ApiException {

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());

        when(eventosVFBusiness.getLast(evento)).thenReturn(null);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroSiguiente(evento);

        assertFalse(result);
        verify(eventosVFBusiness).getLast(evento);
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnTrueWhenEventoIsNotLastAndHasNextAndFechaEventoIsBefore()
            throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final EventoVFDTO eventoSiguiente = new EventoVFDTO();
        eventoSiguiente.setId(1L);
        eventoSiguiente.setFecha(fechaPosterior);

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(new Date());
        evento.setEventoSiguiente(eventoSiguiente);

        when(eventosVFBusiness.findById(evento.getEventoSiguiente())).thenReturn(eventoSiguiente);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroSiguiente(evento);

        assertTrue(result);
        verify(eventosVFBusiness).findById(evento.getEventoSiguiente());
    }

    @Test
    public void trazabilidadFechaRegistroSiguiente_shouldReturnFalseWhenEventoHasNextAndFechaEventoIsAfter()
            throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final EventoVFDTO eventoSiguiente = new EventoVFDTO();
        eventoSiguiente.setId(1L);
        eventoSiguiente.setFecha(new Date());

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(fechaPosterior);
        evento.setEventoSiguiente(eventoSiguiente);

        when(eventosVFBusiness.findById(evento.getEventoSiguiente())).thenReturn(eventoSiguiente);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasRegistroSiguiente(evento);

        assertFalse(result);
        verify(eventosVFBusiness).findById(evento.getEventoSiguiente());
    }

    /**
     * TEST 'trazabilidadFechasFutura'.
     * 
     * 1: Verificar que DTO del evento no es nulo.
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
    public void trazabilidadFechaFutura_EventoDtoObligatorio() {
        final EventoVFDTO evento = null;

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasFutura(evento));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void trazabilidadFechaFutura_EventoIdObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasFutura(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaFutura_EventoFechaObligatorio() {
        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasFutura(evento));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FECHA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void trazabilidadFechaFutura_ShouldReturnTrueIfEventoFechaBeforeSysDate() throws BusinessException, RuleException, ApiException {

        Date fechaAnterior = calcularFechaAnterior();

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(fechaAnterior);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasFutura(evento);

        assertTrue(result);
    }

    @Test
    public void trazabilidadFechaFutura_ShouldReturnTrueIfEventoFechaAfterSysDate() throws BusinessException, RuleException, ApiException {

        Date fechaPosterior = calcularFechaPosterior();

        final EventoVFDTO evento = new EventoVFDTO();
        evento.setId(1L);
        evento.setFecha(fechaPosterior);

        boolean result = detectarAnomaliasRegistroEventoBusiness.trazabilidadFechasFutura(evento);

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
