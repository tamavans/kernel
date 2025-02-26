package es.gossan.kernel.app.cl.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cl.mapper.BlackListCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BlackListCLBusiness extends AdapterBasicBusiness<BlackListCLDTO, BlackListCLMapper> implements IBlackListCLBusiness {

    private static final long serialVersionUID = -8127905305134378509L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private boolean identificacionFiscalUnica(BlackListCLDTO dto) throws BusinessException {
        try {
            return !getDao().identificacionFiscalUnica(dto).isEmpty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void validatedBefore(BlackListCLDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BLACK_LIST_OBLIGATORIO_NOMBRE));
        }

        if (StringUtils.isBlank(dto.getTxtIdentificadorFiscal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BLACK_LIST_OBLIGATORIO_IDENTIFICACION_FISCAL));
        }

        dto.setTxtIdentificadorFiscal(StringUtils.trim(dto.getTxtIdentificadorFiscal()));

        if (identificacionFiscalUnica(dto)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BLACK_LIST_IDENTIFICACION_FISCAL_DUPLICADA));
        }
    }

    @Override
    protected void beforeCreate(BlackListCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validatedBefore(dto);
    }

    @Override
    protected void beforeModify(BlackListCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validatedBefore(dto);
    }

    public List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().findOR(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}