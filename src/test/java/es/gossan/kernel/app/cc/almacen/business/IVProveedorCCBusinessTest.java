package es.gossan.kernel.app.cc.almacen.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVProveedorCCMapper;
import es.gossan.kernel.app.ge.direccion.business.IDireccionCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@RunWith(MockitoJUnitRunner.class)
public class IVProveedorCCBusinessTest {

    @InjectMocks
    private IVProveedorCCBusiness ivProveedorCCBusiness;

    @Mock
    private GosSecurity gosSecurity;

    @Mock
    private IVProveedorCCMapper ivProveedorCCDAO;

    @Mock
    private IParamGSBusiness paramGSBusiness;

    @Mock
    private IDireccionCCBusiness direccionCCBusiness;

    private static final String ID = "id";
    private static final String NAME = "name";

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVProveedorCCDTO proveedor = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeCreate(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsNull() {
        final IVProveedorCCDTO proveedor = new IVProveedorCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeCreate(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0009.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVProveedorCCDTO proveedor = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeModify(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final IVProveedorCCDTO proveedor = new IVProveedorCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeModify(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsNull() {
        final IVProveedorCCDTO proveedor = new IVProveedorCCDTO();
        proveedor.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeModify(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0009.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVProveedorCCDTO proveedor = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeDelete(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

}
