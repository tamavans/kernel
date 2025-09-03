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

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowApiExceptionWhenAbonadoIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowApiExceptionWhenAbonadoIdIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        abonado.setAbonado(new AbonadosCCDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowApiExceptionWhenAbonadoFecDesdeIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final AbonadosCCDTO ab = new AbonadosCCDTO();
        ab.setId(1L);
        abonado.setAbonado(ab);

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO_FEC_DESDE);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void descuentosPorFechasThrowBusinessException() throws BusinessException, ApiException {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final AbonadosCCDTO ab = new AbonadosCCDTO();
        ab.setId(1L);
        ab.setFecDesde(new Date(1L));
        abonado.setAbonado(ab);

        when(abonadosDescTarifCCBusiness.descuentosPorFechas(abonado)).thenThrow(new SQLException());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.descuentosPorFechas(abonado));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class).hasMessage(BusinessErrorCode.ERROR_INTERNO.getCode());
    }

    @Test
    public void obtenerDescuentosAbonadoThrowApiExceptionWhenDtoIsNull() {
        final AbonadosDescTarifCCDTO abonado = null;

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_GENERIC.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void obtenerDescuentosAbonadoThrowApiExceptionWhenAbonadoIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerDescuentosAbonadoThrowApiExceptionWhenAbonadoIdIsNull() {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        abonado.setAbonado(new AbonadosCCDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void obtenerDescuentosAbonadoThrowBusinessException() throws BusinessException, ApiException {
        final AbonadosDescTarifCCDTO abonado = new AbonadosDescTarifCCDTO();
        final AbonadosCCDTO ab = new AbonadosCCDTO();
        ab.setId(1L);
        ab.setFecDesde(new Date(1L));
        abonado.setAbonado(ab);

        when(abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado)).thenThrow(new SQLException());

        Throwable error = Assertions.catchThrowable(() -> abonadosDescTarifCCBusiness.obtenerDescuentosAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class).hasMessage(BusinessErrorCode.ERROR_INTERNO.getCode());
    }
}
