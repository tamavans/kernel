package es.gossan.kernel.app.sp.incidencias.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.PlanIncAsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PlantillaIncidenciaSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.PlantillaIncidenciaSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlantillaIncidenciaSPBusiness extends AdapterBasicBusiness<PlantillaIncidenciaSPDTO, PlantillaIncidenciaSPMapper>
        implements IPlantillaIncidenciaSPBusiness {

    private static final long serialVersionUID = 1101809793911035290L;

    private IPlanIncAsignacionesSPBusiness planIncAsignacionesSPBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void deletePlanIncAsignacion(Long codPlantillaIncidencia) throws RuleException, BusinessException, ApiException {
        List<PlanIncAsignacionesSPDTO> plantillasIncidenciasAsignaciones;

        plantillasIncidenciasAsignaciones = planIncAsignacionesSPBusiness
                .find((PlanIncAsignacionesSPDTO.builder().codPlantillaIncidencia(codPlantillaIncidencia)).build());

        for (PlanIncAsignacionesSPDTO plantillaIncidenciaAsignaciones : plantillasIncidenciasAsignaciones) {
            planIncAsignacionesSPBusiness.delete(plantillaIncidenciaAsignaciones);
        }
    }

    private void createPlanIncAsignacion(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (PlanIncAsignacionesSPDTO asignacion : dto.getAsignaciones()) {

                asignacion.setCodPlantillaIncidencia(dto.getId());

                planIncAsignacionesSPBusiness.create(asignacion);
            }
        }
    }

    @Override
    protected void beforeDelete(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        deletePlanIncAsignacion(dto.getId());
    }

    @Override
    protected void afterCreate(PlantillaIncidenciaSPDTO dto, PlantillaIncidenciaSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        createPlanIncAsignacion(dto);
    }

    @Override
    protected void afterModify(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        deletePlanIncAsignacion(dto.getId());

        createPlanIncAsignacion(dto);
    }

    public final void setPlanIncAsignacionesSPBusiness(IPlanIncAsignacionesSPBusiness planIncAsignacionesSPBusiness) {
        this.planIncAsignacionesSPBusiness = planIncAsignacionesSPBusiness;
    }
}
