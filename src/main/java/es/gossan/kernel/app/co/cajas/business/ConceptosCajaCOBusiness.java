package es.gossan.kernel.app.co.cajas.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cajas.ConceptosCajaCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.co.cajas.mapper.ConceptosCajaCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ConceptosCajaCOBusiness extends AdapterBasicBusiness<ConceptosCajaCODTO, ConceptosCajaCOMapper> implements IConceptosCajaCOBusiness {

    private static final long serialVersionUID = 1246175708484609203L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ConceptosCajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CONCEPTOS_CAJA_CO_VALIDA_NOMBRE));
        }
    }

    @Override
    protected void beforeModify(ConceptosCajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CONCEPTOS_CAJA_CO_VALIDA_NOMBRE));
        }
    }

    @Override
    protected void beforeDelete(ConceptosCajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        Long uso = null;
        if (dto.getId().longValue() == 1 || dto.getId().longValue() == 2) {
            uso = 1l;
        } else {
            try {
                uso = getDao().conceptoEnUso(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
        if (uso != null && uso.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CONCEPTOS_CAJA_CO_VALIDA_ELIMINAR_CONCEPTO,
                    StringUtils.isBlank(dto.getName()) ? dto.getName() : ""));
        }
    }
}