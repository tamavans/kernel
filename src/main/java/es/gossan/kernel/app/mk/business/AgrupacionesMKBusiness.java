package es.gossan.kernel.app.mk.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.mk.mapper.AgrupacionesMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AgrupacionesMKBusiness extends AdapterBasicBusiness<AgrupacionesMKDTO, AgrupacionesMKMapper> implements IAgrupacionesMKBusiness {

    private static final long serialVersionUID = 2120258194935095899L;

    private IAgrupacionesDescuentosMKBusiness agrupacionesDescuentosMKBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AgrupacionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_AGRUPACION_NAME_OBL));
        }

        if (StringUtils.isBlank(dto.getIndTipoRef())) {
            dto.setIndTipoRef("S");
        }
    }

    @Override
    public List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException {
        List<AgrupacionesMKDTO> res = null;

        if (dto != null && dto.getPaquete() != null && dto.getPaquete().getId() != null) {
            try {
                res = getDao().obtenerAgrupacionesPaquete(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se han informado los parametros obligatorios");
        }
        return res;
    }

    @Override
    public List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        List<AgrupacionesMKDTO> list = null;
        try {
            list = getDao().obtenerOfertas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return list;
    }

    @Override
    public Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(AgrupacionesMKDTO dto) throws RuleException, BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
            }

            // Almacenamos para cada sercicio los cuadrantes de descuentos asociados en la agrupación
            Map<Long, List<CuadrantesDescuentoMKDTO>> cuadrantesDescuentosPorServicios = new HashMap<>();

            List<AgrupacionesMKDTO> agrupacionesList = getDao().obtenerOfertas(dto);

            if (agrupacionesList != null) {

                for (AgrupacionesMKDTO agrupacionLoop : agrupacionesList) {

                    for (AgrupacionesDescuentosMKDTO agrupacionDescuentoLoop : agrupacionLoop.getDescuentos()) {

                        if (agrupacionDescuentoLoop.getCuadrante() != null && agrupacionDescuentoLoop.getCuadrante().getServicio() != null
                                && agrupacionDescuentoLoop.getCuadrante().getServicio().getId() != null) {

                            if (cuadrantesDescuentosPorServicios.containsKey(agrupacionDescuentoLoop.getCuadrante().getServicio().getId())) {
                                cuadrantesDescuentosPorServicios.get(agrupacionDescuentoLoop.getCuadrante().getServicio().getId())
                                        .add(agrupacionDescuentoLoop.getCuadrante());
                            } else {
                                cuadrantesDescuentosPorServicios.put(agrupacionDescuentoLoop.getCuadrante().getServicio().getId(),
                                        new ArrayList<>(Arrays.asList(agrupacionDescuentoLoop.getCuadrante())));
                            }
                        }
                    }
                }
            }

            return cuadrantesDescuentosPorServicios;
        } catch (SQLException | GossanMapperException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void afterCreate(AgrupacionesMKDTO dto, AgrupacionesMKDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        try {
            if (dto.getDescuentos() == null || !dto.getDescuentos().isEmpty()) {
                for (AgrupacionesDescuentosMKDTO item : dto.getDescuentos()) {
                    if (item.getCodSec() == null) {
                        item.setAgrupacion(dto);
                        agrupacionesDescuentosMKBusiness.create(item);
                    }
                }
            }
        } catch (BusinessException be) {
            dto.setId(null);
            throw be;
        } catch (RuleException re) {
            dto.setId(null);
            throw re;
        }
    }

    /**
     * Modifica la agrupación y actualiza las vinculaciones con los cuadrantes.
     * 
     * @param dto
     * @param eliminar
     * @throws ApiException
     */
    @Override
    public void aplicarModificaciones(AgrupacionesMKDTO dto, List<AgrupacionesDescuentosMKDTO> eliminar)
            throws BusinessException, RuleException, ApiException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        if (StringUtils.isBlank(dto.getName())) {
            // el nombre es obligatorio
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_AGRUPACION_NAME_OBL));
        }
        try {
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (eliminar != null && !eliminar.isEmpty()) {
            AgrupacionesDescuentosMKDTO agrdes = new AgrupacionesDescuentosMKDTO();
            agrdes.setAgrupacion(dto);
            agrdes.setCuadranteSelected(new ArrayList<>());
            for (AgrupacionesDescuentosMKDTO item : eliminar) {
                agrdes.getCuadranteSelected().add(item.getCuadrante().getId());
            }
            agrupacionesDescuentosMKBusiness.desvincularCuadrantes(agrdes);
        }

        if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
            for (AgrupacionesDescuentosMKDTO item : dto.getDescuentos()) {
                item.setAgrupacion(dto);
                agrupacionesDescuentosMKBusiness.persistirRelacion(item);
            }
        }
    }

    public void setAgrupacionesDescuentosMKBusiness(IAgrupacionesDescuentosMKBusiness agrupacionesDescuentosMKBusiness) {
        this.agrupacionesDescuentosMKBusiness = agrupacionesDescuentosMKBusiness;
    }
}
