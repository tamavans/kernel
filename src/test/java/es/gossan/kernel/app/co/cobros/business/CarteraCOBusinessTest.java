package es.gossan.kernel.app.co.cobros.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.kernel.app.co.cobros.mapper.CarteraCOMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class CarteraCOBusinessTest {

    @InjectMocks
    private CarteraCOBusiness carteraCOBusiness;

    @Mock
    CarteraCOMapper carteraCODAO;

    private static final String ID = "id";
    private static final String FACTURA = "factura";
    private static final String FACTURA_ID = "factura.id";
    private static final String COD_CLIENTE = "codCliente";
    private static final String FACTURA_NUM_FACTURA = "factura.numFactura";
    private static final String IMP_DEBE = "impDebe";

    // beforeDelete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenFacturaIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.beforeDelete(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenFacturaIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setFactura(factura);

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.beforeDelete(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateCSBExtra

    // deudaTotalCliente

    @Test
    public void deudaTotalClienteThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.deudaTotalCliente(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void deudaTotalClienteThrowApiExceptionWhenCodClienteIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.deudaTotalCliente(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_CLIENTE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerImporteClienteCartera

    @Test
    public void obtenerImporteClienteCarteraThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerImporteClienteCartera(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerImporteClienteCarteraThrowApiExceptionWhenCodClienteIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerImporteClienteCartera(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_CLIENTE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateDevolucion

    @Test
    public void updateDevolucionThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateDevolucion(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateDevolucionThrowApiExceptionWhenIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateDevolucion(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // deleteByIntroCartera

    @Test
    public void deleteByIntroCarteraThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.deleteByIntroCartera(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void deleteByIntroCarteraThrowApiExceptionWhenIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.deleteByIntroCartera(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateCambioFactura

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenFacturaIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenFacturaIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setFactura(factura);

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void updateCambioFacturaThrowApiExceptionWhenNumFacturaIdBlank() {
        final CarteraCODTO dto = new CarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setFactura(factura);
        dto.getFactura().setId(1L);

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateCambioFactura(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA_NUM_FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // updateImporte

    @Test
    public void updateImporteThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateImporte(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateImporteThrowApiExceptionWhenIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateImporte(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerDatosPago

    @Test
    public void obtenerDatosPagoThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerDatosPago(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDatosPagoThrowApiExceptionWhenFacturaIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerDatosPago(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerDatosPagoThrowApiExceptionWhenFacturaIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setFactura(factura);

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerDatosPago(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // existeEnCarteraPorNumFactInterno

    @Test
    public void existeEnCarteraPorNumFactInternoThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.existeEnCarteraPorNumFactInterno(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void existeEnCarteraPorNumFactInternoThrowApiExceptionWhenFacturaIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.existeEnCarteraPorNumFactInterno(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void existeEnCarteraPorNumFactInternoThrowApiExceptionWhenFacturaIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setFactura(factura);

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.existeEnCarteraPorNumFactInterno(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerAbonoCarteraPorIDFactura

    @Test
    public void obtenerAbonoCarteraPorIDFacturaThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerAbonoCarteraPorIDFactura(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerAbonoCarteraPorIDFacturaThrowApiExceptionWhenFacturaIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerAbonoCarteraPorIDFactura(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerAbonoCarteraPorIDFacturaThrowApiExceptionWhenFacturaIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();
        final FacturaBIDTO factura = new FacturaBIDTO();
        dto.setFactura(factura);

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerAbonoCarteraPorIDFactura(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FACTURA_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerAbonoCarteraPorCliente

    @Test
    public void obtenerAbonoCarteraPorClienteThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerAbonoCarteraPorCliente(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerAbonoCarteraPorClienteThrowApiExceptionWhenCodClienteIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerAbonoCarteraPorCliente(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_CLIENTE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // obtenerDarkSideCarteraPorCliente

    @Test
    public void obtenerDarkSideCarteraPorClienteThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerDarkSideCarteraPorCliente(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDarkSideCarteraPorClienteThrowApiExceptionWhenCodClienteIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.obtenerDarkSideCarteraPorCliente(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_CLIENTE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // sepa

    @Test
    public void sepaThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.sepa(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    // cargoEnTarjeta

    @Test
    public void cargoEnTarjetaThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.cargoEnTarjeta(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    // remesaStripe

    @Test
    public void remesaStripeThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.remesaStripe(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    // remesaStripe

    @Test
    public void updateFechaGeneracionCarteraThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateFechaGeneracionCartera(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void updateFechaGeneracionCarteraThrowApiExceptionWhenIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.updateFechaGeneracionCartera(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // remesaStripe

    @Test
    public void addCargoThrowApiExceptionWhenDtoIsNull() {
        final CarteraCODTO dto = null;

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.addCargo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void addCargoThrowApiExceptionWhenIdIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.addCargo(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void addCargoThrowApiExceptionWhenImDebeIsNull() {
        final CarteraCODTO dto = new CarteraCODTO();
        dto.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> carteraCOBusiness.addCargo(dto));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(IMP_DEBE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0016.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
