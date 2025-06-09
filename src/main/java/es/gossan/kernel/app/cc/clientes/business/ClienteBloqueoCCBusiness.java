package es.gossan.kernel.app.cc.clientes.business;

import java.util.Date;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteBloqueoCCMapper;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteBloqueoCCBusiness extends AdapterBasicBusiness<ClienteBloqueoCCDTO, ClienteBloqueoCCMapper> implements IClienteBloqueoCCBusiness {

    private static final long serialVersionUID = -644435315195896567L;

    private ILogCCBusiness logCCBusiness;
    private transient IContextApp contextApp;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCodTipoBloqueo() == null || dto.getCodTipoBloqueo() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_TIPO_BLOQUEO));
        }

        if (dto.getCodCliente() == null || dto.getCodCliente() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_CLIENTE));
        }

        dto.setFecAlta(new Date());

        GosUserDTO gu = contextApp.getUser();
        if (gu != null) {
            dto.setUsuario(gu.getUsername());
        } else {
            dto.setUsuario("");
        }
    }

    @Override
    protected void afterCreate(ClienteBloqueoCCDTO dto, ClienteBloqueoCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + dto.getCodCliente() + "] ");
        log.setTxtOperacion(ILogCCBusiness.OPERACION.BLOQUEAR_CLIENTE.name());
        log.setClass(ClienteBloqueoCCBusiness.class);
        logCCBusiness.create(log);
    }

    @Override
    protected void afterDelete(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + dto.getCodCliente() + "] ");
        log.setTxtOperacion(ILogCCBusiness.OPERACION.DESBLOQUEAR_CLIENTE.name());
        log.setClass(ClienteBloqueoCCBusiness.class);
        logCCBusiness.create(log);

    }

    @Override
    protected void beforeModify(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (dto.getCodTipoBloqueo() == null || dto.getCodTipoBloqueo() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_TIPO_BLOQUEO));
        }

        if (dto.getCodCliente() == null || dto.getCodCliente() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_CLIENTE));
        }

        dto.setFecAlta(new Date());

        GosUserDTO gu = contextApp.getUser();
        if (gu != null) {
            dto.setUsuario(gu.getUsername());
        } else {
            dto.setUsuario("");
        }
    }

    @Override
    protected void beforeDelete(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        long value = 0;
        try {
            value = getDao().bloqueoPorFallecimiento(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (value > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_FALLECIMIENTO));
        }
    }

    @Override
    public long bloqueado(ClienteBloqueoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            return getDao().bloqueado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void bloquearPorIncidencia(ClienteBloqueoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            Long existe = getDao().bloqueado(dto);

            if (existe == null || existe.longValue() <= 0) {
                dto.setCodTipoBloqueo(3l);
                getDao().guardarBloqueo(dto);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}