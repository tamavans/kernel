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

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.totalDeudaCancelada(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_CANCELADO_CO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void totalDeudaCanceladaThrowApiExceptionWhenCodClienteIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.totalDeudaCancelada(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_CLIENTE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_CANCELADO_CO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerDeudaCancelada

    @Test
    public void obtenerDeudaCanceladaThrowApiExceptionWhenDtoIsNull() {
        final CanceladoCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.obtenerDeudaCancelada(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_CANCELADO_CO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDeudaCanceladaThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.obtenerDeudaCancelada(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_INTRO_CARTERA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_CANCELADO_CO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateCambioFactura

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenDtoIsNull() {
        final CanceladoCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_CANCELADO_CO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenNumFacInternoIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NUM_FAC_INTERNO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_CANCELADO_CO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenNumFacturaIsNull() {
        final CanceladoCODTO dto = new CanceladoCODTO();
        dto.setNumFacInterno(1L);

        Throwable error = Assertions.catchThrowable(() -> canceladoCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NUM_FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_CANCELADO_CO_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
