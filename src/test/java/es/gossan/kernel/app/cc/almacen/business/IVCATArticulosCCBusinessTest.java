package es.gossan.kernel.app.cc.almacen.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.almacen.IVCATArticulosCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVCATArticulosCCMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.security.GosSecurity;

@RunWith(MockitoJUnitRunner.class)
public class IVCATArticulosCCBusinessTest {
    @InjectMocks
    private IVCATArticulosCCBusiness ivCATArticulosCCBusiness;

    @Mock
    GosSecurity gosSecurity;

    @Mock
    IVCATArticulosCCMapper ivCATArticulosCCDAO;

    private static final String ID = "id";
    private static final String NAME = "name";

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVCATArticulosCCDTO categoria = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivCATArticulosCCBusiness.beforeCreate(categoria));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsNull() {
        final IVCATArticulosCCDTO categoria = new IVCATArticulosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivCATArticulosCCBusiness.beforeCreate(categoria));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0008.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVCATArticulosCCDTO categoria = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivCATArticulosCCBusiness.beforeModify(categoria));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final IVCATArticulosCCDTO categoria = new IVCATArticulosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> ivCATArticulosCCBusiness.beforeModify(categoria));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsNull() {
        final IVCATArticulosCCDTO categoria = new IVCATArticulosCCDTO();
        categoria.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivCATArticulosCCBusiness.beforeModify(categoria));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0008.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVCATArticulosCCDTO categoria = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivCATArticulosCCBusiness.beforeDelete(categoria));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }
}
