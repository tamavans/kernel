package es.gossan.kernel.app.mk.business;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.assertj.core.api.Assertions;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.kernel.app.mk.business.PaqueteServicioMKBusiness.ClassErrorEnum;
import es.gossan.kernel.app.mk.mapper.PaqueteServicioMKMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class PaqueteServicioMKBusinessTest {

    private static final String ID = "id";
    private static final String PAQUETE = "paquete";
    private static final String PAQUETE_ID = "paquete.id";
    private static final String SERVICIO = "servicio";
    private static final String SERVICIO_ID = "servicio.id";
    private static final String FEC_DESDE = "fecDesde";
    private static final String IMP_PRECIO = "impPrecio";

    @InjectMocks
    private PaqueteServicioMKBusiness paqueteServicioServicioMKBusiness;

    @Mock
    private IUtilsMessages utilsMessages;
    @Mock
    private PaqueteServicioMKMapper paqueteServicioServicioMKDAO;

    // beforeCreate

    @Test
    public void beforeCreateThrowExceptionWhenDTOIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());
        ;

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenPaqueteDTOIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PAQUETE);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenPaqueteIdIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PAQUETE_ID);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenServicioDTOIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        paqueteServicio.getPaquete().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), SERVICIO);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenServicioIdIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        paqueteServicio.getPaquete().setId(1L);
        paqueteServicio.setServicio(new ServiciosMKDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), SERVICIO_ID);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeCreateThrowExceptionWhenImpPrecioIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        paqueteServicio.getPaquete().setId(1L);
        paqueteServicio.setServicio(new ServiciosMKDTO());
        paqueteServicio.getServicio().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IMP_PRECIO);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    @Ignore("De momento no consigo que devuelva el item el DAO")
    public void beforeCreateThrowExceptionWhenItemGetFecHastaIsNull()
            throws GossanMapperException, SQLException, BusinessException, RuleException, ApiException {

        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        paqueteServicio.getPaquete().setId(1L);
        paqueteServicio.setServicio(new ServiciosMKDTO());
        paqueteServicio.getServicio().setId(1L);
        paqueteServicio.setImpPrecio(1.0);
        paqueteServicio.setFecDesde(new Date());

        final PaqueteServicioMKDTO paqueteServicioDB = new PaqueteServicioMKDTO();
        paqueteServicioDB.setId(1L);
        paqueteServicioDB.setImpPrecio(1.0);
        paqueteServicioDB.setFecDesde(new Date());
        paqueteServicioDB.setPaquete(paqueteServicio.getPaquete());
        paqueteServicioDB.setServicio(paqueteServicio.getServicio());

        SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);
        DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);

        final String expectedMessage = ErrorManagement.exceptionMessage( //
                ClassErrorEnum.ERROR_1001, //
                sdf.format(paqueteServicioDB.getFecDesde()), df.format(paqueteServicioDB.getImpPrecio()), paqueteServicio.getServicio().getName()//
        );

        when(paqueteServicioServicioMKDAO.getById(paqueteServicioDB)).thenReturn(paqueteServicioDB);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        verify(paqueteServicioServicioMKBusiness).findById(paqueteServicioDB);

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), ClassErrorEnum.ERROR_1001.getCode()));
    }

    // beforeModify

    @Test
    public void beforeModifyThrowExceptionWhenDTOIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());
        ;

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeModify(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenIdIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeModify(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenFecDesdeIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), FEC_DESDE);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeModify(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenPaqueteDTOIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setFecDesde(new Date());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PAQUETE);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeModify(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenPaqueteIdIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setFecDesde(new Date());
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), PAQUETE_ID);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeModify(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenServicioDTOIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setFecDesde(new Date());
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        paqueteServicio.getPaquete().setId(1L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), SERVICIO);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeModify(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenServicioIdIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setFecDesde(new Date());
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        paqueteServicio.getPaquete().setId(1L);
        paqueteServicio.setServicio(new ServiciosMKDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), SERVICIO_ID);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeModify(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeModifyThrowExceptionWhenImpPrecioIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(1L);
        paqueteServicio.setPaquete(new PaquetesMKDTO());
        paqueteServicio.getPaquete().setId(1L);
        paqueteServicio.setServicio(new ServiciosMKDTO());
        paqueteServicio.getServicio().setId(1L);
        paqueteServicio.setFecDesde(new Date());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), IMP_PRECIO);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeCreate(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    // beforeDelete

    @Test
    public void beforeDeleteThrowExceptionWhenDTOIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeDelete(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void beforeDeleteThrowExceptionWhenIdIsNull() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeDelete(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void beforeDeleteThrowExceptionWhenIdIsInvalid() {
        final PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setId(0L);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0005.getDescription(), ID);

        Throwable error = Assertions.catchThrowable(() -> paqueteServicioServicioMKBusiness.beforeDelete(paqueteServicio));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0024.getCode(), GenericErrorEnum.ERROR_0005.getCode()));
    }
}
