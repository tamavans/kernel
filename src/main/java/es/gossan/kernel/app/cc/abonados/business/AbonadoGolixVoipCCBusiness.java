package es.gossan.kernel.app.cc.abonados.business;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoGolixVoipCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoGolixVoipCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoGolixVoipCCBusiness extends AdapterBasicBusiness<AbonadoGolixVoipCCDTO, AbonadoGolixVoipCCMapper>
        implements IAbonadoGolixVoipCCBusiness {

    protected IUtilsMessages utilsMessages;

    private static final long serialVersionUID = 6667389968555705662L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeDelete(dto);
    }

    @Override
    protected void beforeCreate(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        super.beforeCreate(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeModify(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeModify(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeFindById(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeFindById(dto);
    }

    private void validarValues(AbonadoGolixVoipCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getDialContext())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VOIP_VALIDATION_DIAL_CONTEXT));
        }
    }

    private void validarAbonado(AbonadoGolixVoipCCDTO dto) throws BusinessException {
        if (dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha informado el abonado o el id del abonado es nulo");
        }
    }

    @Override
    public void abonadosCCBusinessBeforeCreate(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getCodProvision() != null && Objects.equals(dto.getCodProvision(), ProvisionEnum.GOLIX_VOIP.getValue())) {
            if (dto.getAbonadoGolixVoip() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha informado el abonadoGolixVoip");
            }

            dto.getAbonadoGolixVoip().setAbonado(new AbonadosCCDTO(dto.getId()));

            create(dto.getAbonadoGolixVoip());
        }
    }

    @Override
    public void abonadosCCBusinessBeforeModify(AbonadosCCDTO dto, AbonadosCCDTO dtoOld) throws BusinessException, RuleException, ApiException {
        if (dtoOld.getCodProvision() != null && Objects.equals(dtoOld.getCodProvision(), ProvisionEnum.GOLIX_VOIP.getValue())) {
            abonadosCCBusinessBeforeDelete(dtoOld);
        }

        abonadosCCBusinessBeforeCreate(dto);
    }

    @Override
    public void abonadosCCBusinessAfterFindById(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getCodProvision() != null && Objects.equals(dto.getCodProvision(), ProvisionEnum.GOLIX_VOIP.getValue())) {
            dto.setAbonadoGolixVoip(new AbonadoGolixVoipCCDTO());
            dto.getAbonadoGolixVoip().setAbonado(new AbonadosCCDTO(dto.getId()));
            dto.setAbonadoGolixVoip(findById(dto.getAbonadoGolixVoip()));
        }
    }

    @Override
    public void abonadosCCBusinessBeforeDelete(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        AbonadoGolixVoipCCDTO abonadoGolixVoip = new AbonadoGolixVoipCCDTO();
        abonadoGolixVoip.setAbonado(new AbonadosCCDTO(dto.getId()));
        delete(abonadoGolixVoip);
    }
}
