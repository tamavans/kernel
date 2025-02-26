package es.gossan.kernel.app.sp.incidencias.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAtributosSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasAtributosSPBusiness extends AdapterBasicBusiness<IncidenciasAtributosSPDTO, IncidenciasAtributosSPMapper>
        implements IIncidenciasAtributosSPBusiness {

    private static final long serialVersionUID = -4840871478859504522L;

    private IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IncidenciasAtributosSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null || dto.getAtributo() == null
                || dto.getAtributo().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        IncidenciasAtributosMastSPDTO atributo = incidenciasAtributosMastSPBusiness.findById(dto.getAtributo());
        if (atributo == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        if (atributo.isBindObligatorio() && StringUtils.isBlank(dto.getTxtValor()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_ATRIBUTO, atributo.getName()));

    }

    @Override
    public List<IncidenciasAtributosSPDTO> obtenerAtributosIncidenciasParteTrabajo(IncidenciasAtributosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parámetro");
        }
        try {
            return getDao().obtenerAtributosIncidenciasParteTrabajo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeModify(IncidenciasAtributosSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado el dto de entrada - dao: IncidenciasAtributos");
        }
    }

    public void setIncidenciasAtributosMastSPBusiness(IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness) {
        this.incidenciasAtributosMastSPBusiness = incidenciasAtributosMastSPBusiness;
    }

}