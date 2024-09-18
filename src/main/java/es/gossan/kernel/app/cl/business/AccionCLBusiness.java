package es.gossan.kernel.app.cl.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.AccionAsignacionesCLDTO;
import es.gossan.common.dto.app.cc.callcenter.AccionCLDTO;
import es.gossan.kernel.app.cl.mapper.AccionCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AccionCLBusiness extends AdapterBasicBusiness<AccionCLDTO, AccionCLMapper> implements IAccionCLBusiness {

    private static final long serialVersionUID = 5712482691017051551L;

    private IAccionAsignacionesCLBusiness accionAsignacionesCLBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(AccionCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        try {
            dto = doFindById(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        /*
         * Elimino las asignaciones asociadas al asistente
         */
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AccionAsignacionesCLDTO item : dto.getAsignaciones()) {
                accionAsignacionesCLBusiness.delete(item);
            }
        }
    }

    private void tratarAsignaciones(AccionCLDTO dto) throws BusinessException, RuleException, ApiException {
        List<AccionAsignacionesCLDTO> listAccionAsignacionesCLDTO;

        // Busco las asignaciones del asistente
        listAccionAsignacionesCLDTO = accionAsignacionesCLBusiness.find(new AccionAsignacionesCLDTO(dto.getId(), null));

        // Elimino las asignaciones del asistente
        for (AccionAsignacionesCLDTO item : listAccionAsignacionesCLDTO) {
            accionAsignacionesCLBusiness.delete(item);
        }

        // Creo las nuevas asignaciones
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AccionAsignacionesCLDTO item : dto.getAsignaciones()) {

                item.setCodAccion(dto.getId());

                accionAsignacionesCLBusiness.create(item);
            }
        }
    }

    @Override
    protected void afterCreate(AccionCLDTO dto, AccionCLDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        this.tratarAsignaciones(dto);
    }

    @Override
    protected void afterModify(AccionCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        this.tratarAsignaciones(dto);
    }

    public final void setAccionAsignacionesCLBusiness(IAccionAsignacionesCLBusiness accionAsignacionesCLBusiness) {
        this.accionAsignacionesCLBusiness = accionAsignacionesCLBusiness;
    }
}
