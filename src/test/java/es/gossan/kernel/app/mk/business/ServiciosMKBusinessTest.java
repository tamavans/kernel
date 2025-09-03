package es.gossan.kernel.app.mk.business;

import java.util.Date;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.dto.enums.IndAdelantadoEnum;
import es.gossan.common.utils.dto.enums.IndFacturacionEnum;
import es.gossan.kernel.app.mk.mapper.ServiciosMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class ServiciosMKBusinessTest {

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String FEC_DESDE = "fecDesde";
    private static final String PRODUCTO = "producto";
    private static final String PRODUCTO_ID = "producto.id";
    private static final String IND_ADELANTADO = "IndAdelantado";
    private static final String IND_FACTURACION = "indFacturacion";
    private static final String IND_PROVISIONABLE = "indProvisonable";
    private static final String IND_VISIBLE_FACTURA = "indVisibleFactura";

    @InjectMocks
    private ServiciosMKBusiness serviciosMKBusiness;

    @Mock
    private IUtilsMessages utilsMessages;
    @Mock
    private ServiciosMKMapper serviciosMKDAO;

    // beforeCreate

    @Test
    public void beforeCreateThrowExceptionWhenDTOIsNull() {
        final ServiciosMKDTO servicio = null;

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenNameIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NAME);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenFecDesdeIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FEC_DESDE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenProductoDTOIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(PRODUCTO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenProductoIdIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(PRODUCTO_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenIndAdelantadoIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(IND_ADELANTADO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenIndFacturacionIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        servicio.setIndAdelantado(IndAdelantadoEnum.ADELANTADO);
        servicio.setCodGrupoServicio(1L);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(IND_FACTURACION);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeModify

    @Test
    public void beforeModifyThrowExceptionWhenDTOIsNull() {
        final ServiciosMKDTO servicio = null;

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIdIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenNameIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NAME);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenFecDesdeIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FEC_DESDE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenProductoIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        servicio.setFecDesde(new Date());

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(PRODUCTO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenProductoIdIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(PRODUCTO_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIndAdelantadoIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(IND_ADELANTADO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIndFacturacionIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1L);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        servicio.setIndAdelantado(IndAdelantadoEnum.ADELANTADO);
        servicio.setCodGrupoServicio(1L);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(IND_FACTURACION);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIndProvisonableIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1L);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        servicio.setIndAdelantado(IndAdelantadoEnum.ADELANTADO);
        servicio.setCodGrupoServicio(1L);
        servicio.setIndFacturacion(IndFacturacionEnum.PERIODICA);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(IND_PROVISIONABLE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIndVisibleFacturaIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1L);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        servicio.setIndAdelantado(IndAdelantadoEnum.ADELANTADO);
        servicio.setCodGrupoServicio(1L);
        servicio.setIndFacturacion(IndFacturacionEnum.PERIODICA);
        servicio.setIndProvisonable(true);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(IND_VISIBLE_FACTURA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeDelete

    @Test
    public void beforeDeleteThrowExceptionWhenDTOIsNull() {
        final ServiciosMKDTO servicio = null;
        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeDelete(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }
}
