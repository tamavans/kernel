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
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.kernel.app.sp.data.business.AsignacionesUsuariosSPBusiness.ClassErrorEnum;
import es.gossan.kernel.app.sp.data.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class AsignacionesUsuariosSPBusinessTest {

    @InjectMocks
    private AsignacionesUsuariosSPBusiness asignacionUsuarioesUsuariosSPBusiness;

    @Mock
    AsignacionesUsuariosSPMapper asignacionUsuarioesSPMapper;

    private static final String ASIGNACION = "asignacion";
    private static final String ASIGNACION_ID = "asignacion.id";
    private static final String USUARIO = "usuario";

    // Create

    @Test
    public void beforeCreateThrowApiExceptionWhenDtoIsNull() {
        final AsignacionesUsuariosSPDTO asignacionUsuario = null;

        Throwable error = Assertions.catchThrowable(() -> asignacionUsuarioesUsuariosSPBusiness.beforeCreate(asignacionUsuario));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenAsignacionIsNull() {
        final AsignacionesUsuariosSPDTO asignacionUsuario = new AsignacionesUsuariosSPDTO();

        Throwable error = Assertions.catchThrowable(() -> asignacionUsuarioesUsuariosSPBusiness.beforeCreate(asignacionUsuario));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ASIGNACION);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenAsignacionIdIsNull() {
        final AsignacionesUsuariosSPDTO asignacionUsuario = new AsignacionesUsuariosSPDTO();
        asignacionUsuario.setAsignacion(new AsignacionesSPDTO());

        Throwable error = Assertions.catchThrowable(() -> asignacionUsuarioesUsuariosSPBusiness.beforeCreate(asignacionUsuario));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ASIGNACION_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenUsuarioIsNull() {
        final AsignacionesUsuariosSPDTO asignacionUsuario = new AsignacionesUsuariosSPDTO();
        asignacionUsuario.setAsignacion(new AsignacionesSPDTO(1L));

        Throwable error = Assertions.catchThrowable(() -> asignacionUsuarioesUsuariosSPBusiness.beforeCreate(asignacionUsuario));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(USUARIO);

        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowApiExceptionWhenAssignationExists() throws GossanMapperException, SQLException {
        final AsignacionesUsuariosSPDTO asignacionUsuario = new AsignacionesUsuariosSPDTO();
        asignacionUsuario.setAsignacion(new AsignacionesSPDTO(1L));
        asignacionUsuario.setUsuario(USUARIO);

        when(asignacionUsuarioesSPMapper.exists(any(AsignacionesUsuariosSPDTO.class))).thenReturn(1);

        Throwable error = Assertions.catchThrowable(() -> asignacionUsuarioesUsuariosSPBusiness.beforeCreate(asignacionUsuario));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(ClassErrorEnum.ERROR_1001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    // Delete

    @Test
    public void beforeDeleteThrowApiExceptionWhenDtoIsNull() {
        final AsignacionesUsuariosSPDTO asignacionUsuario = null;

        Throwable error = Assertions.catchThrowable(() -> asignacionUsuarioesUsuariosSPBusiness.beforeDelete(asignacionUsuario));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }
}
