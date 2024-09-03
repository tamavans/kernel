package es.gossan.kernel.app.co.cobros.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.kernel.app.co.cobros.mapper.CanceladoCOMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class CanceladoCOBusinessTest {

    private static final String COD_CLIENTE = "codCliente";
    private static final String NUM_FACTURA = "numFactura";
    private static final String NUM_FAC_INTERNO = "numFacInterno";
    private static final String COD_INTRO_CARTERA = "codIntroCartera";

    @InjectMocks
    private CanceladoCOBusiness canceladoCOBusiness;

    @Mock
    CanceladoCOMapper canceladoCODAO;

    // totalDeudaCancelada

    @Test
    public void totalDeudaCanceladaThrowApiExceptionWhenDtoIsNull() {
        final CanceladoCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.totalDeudaCancelada(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0017.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void totalDeudaCanceladaThrowApiExceptionWhenCodClienteIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_CLIENTE);

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.totalDeudaCancelada(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0017.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerDeudaCancelada

    @Test
    public void obtenerDeudaCanceladaThrowApiExceptionWhenDtoIsNull() {
        final CanceladoCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.obtenerDeudaCancelada(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0017.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDeudaCanceladaThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.obtenerDeudaCancelada(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0017.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateCambioFactura

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenDtoIsNull() {
        final CanceladoCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0017.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenNumFacInternoIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NUM_FAC_INTERNO);

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0017.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenNumFacturaIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();
        dto.setNumFacInterno(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NUM_FACTURA);

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0017.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
