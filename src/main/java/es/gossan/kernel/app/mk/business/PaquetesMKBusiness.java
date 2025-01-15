package es.gossan.kernel.app.mk.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteDominioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.mk.mapper.PaquetesMKMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.security.dto.GosUserDTO;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaquetesMKBusiness extends AdapterBasicBusiness<PaquetesMKDTO, PaquetesMKMapper> implements IPaquetesMKBusiness {

    private static final long serialVersionUID = -8213567965398688242L;

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String FEC_DESDE = "fecDesde";
    private static final String PRODUCTO = "producto";
    private static final String PRODUCTO_ID = "producto.id";
    private static final String COD_AGRUPACION = "codAgrupacion";

    private IContextApp contextApp;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness;
    private IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness;
    private IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness;
    private IPaqueteDominioMKBusiness paqueteDominioMKBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validate(dto);
    }

    @Override
    protected void afterCreate(PaquetesMKDTO dto, PaquetesMKDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {
            for (PaqueteServicioMKDTO item : dto.getServicios()) {
                item.setPaquete(created);
                paqueteServicioMKBusiness.create(item);
            }
        }

        if (dto.getImpresiones() != null) {
            PaqueteGRPImpresionMKDTO pgrp = new PaqueteGRPImpresionMKDTO().setCodPaquete(created.getId());
            for (Long grpImp : dto.getImpresiones()) {
                paqueteGRPImpresionMKBusiness.create(pgrp.setCodGRPImpresion(grpImp));
            }
        }

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            PaqueteDominioMKDTO paqueteDominioMKDTO;

            for (DomainDTO item : user.getDominios()) {
                paqueteDominioMKDTO = new PaqueteDominioMKDTO();
                paqueteDominioMKDTO.setPaquete(created);
                paqueteDominioMKDTO.setDominio(item.getId());
                paqueteDominioMKBusiness.create(paqueteDominioMKDTO);
            }
        }
    }

    @Override
    protected void beforeModify(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validate(dto);
    }

    @Override
    protected void afterModify(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        paqueteGRPImpresionMKBusiness.deleteByPackage(new PaqueteGRPImpresionMKDTO().setCodPaquete(dto.getId()));
        if (dto.getImpresiones() != null) {
            PaqueteGRPImpresionMKDTO pgrp = new PaqueteGRPImpresionMKDTO().setCodPaquete(dto.getId());
            for (Long grpImp : dto.getImpresiones()) {
                paqueteGRPImpresionMKBusiness.create(pgrp.setCodGRPImpresion(grpImp));
            }
        }
    }

    @Override
    protected void beforeDelete(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0002, ID);

        if (dto.getId().longValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0005, ID);

        try {
            Long value = getDao().comprobarPaqueteEnUso(dto);
            if (value != null && value.longValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PAQUETE_MK_VAL_ELIMINAR, dto.getName(),
                        String.valueOf(value)));
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            PaqueteDominioMKDTO paqueteDominioMKDTO;
            Boolean paqueteEnDominio = false;

            for (DomainDTO item : user.getDominios()) {
                paqueteDominioMKDTO = new PaqueteDominioMKDTO();
                paqueteDominioMKDTO.setPaquete(dto);
                paqueteDominioMKDTO.setDominio(item.getId());
                if (!paqueteDominioMKBusiness.find(paqueteDominioMKDTO).isEmpty()) {
                    paqueteEnDominio = true;
                    break;
                }
            }

            if (Boolean.FALSE.equals(paqueteEnDominio)) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
            }
        }

        PaqueteServicioMKDTO filtroServ = new PaqueteServicioMKDTO();
        filtroServ.setPaquete(dto);
        paqueteServicioMKBusiness.borrarPorPaquete(filtroServ);

        PaqueteAgrupacionesMKDTO filtroAgrupacion = new PaqueteAgrupacionesMKDTO();
        filtroAgrupacion.setPaquete(dto);
        paqueteAgrupacionesMKBusiness.borrarPorPaquete(filtroAgrupacion);

        paqueteIncidenciaMKBusiness.delete(new PaqueteIncidenciaMKDTO().setIdObject(dto.getId()));

        PaqueteDominioMKDTO paqueteDominioMKDTO = new PaqueteDominioMKDTO();
        paqueteDominioMKDTO.setPaquete(dto);
        paqueteDominioMKBusiness.delete(paqueteDominioMKDTO);
    }

    @Override
    public List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(PaquetesMKDTO dto) throws ApiException, BusinessException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0001);
        if (dto.getCodAgrupacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0002, COD_AGRUPACION);

        try {
            return getDao().obtenerPaquetes4Agrupacion(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected PaquetesMKDTO beforeFind(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeFind(dto);

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            dto.setListadoDominio(user.getDominios());
        }

        return dto;
    }

    @Override
    public List<PaquetesMKDTO> findAll(PaquetesMKDTO dto) throws BusinessException, RuleException, ApiException {
        PaquetesMKDTO vDto = new PaquetesMKDTO();

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            vDto.setListadoDominio(user.getDominios());
        }
        return super.find(vDto); // Utilizamos el find para poder filtrar por el dominio
    }

    @Override
    protected void beforeFindById(PaquetesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeFindById(dto);

        GosUserDTO user = contextApp.getUser();
        if (user != null && !user.getDominios().isEmpty()) {
            dto.setListadoDominio(user.getDominios());
        }
    }

    private void validate(PaquetesMKDTO dto) throws ApiException {
        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0002, NAME);
        if (dto.getFecDesde() == null)
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0002, FEC_DESDE);
        if (dto.getProducto() == null)
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0002, PRODUCTO);
        if (dto.getProducto().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0022, GenericErrorEnum.ERROR_0002, PRODUCTO_ID);

        if (dto.getIndMostrar() == null) {
            dto.setIndMostrar(true);
        }

        if (dto.getIndTelefonia() == null) {
            dto.setBoolTelefonia(false);
        }

        if (dto.getTasaAutodeclaracion() == null) {
            dto.setBoolTasaAutodeclaracion(false);
        }

        dto.setName(StringUtils.trim(dto.getName()));
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public void setPaqueteAgrupacionesMKBusiness(IPaqueteAgrupacionesMKBusiness paqueteAgrupacionesMKBusiness) {
        this.paqueteAgrupacionesMKBusiness = paqueteAgrupacionesMKBusiness;
    }

    public final void setPaqueteGRPImpresionMKBusiness(IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness) {
        this.paqueteGRPImpresionMKBusiness = paqueteGRPImpresionMKBusiness;
    }

    public void setPaqueteIncidenciaMKBusiness(IPaqueteIncidenciaMKBusiness paqueteIncidenciaMKBusiness) {
        this.paqueteIncidenciaMKBusiness = paqueteIncidenciaMKBusiness;
    }

    public void setPaqueteDominioMKBusiness(IPaqueteDominioMKBusiness paqueteDominioMKBusiness) {
        this.paqueteDominioMKBusiness = paqueteDominioMKBusiness;
    }
}
