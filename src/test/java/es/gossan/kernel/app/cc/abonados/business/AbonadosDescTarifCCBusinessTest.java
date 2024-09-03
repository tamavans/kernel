package es.gossan.kernel.app.cc.abonados.business;

import static org.mockito.Mockito.when;

import java.sql.Date;
import java.sql.SQLException;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.ErrorManagement;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class AbonadosDescTarifCCBusinessTest {
    @InjectMocks
    private AbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness;

    @Mock
    private AbonadosDescTarifCCMapper abonadosDescTarifCCDAO;

    private static final String ABONADO = "abonado";
    private static final String ABONADO_ID = "abonado.id";
    private static final String ABONADO_FEC_DESDE = "abonado.fecDesde";

    @Test
    public void descuentosPorFechasThrowApiExceptionWhenDtoIsNull() {
        final AbonadosDescTarifCCDTO abonado = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowApiExceptionWhenAbonadoIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO);

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0001.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowApiExceptionWhenAbonadoIdIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        abonado.setAbonado(new AbonadosCCDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO_ID);

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0001.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowApiExceptionWhenAbonadoFecDesdeIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final AbonadosCCDTO ab = new AbonadosCCDTO();
        ab.setId(1L);
        abonado.setAbonado(ab);
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO_FEC_DESDE);

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0001.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowBusinessException() throws BusinessException, ApiException {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final AbonadosCCDTO ab = new AbonadosCCDTO();
        ab.setId(1L);
        ab.setFecDesde(new Date(1L));
        abonado.setAbonado(ab);
        final String expectedMessage = BusinessErrorCode.ERROR_INTERNO.getCode();
        when(abonadosDescTarifCCBusiness.descuentosPorFechas(abonado)).thenThrow(new SQLException());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class).hasMessage(expectedMessage);
    }

    @Test
    public void obtenerDescuentosAbonadoThrowApiExceptionWhenDtoIsNull() {
        final AbonadosDescTarifCCDTO abonado = null;
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0001.getDescription());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0000.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDescuentosAbonadoThrowApiExceptionWhenAbonadoIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO);

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0001.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerDescuentosAbonadoThrowApiExceptionWhenAbonadoIdIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        abonado.setAbonado(new AbonadosCCDTO());
        final String expectedMessage = ErrorManagement.exceptionMessage(GenericErrorEnum.ERROR_0002.getDescription(), ABONADO_ID);

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(expectedMessage);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_0001.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerDescuentosAbonadoThrowBusinessException() throws BusinessException, ApiException {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final AbonadosCCDTO ab = new AbonadosCCDTO();
        ab.setId(1L);
        ab.setFecDesde(new Date(1L));
        abonado.setAbonado(ab);
        final String expectedMessage = BusinessErrorCode.ERROR_INTERNO.getCode();
        when(abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado)).thenThrow(new SQLException());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class).hasMessage(expectedMessage);
    }
}
