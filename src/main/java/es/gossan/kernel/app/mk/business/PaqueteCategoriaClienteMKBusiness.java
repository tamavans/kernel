package es.gossan.kernel.app.mk.business;

import java.sql.SQLException;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteCategoriaClienteMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.mk.mapper.PaqueteCategoriaClienteMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteCategoriaClienteMKBusiness extends AdapterBasicBusiness<PaqueteCategoriaClienteMKDTO, PaqueteCategoriaClienteMKMapper>
        implements IPaqueteCategoriaClienteMKBusiness {

    private static final long serialVersionUID = 80719919103883146L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PaqueteCategoriaClienteMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validate(dto);
        try {
            Long count = getDao().exists(dto);
            if (count != null && count > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_CAT_CLIENTE_VAL_EXISTS));
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeModify(PaqueteCategoriaClienteMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validate(dto);
    }

    private void validate(PaqueteCategoriaClienteMKDTO dto) throws RuleException {
        if (dto.getCatCliente() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_CAT_CLIENTE_CAT_CLICENTE));
        }
        if (dto.getPaquete() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_CAT_CLIENTE_COD_PAQUETE));
        }
    }
}
