package es.gossan.kernel.app.cc.abonados.business;

import static org.mockito.BDDMockito.given;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.cc.abonados.AbonadoGolixCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RunWith(MockitoJUnitRunner.class)
public class AbonadoGolixCCBusinessTest {
    @InjectMocks
    private AbonadoGolixCCBusiness abonadoGolixCCBusiness;

    @Mock
    protected IUtilsMessages utilsMessages;

    @Test
    public void abonadosCCBusinessBeforeCreate_Error_AbonadoGolix_No_Informado() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setCodProvision(ProvisionEnum.GOLIX.getValue());

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.abonadosCCBusinessBeforeCreate(abonado));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class).hasCause(new Exception("No se ha informado el abonadoGolix"));
    }

    @Test
    public void abonadosCCBusinessBeforeModify_Error_AbonadoGolix_No_Informado() {
        final AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setCodProvision(ProvisionEnum.GOLIX.getValue());

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.abonadosCCBusinessBeforeCreate(abonado));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class).hasCause(new Exception("No se ha informado el abonadoGolix"));
    }

    @Test
    public void beforeDelete_Abonado_Null() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeDelete(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeCreate_Abonado_Null() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeCreate(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeModify_Abonado_Null() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeModify(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeFindById_Abonado_Null() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeFindById(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeDelete_Abonado_No_Informado() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeDelete(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeCreate_Abonado_No_Informado() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeCreate(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeModify_Abonado_No_Informado() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeModify(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeFindById_Abonado_No_Informado() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO());

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeFindById(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(BusinessException.class)
                .hasCause(new Exception("No se ha informado el abonado o el id del abonado es nulo"));
    }

    @Test
    public void beforeCreate_SerialNumber_Obligatorio() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO(1l));

        final String expectedMessage = "es.gossan.gosbilling.cc.abonado.edit.provision.golix.validation.serialNumber";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_SERIAL_NUMBER)).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeCreate(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }

    @Test
    public void beforeModify_SerialNumber_Obligatorio() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO(1l));

        final String expectedMessage = "es.gossan.gosbilling.cc.abonado.edit.provision.golix.validation.serialNumber";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_SERIAL_NUMBER)).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeModify(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }

    @Test
    public void beforeCreate_IdHogar_Obligatorio() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO(1l));
        abonadoGolix.setSerialNumber("1");

        final String expectedMessage = "es.gossan.gosbilling.cc.abonado.edit.provision.golix.validation.idHogar";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_ID_HOGAR)).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeCreate(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }

    @Test
    public void beforeModify_IdHogar_Obligatorio() {
        final AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO(1l));
        abonadoGolix.setSerialNumber("1");

        final String expectedMessage = "es.gossan.gosbilling.cc.abonado.edit.provision.golix.validation.idHogar";

        given(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_ID_HOGAR)).willReturn(expectedMessage);

        Throwable error = Assertions.catchThrowable(() -> abonadoGolixCCBusiness.beforeModify(abonadoGolix));

        Assertions.assertThat(error).isInstanceOf(RuleException.class).hasMessage(expectedMessage);
    }
}
