package es.gossan.kernel.app.co.cobros.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.RemesaCODTO;
import es.gossan.kernel.app.co.cobros.mapper.RemesaCOMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RemesaCOBusiness extends AdapterBasicBusiness<RemesaCODTO, RemesaCOMapper> implements IRemesaCOBusiness {

    private static final long serialVersionUID = 619343849775829162L;

    private transient IContextApp contextApp;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(RemesaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecRemesa(new Date());
        dto.setFecSistema(new Date());
        if (StringUtils.isBlank(dto.getUsuario()))
            dto.setUsuario(contextApp.getUser().getUsername());
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}