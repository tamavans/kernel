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
import es.gossan.kernel.app.pr.business.IMikrokitConnPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import lombok.Setter;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.SUPPORTS)
public class ProvisionStatus implements IProvisionStatus {

    private Logger logger = LoggerFactory.getLogger(ProvisionStatus.class);

    @Setter
    private IParamGSBusiness paramGSBusiness;
    @Setter
    private IMikrokitConnPRBusiness mikrokitConnPRBusiness;

    private Set<ProvisionEnum> provisionesActivas = null;

    public void init() {
        try {
            provisionesActivas = new TreeSet<>();

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX)))
                provisionesActivas.add(ProvisionEnum.FELIX);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.GS_KWS_URL)))
                provisionesActivas.add(ProvisionEnum.KRILL);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.KRILL_URL)))
                provisionesActivas.add(ProvisionEnum.KRILL);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.ATENEA_AUTH_URL)) && isActive(FinalParamGSEnum.ATENEA_AUTH_URL))
                provisionesActivas.add(ProvisionEnum.ATENEA);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.AIRE_MOVIL_WSDL)))
                provisionesActivas.add(ProvisionEnum.AIRENETWORK);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.GOLIX_URL)))
                provisionesActivas.add(ProvisionEnum.GOLIX);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.PTV_REST_MOVIL_URL)))
                provisionesActivas.add(ProvisionEnum.PTV_MOVIL);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.TVPLUS_PKGS)))
                provisionesActivas.add(ProvisionEnum.TVUP);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.ZAPI_URL)))
                provisionesActivas.add(ProvisionEnum.ZAPI);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE)))
                provisionesActivas.add(ProvisionEnum.SAGE);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_CALIX)))
                provisionesActivas.add(ProvisionEnum.CALIX);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.MASMOVIL_URL)))
                provisionesActivas.add(ProvisionEnum.MASMOVIL);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.GS_MM_RESELLER_ID)))
                provisionesActivas.add(ProvisionEnum.MASMOVIL);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.RADIUS_QUERY_STRING)))
                provisionesActivas.add(ProvisionEnum.RADIUS);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.SEAFILE_URL)))
                provisionesActivas.add(ProvisionEnum.SEAFILE);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_XEMA_NOMBRE_SERV)))
                provisionesActivas.add(ProvisionEnum.XEMA);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.CLEAR_PASS_URL)))
                provisionesActivas.add(ProvisionEnum.CLEAR_PASS);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.CONN_SFVIEW)))
                provisionesActivas.add(ProvisionEnum.SFVIEW);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.IPTV_CONN)))
                provisionesActivas.add(ProvisionEnum.IPTV);

            if (!mikrokitConnPRBusiness.findAll(null).isEmpty())
                provisionesActivas.add(ProvisionEnum.MIKROKIT);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.URL_CENTINELA)))
                provisionesActivas.add(ProvisionEnum.CENTINELA);

            if (!StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.INTEGRACION_SAGE_IMPAGO_URL_SERVICE)))
                provisionesActivas.add(ProvisionEnum.SAGE_IMPAGOS);

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private boolean isActive(FinalParamGSEnum key) throws RuleException, BusinessException, ApiException {
        ParamGSDTO filterKey = new ParamGSDTO();
        filterKey.setKey(String.format("%s%%", key.name()));
        List<ParamGSDTO> list = paramGSBusiness.find(filterKey);

        return list != null && !list.isEmpty();
    }

    @Override
    public boolean isActive(ProvisionEnum provision) {
        return provisionesActivas.contains(provision);
    }

}
