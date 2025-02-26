package es.gossan.kernel.app.sp.incidencias.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAtributosMastSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasAtributosMastSPBusiness extends AdapterBasicBusiness<IncidenciasAtributosMastSPDTO, IncidenciasAtributosMastSPMapper>
        implements IIncidenciasAtributosMastSPBusiness {

    private static final long serialVersionUID = 9200237466547199710L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IncidenciasAtributosMastSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    @Override
    protected void beforeModify(IncidenciasAtributosMastSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    private void validarDTO(IncidenciasAtributosMastSPDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.INCIDENCIAS_ATRIBUTOS_EMPTY_NAME));
        }
    }
}