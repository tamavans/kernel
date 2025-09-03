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

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTxtMarcaIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(TXT_MARCA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTxtModeloIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(TXT_MODELO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NAME);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodGrupoServicioIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);
        articulo.setName(NAME);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_GRUPO_SERVICIO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenCodProductoIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);
        articulo.setName(NAME);
        articulo.setCodGrupoServicio(1L);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeCreate(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(COD_PRODUCTO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVArticulosCCDTO articulo = null;

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenTxtMarcaIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(TXT_MARCA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenTxtModeloIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);
        articulo.setTxtMarca(TXT_MARCA);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(TXT_MODELO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(NAME);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenConceptoIsNull() {
        final IVArticulosCCDTO articulo = new IVArticulosCCDTO();
        articulo.setId(1L);
        articulo.setTxtMarca(TXT_MARCA);
        articulo.setTxtModelo(TXT_MODELO);
        articulo.setName(NAME);

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeModify(articulo));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(CONCEPTO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVArticulosCCDTO articulo = null;

        Throwable error = Assertions.catchThrowable(() -> ivArticulosCCBusiness.beforeDelete(articulo));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

}
