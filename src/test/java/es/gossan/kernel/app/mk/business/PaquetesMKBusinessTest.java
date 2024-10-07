package es.gossan.kernel.app.mk.business;

import java.util.Date;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.kernel.app.mk.mapper.PaquetesMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class PaquetesMKBusinessTest {

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String FEC_DESDE = "fecDesde";
    private static final String PRODUCTO = "producto";
    private static final String PRODUCTO_ID = "producto.id";
    private static final String COD_AGRUPACION = "codAgrupacion";

    @InjectMocks
    private PaquetesMKBusiness paquetesMKBusiness;

    @Mock
    private IUtilsMessages utilsMessages;
    @Mock
    private PaquetesMKMapper paquetesMKDAO;

    // beforeCreate

    @Test
    public void beforeCreateThrowExceptionWhenDTOIsNull() {
        final PaquetesMKDTO paquete = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());
        ;

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeCreate(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenNameIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeCreate(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenFecDesdeIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        paquete.setName("name");
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FEC_DESDE);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeCreate(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenProductoDTOIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeCreate(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenProductoIdIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        paquete.setProducto(new ProductoGEDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO_ID);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeCreate(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeModify

    @Test
    public void beforeModifyThrowExceptionWhenDTOIsNull() {
        final PaquetesMKDTO paquete = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeModify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIdIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeModify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenNameIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeModify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenFecDesdeIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        paquete.setName("name");
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FEC_DESDE);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeModify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenProductoIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeModify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenProductoIdIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO(1l);
        paquete.setName("name");
        paquete.setFecDesde(new Date());
        paquete.setProducto(new ProductoGEDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PRODUCTO_ID);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeModify(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeDelete

    @Test
    public void beforeDeleteThrowExceptionWhenDTOIsNull() {
        final PaquetesMKDTO paquete = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeDelete(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeDeleteThrowExceptionWhenIdIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeDelete(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeDeleteThrowExceptionWhenIdIsInvalid() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        paquete.setId(0L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.beforeDelete(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0005.getCode()));
    }

    // OPTENER PAQUETES 4 AGRUPACION

    @Test
    public void obtenerPaquetes4AgrupacionThrowExceptionWhenDTOIsNull() {
        final PaquetesMKDTO paquete = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.obtenerPaquetes4Agrupacion(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerPaquetes4AgrupacionThrowExceptionWhenCodAgrupacionIsNull() {
        final PaquetesMKDTO paquete = new PaquetesMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_AGRUPACION);

        Throwable error = Assertions.catchThrowable(() -> paquetesMKBusiness.obtenerPaquetes4Agrupacion(paquete));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0022.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
