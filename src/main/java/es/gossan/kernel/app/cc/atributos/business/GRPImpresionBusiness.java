package es.gossan.kernel.app.cc.atributos.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.cc.atributos.mapper.GRPImpresionMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GRPImpresionBusiness extends AdapterBasicBusiness<GRPImpresionDTO, GRPImpresionMapper> implements IGRPImpresionBusiness {

    private static final long serialVersionUID = -2661092215254943533L;

    @Override
    @Autowired(required = true)
    public void setDao(GRPImpresionMapper grpImpresionMapper) {
        super.setDao(grpImpresionMapper);
    }

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(GRPImpresionDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateGRPImpresion(dto);
    }

    @Override
    protected void beforeModify(GRPImpresionDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateGRPImpresion(dto);
    }

    private void validateGRPImpresion(GRPImpresionDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GRP_IMPRESION_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GRP_IMPRESION_VAL_DEFULT));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GRP_IMPRESION_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

}
