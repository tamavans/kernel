package es.gossan.kernel.app.cc.abonados.business;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoGolixCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoGolixCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoGolixCCBusiness extends AdapterBasicBusiness<AbonadoGolixCCDTO, AbonadoGolixCCMapper> implements IAbonadoGolixCCBusiness {

    private static final long serialVersionUID = 6667389968555705662L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(AbonadoGolixCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeDelete(dto);
    }

    @Override
    protected void beforeCreate(AbonadoGolixCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        super.beforeCreate(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeModify(AbonadoGolixCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeModify(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeFindById(AbonadoGolixCCDTO dto) throws RuleException, BusinessException, ApiException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeFindById(dto);
    }

    private void validarValues(AbonadoGolixCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getSerialNumber())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_SERIAL_NUMBER));
        }

        if (StringUtils.isBlank(dto.getIdHogar())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_ID_HOGAR));
        }
    }

    private void validarAbonado(AbonadoGolixCCDTO dto) throws BusinessException {
        if (dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha informado el abonado o el id del abonado es nulo");
        }
    }

    @Override
    public void abonadosCCBusinessBeforeCreate(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getCodProvision() != null && dto.getCodProvision() == ProvisionEnum.GOLIX.getValue()) {
            if (dto.getAbonadoGolix() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se ha informado el abonadoGolix");
            }

            dto.getAbonadoGolix().setAbonado(new AbonadosCCDTO(dto.getId()));

            create(dto.getAbonadoGolix());
        }
    }

    @Override
    public void abonadosCCBusinessBeforeModify(AbonadosCCDTO dto, AbonadosCCDTO dtoOld) throws BusinessException, RuleException, ApiException {
        if (dtoOld.getCodProvision() != null && Objects.equals(dtoOld.getCodProvision(), ProvisionEnum.GOLIX.getValue())) {
            abonadosCCBusinessBeforeDelete(dtoOld);
        }

        abonadosCCBusinessBeforeCreate(dto);
    }

    @Override
    public void abonadosCCBusinessAfterFindById(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getCodProvision() != null && Objects.equals(dto.getCodProvision(), ProvisionEnum.GOLIX.getValue())) {
            dto.setAbonadoGolix(new AbonadoGolixCCDTO());
            dto.getAbonadoGolix().setAbonado(new AbonadosCCDTO(dto.getId()));
            dto.setAbonadoGolix(findById(dto.getAbonadoGolix()));
        }
    }

    @Override
    public void abonadosCCBusinessBeforeDelete(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {
        AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO(dto.getId()));
        delete(abonadoGolix);
    }
}
