package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.app.pr.mapper.ServicioPTVZapiPRMapper;
import es.gossan.common.dto.app.pr.ServicioPTVZapiPRDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioPTVZapiPRBusiness extends AdapterBasicBusiness<ServicioPTVZapiPRDTO, ServicioPTVZapiPRMapper>
        implements IServicioPTVZapiPRBusiness {

    private static final long serialVersionUID = 5491350052840198715L;

    @Autowired
    private IUtilsMessages utilsMessages;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ServicioPTVZapiPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCodServicio() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_SERVICIO_PTV_ZAPI_SERVICE_REQUIRED));
        if (StringUtils.isBlank(dto.getZapiTemplate()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_SERVICIO_PTV_ZAPI_TEMPLATE_REQUIRED));

        List<ServicioPTVZapiPRDTO> listExists = null;
        try {
            listExists = getDao().find(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
        }
        if (listExists != null && !listExists.isEmpty())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_SERVICIO_PTV_ZAPI_TEMPLATE_REQUIRED));
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
