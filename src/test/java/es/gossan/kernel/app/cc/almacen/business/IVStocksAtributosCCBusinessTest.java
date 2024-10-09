package es.gossan.kernel.app.cc.almacen.business;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksAtributosCCMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class IVStocksAtributosCCBusinessTest {

    @InjectMocks
    private IVStocksAtributosCCBusiness iVStocksAtributosCCBusiness;

    @Mock
    private IVStocksAtributosCCMapper ivStocksAtributosCCDAO;

    @Mock
    private IVOrdenesCCMapper ivOrdenesCCDAO;
    @Mock
    private IVOrdenListaCCMapper ivOrdenListaCCDAO;

    private static final String STOCK = "stock";
    private static final String STOCK_ARTICULO = "stock.articulo";
    private static final String STOCK_ARTICULO_ID = "stock.articulo.id";
    private static final String STOCK_ALMACEN = "stock.almacen";
    private static final String STOCK_ALMACEN_ID = "stock.almacen.id";
    private static final String NEW_COD_ALMACEN = "newCodAlmacen";
    private static final String NEW_COD_SEQ = "newCodSeq";
    private static final String COD_SEQ = "CodSeq";
    private static final String COD_ABONADO = "codAbonado";
    private static final String COD_ATRIBUTO = "codAtributo";
    private static final String TXT_ATRIBUTO = "txtAtributo";

    private IVStocksCCDTO stock = new IVStocksCCDTO();
    private IVAlmacenCCDTO almacen = new IVAlmacenCCDTO();
    private IVArticulosCCDTO articulo = new IVArticulosCCDTO();

    // FindById

    @Test
    public void beforeFinByIdThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeFindById(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenStockIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenStockArticuloIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenStockArticuloIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO_ID));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenStockAlmacenIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenStockAlmacenIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN_ID));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodSeqIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_SEQ));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodAtributoIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);
        dto.setCodSeq(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ATRIBUTO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeCreate(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_ATRIBUTO));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenStockIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenStockArticuloIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenStockArticuloIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO_ID));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenStockAlmacenIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenStockAlmacenIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN_ID));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenCodSeqIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_SEQ));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenCodAtributoIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);
        dto.setCodSeq(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ATRIBUTO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeModify(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_ATRIBUTO));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenStockIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenStockArticuloIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenStockArticuloIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO_ID));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenStockAlmacenIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenStockAlmacenIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN_ID));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenCodSeqIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        dto.getStock().getArticulo().setId(1L);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.beforeDelete(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_SEQ));
    }

    // FindByArticulo

    @Test
    public void findByArticuloThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findByArticulo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void findByArticuloThrowApiExceptionWhenStockIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findByArticulo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK));
    }

    @Test
    public void findByArticuloThrowApiExceptionWhenStockArticuloIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findByArticulo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO));
    }

    @Test
    public void findByArticuloThrowApiExceptionWhenStockArticuloIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findByArticulo(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO_ID));
    }

    // ActualizarAlmacen2Almacen

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenNewCodAlmacenIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NEW_COD_ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), NEW_COD_ALMACEN));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenNewCodSeqIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setNewCodAlmacen(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NEW_COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), NEW_COD_SEQ));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenCodSeqIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setNewCodAlmacen(1L);
        dto.setNewCodSeq(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_SEQ));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenStockIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setNewCodAlmacen(1L);
        dto.setNewCodSeq(1L);
        dto.setCodSeq(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenStockAlmacenIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setNewCodAlmacen(1L);
        dto.setNewCodSeq(1L);
        dto.setCodSeq(1L);
        dto.setStock(stock);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenStockAlmacenIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setNewCodAlmacen(1L);
        dto.setNewCodSeq(1L);
        dto.setCodSeq(1L);
        dto.setStock(stock);
        dto.getStock().setAlmacen(almacen);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN_ID));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenStockArticuloIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setNewCodAlmacen(1L);
        dto.setNewCodSeq(1L);
        dto.setCodSeq(1L);
        dto.setStock(stock);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO));
    }

    @Test
    public void beforeActualizarAlmacen2AlmacenThrowApiExceptionWhenStockArticuloIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setNewCodAlmacen(1L);
        dto.setNewCodSeq(1L);
        dto.setCodSeq(1L);
        dto.setStock(stock);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);
        dto.getStock().setArticulo(articulo);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.actualizarAlmacen2Almacen(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO_ID));
    }

    // FindWithAbonado

    @Test
    public void findWithAbonadoThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findWithAbonado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void findWithAbonadoThrowApiExceptionWhenStockIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findWithAbonado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK));
    }

    @Test
    public void findWithAbonadoThrowApiExceptionWhenStockAlmacenIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findWithAbonado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN));
    }

    @Test
    public void findWithAbonadoThrowApiExceptionWhenStockAlmacenIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setAlmacen(almacen);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ALMACEN_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findWithAbonado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ALMACEN_ID));
    }

    @Test
    public void findWithAbonadoThrowApiExceptionWhenStockArticuloIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findWithAbonado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO));
    }

    @Test
    public void findWithAbonadoThrowApiExceptionWhenStockArticuloIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setAlmacen(almacen);
        dto.getStock().getAlmacen().setId(1L);
        dto.getStock().setArticulo(articulo);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.findWithAbonado(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO_ID));
    }

    // ObtenerTelefonos

    @Test
    public void obtenerTelefonosThrowApiExceptionWhenDtoIsNull() {
        final IVStocksAtributosCCDTO dto = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.obtenerTelefonos(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerTelefonosThrowApiExceptionWhenStockIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.obtenerTelefonos(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK));
    }

    @Test
    public void obtenerTelefonosThrowApiExceptionWhenStockArticuloIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.obtenerTelefonos(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO));
    }

    @Test
    public void obtenerTelefonosThrowApiExceptionWhenStockArticuloIDIsNull() {
        final IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
        dto.setStock(stock);
        dto.getStock().setArticulo(articulo);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), STOCK_ARTICULO_ID);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.obtenerTelefonos(dto));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), STOCK_ARTICULO_ID));
    }

    // updateCodAbonado

    @Test
    public void updateCodAbonadoThrowApiExceptionWhenCodAbobadoIsNull() {
        final IVStocksAtributosCCDTO filter = new IVStocksAtributosCCDTO();
        filter.setStock(stock);
        filter.getStock().setArticulo(articulo);
        filter.getStock().getArticulo().setId(1L);
        filter.getStock().setAlmacen(almacen);
        filter.getStock().getAlmacen().setId(1L);
        filter.setCodSeq(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_ABONADO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.updateCodAbonado(filter, null));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), COD_ABONADO));
    }

    // updateTxtAtributo

    @Test
    public void updateTxtAtributoThrowApiExceptionWhenTxTAtributoIsNull() {
        final IVStocksAtributosCCDTO filter = new IVStocksAtributosCCDTO();
        filter.setStock(stock);
        filter.getStock().setArticulo(articulo);
        filter.getStock().getArticulo().setId(1L);
        filter.getStock().setAlmacen(almacen);
        filter.getStock().getAlmacen().setId(1L);
        filter.setCodSeq(1L);
        filter.setCodAtributo(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_ATRIBUTO);

        Throwable error = Assertions.catchThrowable(() -> iVStocksAtributosCCBusiness.updateTxtAtributo(filter, null));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0003.getCode(), GenericErrorEnum.ERROR_0002.getCode(), TXT_ATRIBUTO));
    }

}