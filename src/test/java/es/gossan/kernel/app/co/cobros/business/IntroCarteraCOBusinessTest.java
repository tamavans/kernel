package es.gossan.kernel.app.co.cobros.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.kernel.app.co.cobros.mapper.IntroCarteraCOMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class IntroCarteraCOBusinessTest {

    @InjectMocks
    private IntroCarteraCOBusiness introCarteraCOBusiness;

    @Mock
    IntroCarteraCOMapper introCarteraCODAO;

    private static final String COD_INTRO_CARTERA = "codIntroCartera";
    private static final String COD_INCIDENCIA = "codIncidencia";
    private static final String IMP_IMPORTE = "impImporte";
    private static final String IND_REFINANCIACION = "indRefinanciacion";
    private static final String FACTURA = "factura";
    private static final String FACTURA_ID = "factura.id";
    private static final String FACTURA_NUM_FACTURA = "factura.numFactura";

    // beforeFindById

    @Test
    public void beforeFindByIdThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeFindById(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeFindByIdThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeFindById(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeDelete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenFacturaIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        dto.setCodIntroCartera(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenFacturaIdIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setCodIntroCartera(1L);
        dto.setFactura(factura);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA_ID);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeModify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerCodIncidencias

    @Test
    public void obtenerCodIncidenciasThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerCodIncidencias(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerCodIncidenciasThrowApiExceptionWhenFacturaIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        dto.setCodIntroCartera(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerCodIncidencias(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerCodIncidenciasThrowApiExceptionWhenFacturaIdIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setCodIntroCartera(1L);
        dto.setFactura(factura);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA_ID);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerCodIncidencias(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerDatosPago

    @Test
    public void obtenerDatosPagoThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerDatosPago(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDatosPagoThrowApiExceptionWhenFacturaIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        dto.setCodIntroCartera(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerDatosPago(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerDatosPagoThrowApiExceptionWhenFacturaIdIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setCodIntroCartera(1L);
        dto.setFactura(factura);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA_ID);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerDatosPago(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerDatosDesaplicarPago

    @Test
    public void obtenerDatosDesaplicarPagoThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerDatosDesaplicarPago(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDatosDesaplicarPagoThrowApiExceptionWhenFacturaIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        dto.setCodIntroCartera(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerDatosDesaplicarPago(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerDatosDesaplicarPagoThrowApiExceptionWhenFacturaIdIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setCodIntroCartera(1L);
        dto.setFactura(factura);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA_ID);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerDatosDesaplicarPago(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateIncidencia

    @Test
    public void updateIncidenciaThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateIncidencia(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateIncidenciaThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateIncidencia(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // actualizarCaja

    @Test
    public void actualizarCajaThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.actualizarCaja(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void actualizarCajaThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.actualizarCaja(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerIndDesaplicado

    @Test
    public void obtenerIndDesaplicadoThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerIndDesaplicado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerIndDesaplicadoThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerIndDesaplicado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateIntroCarteraDesplicar

    @Test
    public void updateIntroCarteraDesplicarThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateIntroCarteraDesplicar(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateIntroCarteraDesplicarThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateIntroCarteraDesplicar(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerImporteIncidencia

    @Test
    public void obtenerImporteIncidenciaThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerImporteIncidencia(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerImporteIncidenciaThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INCIDENCIA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.obtenerImporteIncidencia(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateCambioFactura

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenFacturaIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        dto.setCodIntroCartera(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenFacturaIdIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setCodIntroCartera(1L);
        dto.setFactura(factura);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA_ID);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenNumFacturaIdBlank() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setCodIntroCartera(1L);
        dto.setFactura(factura);
        dto.getFactura().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FACTURA_NUM_FACTURA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateRefinanciacion

    @Test
    public void updateRefinanciacionThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateRefinanciacion(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateRefinanciacionThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateRefinanciacion(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void updateRefinanciacionThrowApiExceptionWhenIndRefinanciacionIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        dto.setCodIntroCartera(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_REFINANCIACION);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.updateRefinanciacion(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // addCargo

    @Test
    public void addCargoThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.addCargo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void addCargoThrowApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.addCargo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void addCargoThrowApiExceptionWhenImporteIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        dto.setCodIntroCartera(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IMP_IMPORTE);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.addCargo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // fixTxtObsDesaplicado

    @Test
    public void fixTxtObsDesaplicadoThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.fixTxtObsDesaplicado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void fixTxtObsDesaplicadoApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.fixTxtObsDesaplicado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // findPagoRemesa

    @Test
    public void findPagoRemesaThrowApiExceptionWhenDtoIsNull() {
        final IntroCarteraCODTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.findPagoRemesa(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void findPagoRemesaApiExceptionWhenCodIntroCarteraIsNull() {
        final IntroCarteraCODTO dto = new IntroCarteraCODTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INTRO_CARTERA);

        Throwable error = Assertions.catchThrowable(() -> introCarteraCOBusiness.findPagoRemesa(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0015.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
