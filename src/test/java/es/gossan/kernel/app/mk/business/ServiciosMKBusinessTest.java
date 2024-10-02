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
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.dto.enums.IndAdelantadoEnum;
import es.gossan.common.utils.dto.enums.IndFacturacionEnum;
import es.gossan.kernel.app.mk.business.ServiciosMKBusiness;
import es.gossan.kernel.app.mk.mapper.ServiciosMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class ServiciosMKBusinessTest {

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String FEC_DESDE = "fecDesde";
    private static final String PRODUCTO = "producto";
    private static final String PRODUCTO_ID = "producto.id";
    private static final String IND_ADELANTADO = "IndAdelantado";
    private static final String COD_GRUPO_SERVICIO = "codGrupoServicio";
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
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());
        ;

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenNameIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenFecDesdeIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FEC_DESDE);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenProductoDTOIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenProductoIdIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO_ID);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenIndAdelantadoIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_ADELANTADO);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenCodGrupoServicioIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        servicio.setIndAdelantado(IndAdelantadoEnum.ADELANTADO);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_GRUPO_SERVICIO);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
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
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_FACTURACION);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeCreate(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeModify

    @Test
    public void beforeModifyThrowExceptionWhenDTOIsNull() {
        final ServiciosMKDTO servicio = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIdIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenNameIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenFecDesdeIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FEC_DESDE);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenProductoIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenProductoIdIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO_ID);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIndAdelantadoIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_ADELANTADO);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenCodGrupoServicioIsNull() {
        final ServiciosMKDTO servicio = new ServiciosMKDTO(1l);
        servicio.setName("name");
        servicio.setFecDesde(new Date());
        servicio.setProducto(new ProductoGEDTO());
        servicio.getProducto().setId(1L);
        servicio.setIndAdelantado(IndAdelantadoEnum.ADELANTADO);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_GRUPO_SERVICIO);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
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
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_FACTURACION);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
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
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_PROVISIONABLE);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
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
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IND_VISIBLE_FACTURA);

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeModify(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0023.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeDelete

    @Test
    public void beforeDeleteThrowExceptionWhenDTOIsNull() {
        final ServiciosMKDTO servicio = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> serviciosMKBusiness.beforeDelete(servicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }
}
