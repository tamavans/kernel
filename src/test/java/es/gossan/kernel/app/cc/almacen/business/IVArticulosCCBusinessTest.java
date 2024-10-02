package es.gossan.kernel.app.cc.almacen.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVArticulosCCMapper;
import es.gossan.kernel.app.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@RunWith(MockitoJUnitRunner.class)
public class IVArticulosCCBusinessTest {

    @InjectMocks
    private IVArticulosCCBusiness ivArticulosCCBusiness;

    @Mock
    private GosSecurity gosSecurity;

    @Mock
    private IVArticulosCCMapper ivArticulosCCDAO;

    @Mock
    private IParamGSBusiness paramGSBusiness;

    @Mock
    private IConceptosBIBusiness conceptosBIBusiness;

    @Mock
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;

    private static final String ID = "id";
    private static final String TXT_MARCA = "txtMarca";
    private static final String TXT_MODELO = "txtModelo";
    private static final String NAME = "name";
    private static final String COD_GRUPO_SERVICIO = "codGrupoServicio";
    private static final String COD_PRODUCTO = "codProducto";
    private static final String CONCEPTO = "concepto";

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVArticulosCCDTO articulo = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTxtMarcaIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_MARCA);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTxtModeloIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_MODELO);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodGrupoServicioIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);
        articulo.setName(NAME);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_GRUPO_SERVICIO);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodProductoIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);
        articulo.setName(NAME);
        articulo.setCodGrupoServicio(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_PRODUCTO);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVArticulosCCDTO articulo = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenTxtMarcaIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_MARCA);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenTxtModeloIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);
        articulo.setTxtMarca(TXT_MARCA);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_MODELO);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenConceptoIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);
        articulo.setName(NAME);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), CONCEPTO);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0007.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVArticulosCCDTO articulo = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeDelete(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

}
