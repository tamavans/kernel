package es.gossan.kernel.app.sp.data.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.sql.SQLException;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.kernel.app.sp.data.business.AsignacionesSPBusiness.ClassErrorEnum;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesSPMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class AsignacionesSPBusinessTest {

    @InjectMocks
    private AsignacionesSPBusiness asignacionesSPBusiness;

    @Mock
    AsignacionesSPMapper asignacionesSPMapper;

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String COD_INCIDENCIA = "codincidencia";
    private static final String COD_SEQ = "codSeq";

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final AsignacionesSPDTO asignacion = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeCreate(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenNameIsNull() {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeCreate(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenAssignationExists() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setName(NAME);

        when(asignacionesSPMapper.exists(any(AsignacionesSPDTO.class))).thenReturn(1);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1002.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeCreate(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1002.getCode()));
    }

    // Modify

    @Test
    public void beforeModifyThrowApiExceptionWhenDtoIsNull() {
        final AsignacionesSPDTO asignacion = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeModify(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenIdIsNull() {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeModify(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenNameIsNull() {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), NAME);

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeModify(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowApiExceptionWhenAssignationExists() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        asignacion.setName(NAME);

        when(asignacionesSPMapper.exists(any(AsignacionesSPDTO.class))).thenReturn(1);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1002.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeModify(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1002.getCode()));
    }

    // Delete

    @Test
    public void afterDeleteThrowApiExceptionWhenAssignationIsInUseInAccionAsistente() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        asignacion.setName(NAME);

        when(asignacionesSPMapper.asignadoAccionAsistente(any(AsignacionesSPDTO.class))).thenReturn(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.afterDelete(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    @Test
    public void afterDeleteThrowApiExceptionWhenAssignationIsInUseInIncidenciaAsistente() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        asignacion.setName(NAME);

        when(asignacionesSPMapper.asignadoIncidenciaAsistente(any(AsignacionesSPDTO.class))).thenReturn(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.afterDelete(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    @Test
    public void afterDeleteThrowApiExceptionWhenAssignationIsInUseInIncidencia() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        asignacion.setName(NAME);

        when(asignacionesSPMapper.asignadoIncidencia(any(AsignacionesSPDTO.class))).thenReturn(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.afterDelete(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    @Test
    public void afterDeleteThrowApiExceptionWhenAssignationIsInUseInPlanIncidencia() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        asignacion.setName(NAME);

        when(asignacionesSPMapper.asignadoPlanIncidencia(any(AsignacionesSPDTO.class))).thenReturn(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.afterDelete(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    @Test
    public void afterDeleteThrowApiExceptionWhenAssignationIsInUseInGeoPosition() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        asignacion.setName(NAME);

        when(asignacionesSPMapper.asignadoGeoPosition(any(AsignacionesSPDTO.class))).thenReturn(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.afterDelete(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    @Test
    public void afterDeleteThrowApiExceptionWhenAssignationIsInUseInPaqueteIncidencia() throws GossanMapperException, SQLException {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setId(1L);
        asignacion.setName(NAME);

        when(asignacionesSPMapper.asignadoPaqueteIncidencia(any(AsignacionesSPDTO.class))).thenReturn(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_1001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.afterDelete(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final AsignacionesSPDTO asignacion = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.beforeDelete(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    // obtenerAsignacionesIncidencias

    @Test
    public void obtenerAsignacionesIncidenciasThrowApiExceptionWhenDtoIsNull() {
        final AsignacionesSPDTO asignacion = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.obtenerAsignacionesIncidencias(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerAsignacionesIncidenciasThrowApiExceptionWhenCodIncidenciaIsNull() {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_INCIDENCIA);

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.obtenerAsignacionesIncidencias(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerAsignacionesIncidenciasThrowApiExceptionWhenCodSeqIsNull() {
        final AsignacionesSPDTO asignacion = new AsignacionesSPDTO();
        asignacion.setCodIncidencia(1L);

        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), COD_SEQ);

        Throwable error = Assertions.catchThrowable(() -> asignacionesSPBusiness.obtenerAsignacionesIncidencias(asignacion));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0021.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
