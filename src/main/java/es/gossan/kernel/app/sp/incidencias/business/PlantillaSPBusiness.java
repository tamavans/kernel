package es.gossan.kernel.app.sp.incidencias.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.PlantillaIncidenciaSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PlantillaSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.PlantillaSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlantillaSPBusiness extends AdapterBasicBusiness<PlantillaSPDTO, PlantillaSPMapper> implements IPlantillaSPBusiness {

    private static final long serialVersionUID = 3224806192654213789L;

    private IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        List<PlantillaIncidenciaSPDTO> plantillasIncidencias;

        plantillasIncidencias = plantillaIncidenciaSPBusiness.find(PlantillaIncidenciaSPDTO.builder().plantilla(dto).build());

        for (PlantillaIncidenciaSPDTO plantillaIncidencia : plantillasIncidencias) {
            plantillaIncidenciaSPBusiness.delete(plantillaIncidencia);
        }
    }

    @Override
    protected void afterCreate(PlantillaSPDTO dto, PlantillaSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        // Guardo las incidencias
        if (dto.getIncidencias() != null && !dto.getIncidencias().isEmpty()) {
            for (PlantillaIncidenciaSPDTO plantillaIncidencia : dto.getIncidencias()) {

                plantillaIncidencia.setPlantilla(dto);

                plantillaIncidenciaSPBusiness.create(plantillaIncidencia);
            }
        }
    }

    @Override
    protected void afterModify(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        // Actualizo las incidencia
        if (dto.getIncidencias() != null && !dto.getIncidencias().isEmpty()) {
            for (PlantillaIncidenciaSPDTO plantillaIncidencia : dto.getIncidencias()) {

                plantillaIncidencia.setPlantilla(dto);

                if (plantillaIncidencia.getId() != null) {
                    plantillaIncidenciaSPBusiness.modify(plantillaIncidencia);
                } else {
                    plantillaIncidenciaSPBusiness.create(plantillaIncidencia);
                }
            }
        }
    }

    @Override
    protected void beforeCreate(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
    }

    @Override
    protected void beforeModify(PlantillaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
    }

    public final void setPlantillaIncidenciaSPBusiness(IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness) {
        this.plantillaIncidenciaSPBusiness = plantillaIncidenciaSPBusiness;
    }
}
