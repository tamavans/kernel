package es.gossan.kernel.app.cc.abonados.business;

import java.util.Calendar;
import java.util.Date;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@RunWith(MockitoJUnitRunner.class)
public class AbonadosCCBusinessTest {
    @InjectMocks
    private AbonadosCCBusiness abonadosCCBusiness;

    @Mock
    private IUtilsMessages utilsMessages;

    private static final String ID = "id";
    private static final String FEC_BAJA = "fecBaja";
    private static final String ABONADO_OBS = "abonadoObs";
    private static final String ABONADO_OBS_FEC_OPERACION = "abonadoObs.fecOperacion";
    private static final String ABONADO_OBS_MOTIVO = "abonadoObs.motivo";
    private static final String ABONADO_OBS_MOTIVO_ID = "abonadoObs.motivo.id";

    @Test
    public void rehabilitarAbonadoDtoObligatorio() {
        final AbonadosCCDTO abonado = null;

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(error).isInstanceOf(ApiException.class).hasMessage(GenericErrorEnum.ERROR_0001.getMessage());
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0001.getCode()));
    }

    @Test
    public void rehabilitarAbonadoId() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO();

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsFecBaja() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(FEC_BAJA);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObs() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);
        abonado.setFecBaja(new Date());

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO_OBS);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsFecOperacion() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.setFecBaja(new Date());

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO_OBS_FEC_OPERACION);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsMotivo() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.setFecBaja(new Date());
        abonado.getAbonadoObs().setFecOperacion(Calendar.getInstance().getTime());

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO_OBS_MOTIVO);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }

    @Test
    public void rehabilitarAbonadoAbonadoObsMotivoId() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO(1l);

        abonado.setAbonadoObs(new AbonadoObsCCDTO());
        abonado.setFecBaja(new Date());
        abonado.getAbonadoObs().setFecOperacion(Calendar.getInstance().getTime());
        abonado.getAbonadoObs().setMotivo(new MotivosOperGEDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadosCCBusiness.rehabilitarAbonado(abonado));

        Assertions.assertThat(((ApiException) error).getMessage()).isEqualTo(GenericErrorEnum.ERROR_0002.getMessage());
        Assertions.assertThat(((ApiException) error).getMessageArgs()[0]).isEqualTo(ABONADO_OBS_MOTIVO_ID);
        Assertions.assertThat(((ApiException) error).getCode())
                .isEqualTo(String.format("%s%s", ClassIdEnum.CLASS_ABONADOS_CC_BUSINESS.getCode(), GenericErrorEnum.ERROR_0002.getCode()));
    }
}
