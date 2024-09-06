package es.gossan.kernel.app.sp.incidencias.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasSPBusiness extends AdapterBasicBusiness<IncidenciasSPDTO, IncidenciasSPMapper> implements IIncidenciasSPBusiness {

    private static final long serialVersionUID = -2238245135474445773L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IncidenciasSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (dto.getIndBloqueo() == null) {
            dto.setIndBloqueo(0);
        }
    }

    @Override
    protected void beforeModify(IncidenciasSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        if (dto.getIndBloqueo() == null) {
            dto.setIndBloqueo(0);
        }
    }

    @Override
    public List<IncidenciasSPDTO> incidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException {
        if (dto != null) {
            try {
                return getDao().incidenciasPendientes(dto);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Parametros incorrectos");
        }
    }

    @Override
    public void cambiarAbonadoCliente(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parametros");
        }

        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

    }

    @Override
    public Long tieneIncidencias(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parametros");
        }

        try {
            return getDao().tieneIncidencias(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Long tieneIncidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parametros");
        }

        try {
            return getDao().tieneIncidenciasPendientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void updateAbono(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parametros");
        }

        try {
            getDao().updateAbono(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }
}