package es.gossan.kernel.app.cl.business;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.callcenter.AccionCLDTO;
import es.gossan.common.dto.app.cc.callcenter.PantallaCLDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cl.mapper.PantallaCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PantallaCLBusiness extends AdapterBasicBusiness<PantallaCLDTO, PantallaCLMapper> implements IPantallaCLBusiness {

    private static final long serialVersionUID = -2090147131110000242L;

    private IAccionCLBusiness accionCLBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PantallaCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_FELIX_NOCONF));
        }

        if (StringUtils.isBlank(dto.getUrl())) {
            dto.setIndURLAlea(null);
            dto.setSiguientePantallaCLDTO(null);
        } else {
            dto.setAcciones(null);
            if (dto.getSiguientePantallaCLDTO() != null && dto.getSiguientePantallaCLDTO().getId() == null) {
                this.create(dto.getSiguientePantallaCLDTO());
            }
        }
    }

    @Override
    protected void afterCreate(PantallaCLDTO dto, PantallaCLDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        if (dto.getAcciones() != null) {
            for (AccionCLDTO accion : dto.getAcciones()) {
                accion.setPantallaCLDTO(dto);
                if (accion.getSiguientePantalla() != null && accion.getSiguientePantalla().getId() == null
                        && !StringUtils.isBlank(accion.getTxtNombre())) {
                    accion.getSiguientePantalla().setCodAsistente(dto.getCodAsistente());
                    create(accion.getSiguientePantalla());
                }
                accionCLBusiness.create(accion);
            }
        }
    }

    @Override
    protected void beforeModify(PantallaCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getTxtNombre())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_FELIX_NOCONF));
        }

        // tratamos el cambio a url / acciones
        List<AccionCLDTO> list = accionCLBusiness.find(new AccionCLDTO(dto));
        if (!StringUtils.isBlank(dto.getUrl())) {
            // tenía acciones,las borramos.
            if (list != null && !list.isEmpty()) {
                for (AccionCLDTO a : list) {
                    accionCLBusiness.delete(a);
                }
            }
            if (dto.getSiguientePantallaCLDTO() != null && dto.getSiguientePantallaCLDTO().getId() == null) {
                this.create(dto.getSiguientePantallaCLDTO());
            }
        } else {
            dto.setUrl(null);
            dto.setIndURLAlea(null);
            dto.setSiguientePantallaCLDTO(null);

            Map<Long, AccionCLDTO> mapList = UtilsEnum.instance.list2Map(list);
            if (dto.getAcciones() != null) {
                for (AccionCLDTO a : dto.getAcciones()) {
                    if (a.getSiguientePantalla() != null && a.getSiguientePantalla().getId() == null) {
                        a.getSiguientePantalla().setCodAsistente(dto.getCodAsistente());
                        create(a.getSiguientePantalla());
                    }
                    if (mapList.containsKey(a.getId())) {
                        mapList.remove(a.getId());
                        accionCLBusiness.modify(a);
                    } else {
                        accionCLBusiness.create(a);
                    }
                }
            }

            for (AccionCLDTO ele : mapList.values()) {
                accionCLBusiness.delete(ele);
            }
        }
    }

    @Override
    protected void beforeDelete(PantallaCLDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            // actualizar a null pantallas que llame a esta pantalla
            getDao().updateToDelPantallas(dto);
            // actualizar a null acciones q llamen a esta pantalla
            getDao().updateToDelAcciones(dto);
            // actualizar a null asistente que llame a esta pantalla
            getDao().updateToDelAsistente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        List<AccionCLDTO> list = accionCLBusiness.find(new AccionCLDTO(dto));
        if (list != null && !list.isEmpty()) {
            for (AccionCLDTO ele : list) {
                accionCLBusiness.delete(ele);
            }
        }
    }

    @Override
    public void deleteAll(Long codAsistente) throws RuleException, BusinessException, ApiException {

        List<PantallaCLDTO> pantallas;

        pantallas = this.find(PantallaCLDTO.builder().codAsistente(codAsistente).build());

        for (PantallaCLDTO pantalla : pantallas) {
            delete(pantalla);
        }
    }

    public final void setAccionCLBusiness(IAccionCLBusiness accionCLBusiness) {
        this.accionCLBusiness = accionCLBusiness;
    }
}