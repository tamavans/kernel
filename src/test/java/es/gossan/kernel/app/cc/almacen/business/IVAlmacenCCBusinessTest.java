package es.gossan.kernel.app.cc.almacen.business;

import static org.mockito.Mockito.when;

import java.sql.SQLException;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVAlmacenCCMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.security.GosSecurity;

@RunWith(MockitoJUnitRunner.class)
public class IVAlmacenCCBusinessTest {
    @InjectMocks
    private IVAlmacenCCBusiness ivAlmacenCCBusiness;

    @Mock
    GosSecurity gosSecurity;

    @Mock
    IVAlmacenCCMapper ivAlmacenCCDAO;

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String COD_ARTICULO = "codArticulo";

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVAlmacenCCDTO almacen = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.beforeCreate(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsNull() {
        final IVAlmacenCCDTO almacen = new IVAlmacenCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.beforeCreate(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0006.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVAlmacenCCDTO almacen = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.beforeModify(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final IVAlmacenCCDTO almacen = new IVAlmacenCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.beforeModify(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsNull() {
        final IVAlmacenCCDTO almacen = new IVAlmacenCCDTO();
        almacen.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.beforeModify(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0006.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVAlmacenCCDTO almacen = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.beforeDelete(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    // ObtenerAlacenesPorAticulo

    @Test
    public void obtenerAlmacenesPorAticuloThrowApiExceptionWhenDtoIsNull() {
        final IVAlmacenCCDTO almacen = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.obtenerAlmacenesPorAticulo(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0006.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerAlmacenesPorAticuloThrowApiExceptionWhenCodArticuloIsNull() {
        final IVAlmacenCCDTO almacen = new IVAlmacenCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.obtenerAlmacenesPorAticulo(almacen));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0006.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerAlmacenesPorAticuloThrowBusinessException() throws BusinessException, ApiException {
        final IVAlmacenCCDTO almacen = new IVAlmacenCCDTO();
        almacen.setCodArticulo(1L);

        final String expectedMessage = BusinessErrorCode.ERROR_INTERNO.getCode();
        when(ivAlmacenCCBusiness.obtenerAlmacenesPorAticulo(almacen)).thenThrow(new SQLException());

        Throwable error = Assertions.catchThrowable(() -> ivAlmacenCCBusiness.obtenerAlmacenesPorAticulo(almacen));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class).hasMessage(expectedMessage);
    }
}
