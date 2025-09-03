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

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeCreate(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsNull() {
        final IVProveedorCCDTO proveedor = new IVProveedorCCDTO();

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeCreate(proveedor));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NAME);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_PROVEEDOR_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVProveedorCCDTO proveedor = null;

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeModify(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final IVProveedorCCDTO proveedor = new IVProveedorCCDTO();

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeModify(proveedor));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsNull() {
        final IVProveedorCCDTO proveedor = new IVProveedorCCDTO();
        proveedor.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeModify(proveedor));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NAME);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_PROVEEDOR_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVProveedorCCDTO proveedor = null;

        Throwable error = Assertions.catchThrowable(() -> ivProveedorCCBusiness.beforeDelete(proveedor));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

}
