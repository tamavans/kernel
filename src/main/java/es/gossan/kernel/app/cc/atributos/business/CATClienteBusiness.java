package es.gossan.kernel.app.cc.atributos.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.kernel.app.cc.atributos.mapper.CATClienteMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CATClienteBusiness extends AdapterBasicBusiness<CATClienteDTO, CATClienteMapper> implements ICATClienteBusiness {

    private static final long serialVersionUID = 1821514253776108282L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CATClienteDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateCATCliente(dto);
    }

    @Override
    protected void beforeModify(CATClienteDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateCATCliente(dto);
    }

    private void validateCATCliente(CATClienteDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_DEFULT));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    @Override
    public CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws BusinessException {
        if (criteria == null || criteria.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }

        try {
            return getDao().obtenerCatCliente(criteria);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws BusinessException {
        if (numFactInterno == null) {
            return null;
        }
        try {
            return getDao().obtenerCatClientePorNumFactInterno(numFactInterno);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}
