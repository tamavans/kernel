package es.gossan.kernel.app.cc.almacen.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.kernel.app.cc.almacen.business.IVOrdenListaCCBusiness.ClassErrorEnum;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class IVOrdenListaCCBusinessTest {

    @InjectMocks
    private IVOrdenListaCCBusiness iVOrdenListaCCBusiness;

    @Mock
    private IIVStocksCCBusiness ivStocksCCBusiness;

    @Mock
    private IVOrdenListaCCMapper ivOrdenListaCCMapper;

    private static final String ARTICULO = "articulo";
    private static final String ARTICULO_ID = "articulo.id";
    private static final String COD_SEQ = "codSeq";
    private static final String COD_ORDEN = "codOrden";
    private static final String NUM_UNIDADES = "numUnidades";

    private IVArticulosCCDTO articulo = new IVArticulosCCDTO();

    // beforeCreate
    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVOrdenListaCCDTO dto = null;
        final String expectedMessage = GenericErrorEnum.ERROR_0001.getMessage();

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenArticuloIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();

        final String expectedMessage = String.format(GenericErrorEnum.ERROR_0002.getMessage(), ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0002.getCode(), ARTICULO));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenArticuloIdIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();
        dto.setArticulo(articulo);

        final String expectedMessage = String.format(GenericErrorEnum.ERROR_0002.getMessage(), ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0002.getCode(), ARTICULO_ID));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNumUnidadesIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();
        dto.setArticulo(articulo);
        dto.getArticulo().setId(1L);

        final String expectedMessage = String.format(GenericErrorEnum.ERROR_0002.getMessage(), NUM_UNIDADES);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0002.getCode(), NUM_UNIDADES));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNumUnidadesIsLessThanOne() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();
        dto.setArticulo(articulo);
        dto.getArticulo().setId(1L);
        dto.setNumUnidades(0d);

        final String expectedMessage = String.format(GenericErrorEnum.ERROR_0005.getMessage(), NUM_UNIDADES);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0005.getCode(), NUM_UNIDADES));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNumUnidadesIsVinculatedToAttributeAndIsDecimal() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();
        dto.setArticulo(articulo);
        dto.getArticulo().setId(1L);
        dto.getArticulo().setNumAtributos(1L);
        dto.setNumUnidades(1.2);

        final String expectedMessage = ClassErrorEnum.ERROR_1001.getMessage();

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodOrdenIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();
        dto.setArticulo(articulo);
        dto.getArticulo().setId(1L);
        dto.setNumUnidades(1d);
        dto.setCodSeq(1L);

        final String expectedMessage = String.format(GenericErrorEnum.ERROR_0002.getMessage(), COD_ORDEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_ORDEN));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodOrdenIsLessThanOne() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();
        dto.setArticulo(articulo);
        dto.getArticulo().setId(1L);
        dto.setNumUnidades(1d);
        dto.setCodSeq(1L);
        dto.setCodOrden(0L);

        final String expectedMessage = String.format(GenericErrorEnum.ERROR_0005.getMessage(), COD_ORDEN);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0005.getCode(), COD_ORDEN));
    }

    // beforeModify
    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVOrdenListaCCDTO dto = null;
        final String expectedMessage = GenericErrorEnum.ERROR_0001.getMessage();

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenCodSeqIsNull() {
        final IVOrdenListaCCDTO dto = new IVOrdenListaCCDTO();

        final String expectedMessage = String.format(GenericErrorEnum.ERROR_0002.getMessage(), COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> iVOrdenListaCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0004.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_SEQ));
    }
}
