package es.gossan.kernel.app.cc.almacen.business;

import static org.mockito.Mockito.when;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOModeloCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOTipoInstalacionCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOCCMapper;
import es.gossan.kernel.app.ge.direccion.business.IDireccionCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.security.GosSecurity;

@RunWith(MockitoJUnitRunner.class)
public class IVCTOCCBusinessTest {

    @InjectMocks
    private IVCTOCCBusiness ivCTOCCBusiness;

    @Mock
    private GosSecurity gosSecurity;

    @Mock
    private IVCTOCCMapper ivCTOCCDAO;

    @Mock
    private IDireccionCCBusiness direccionCCBusiness;

    @Mock
    private IIVCTOModeloCCBusiness ivCTOModeloCCBusiness;

    @Mock
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;

    private static final String ID = "id";

    private static final String TXT_REFERENCIA = "txtReferencia";
    private static final String MODELO = "modelo";
    private static final String MODELO_ID = "modelo.id";
    private static final String DIRECCION = "direccion";
    private static final String DIRECCION_LOCALIDAD_ID = "direccion.localidad.id";
    private static final String TIPO_INSTALACION = "tipoInstalacion";
    private static final String TIPO_INSTALACION_ID = "tipoInstalacion.id";
    private static final String TXT_FIBRA = "txtFibra";

    private IVCTOModeloCCDTO modelo = new IVCTOModeloCCDTO();
    private DireccionCCDTO direccion = new DireccionCCDTO();
    private LocalidadGEDTO localidad = new LocalidadGEDTO();
    private IVCTOTipoInstalacionCCDTO tipoInstalacion = new IVCTOTipoInstalacionCCDTO();

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final IVCTOCCDTO CTO = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTxtReferenciaIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_REFERENCIA);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenModeloIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), MODELO);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenModeloIdIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), MODELO_ID);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenDireccionIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), DIRECCION);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenDireccionLocalidadIdIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), DIRECCION_LOCALIDAD_ID);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTipoInstalacionIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);
        CTO.getDireccion().setLocalidad(localidad);
        CTO.getDireccion().getLocalidad().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TIPO_INSTALACION);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTipoInstalacionIdIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);
        CTO.getDireccion().setLocalidad(localidad);
        CTO.getDireccion().getLocalidad().setId(1L);
        CTO.setTipoInstalacion(tipoInstalacion);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TIPO_INSTALACION_ID);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenTxtFibraIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);
        CTO.getDireccion().setLocalidad(localidad);
        CTO.getDireccion().getLocalidad().setId(1L);
        CTO.setTipoInstalacion(tipoInstalacion);
        CTO.getTipoInstalacion().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_FIBRA);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void afterCreateThrowApiExceptionWhenFindModeloReturnNull() throws BusinessException, RuleException, ApiException {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);
        CTO.getDireccion().setLocalidad(localidad);
        CTO.getDireccion().getLocalidad().setId(1L);
        CTO.setTipoInstalacion(tipoInstalacion);
        CTO.getTipoInstalacion().setId(1L);
        CTO.setTxtFibra(TXT_FIBRA);

        when(ivCTOModeloCCBusiness.findById(CTO.getModelo())).thenReturn(null);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0004.getDescription(), MODELO);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.afterCreate(CTO, CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0004.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final IVCTOCCDTO CTO = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenTxtReferenciaIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_REFERENCIA);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenModeloIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        CTO.setTxtReferencia(TXT_REFERENCIA);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), MODELO);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenModeloIdIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), MODELO_ID);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenDireccionIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), DIRECCION);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenDireccionLocalidadIdIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), DIRECCION_LOCALIDAD_ID);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenTipoInstalacionIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);
        CTO.getDireccion().setLocalidad(localidad);
        CTO.getDireccion().getLocalidad().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TIPO_INSTALACION);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenTipoInstalacionIdIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);
        CTO.getDireccion().setLocalidad(localidad);
        CTO.getDireccion().getLocalidad().setId(1L);
        CTO.setTipoInstalacion(tipoInstalacion);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TIPO_INSTALACION_ID);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeModify(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifuThrowApiExceptionWhenTxtFibraIsNull() {
        final IVCTOCCDTO CTO = new IVCTOCCDTO();
        CTO.setId(1L);
        CTO.setTxtReferencia(TXT_REFERENCIA);
        CTO.setModelo(modelo);
        CTO.getModelo().setId(1L);
        CTO.setDireccion(direccion);
        CTO.getDireccion().setLocalidad(localidad);
        CTO.getDireccion().getLocalidad().setId(1L);
        CTO.setTipoInstalacion(tipoInstalacion);
        CTO.getTipoInstalacion().setId(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), TXT_FIBRA);

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeCreate(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0010.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final IVCTOCCDTO CTO = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> ivCTOCCBusiness.beforeDelete(CTO));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

}