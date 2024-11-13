package es.gossan.kernel.app.pr;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.SUPPORTS)
public class ProvisionStatus implements IProvisionStatus {

    private Logger logger = LoggerFactory.getLogger(ProvisionStatus.class);

    private IParamGSBusiness paramGSBusiness;
    private Set<ProvisionEnum> provisionesActivas = null;

    public void init() {
        provisionesActivas = new TreeSet<>();

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.FELIX);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_KWS_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.KRILL);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.KRILL);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ATENEA_AUTH_URL);
            if (isActive(FinalParamGSEnum.ATENEA_AUTH_URL) && param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.ATENEA);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_MOVIL_WSDL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.AIRENETWORK);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOLIX_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.GOLIX);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PTV_REST_MOVIL_URL);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                provisionesActivas.add(ProvisionEnum.PTV_MOVIL);

        } catch (RuleException | BusinessException | ApiException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public boolean isActive(FinalParamGSEnum key) throws RuleException, BusinessException, ApiException {
        ParamGSDTO filterKey = new ParamGSDTO();
        filterKey.setKey(String.format("%s%%", key.name()));
        List<ParamGSDTO> list = paramGSBusiness.find(filterKey);

        return list != null && !list.isEmpty();
    }

    @Override
    public boolean isActive(ProvisionEnum provision) {
        return provisionesActivas.contains(provision);
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
