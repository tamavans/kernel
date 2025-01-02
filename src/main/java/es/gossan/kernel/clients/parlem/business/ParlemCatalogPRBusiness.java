package es.gossan.kernel.clients.parlem.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.kernel.clients.parlem.dto.ParlemCatalogPRDTO;
import es.gossan.kernel.clients.parlem.mapper.ParlemCatalogPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.annotation.PostConstruct;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ParlemCatalogPRBusiness extends AdapterBasicBusiness<ParlemCatalogPRDTO, ParlemCatalogPRMapper> implements IParlemCatalogPRBusiness {

    private static final long serialVersionUID = -7618894346582026497L;

    @PostConstruct
    @Override
    public void init() {
        // No es necesario hacera nada
    }

    @Override
    protected void beforeModify(ParlemCatalogPRDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCatalogId() == null) {
            String explain = "";
            if (dto == null) {
                explain = " # El dto es nulo";
            }
            if (dto != null && dto.getId() == null) {
                explain += " # el catalogId del dto es nulo ";
            }
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName() + "Desc: " + explain);
        }
    }

    @Override
    protected void beforeFindById(ParlemCatalogPRDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCatalogId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el catalogId en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(ParlemCatalogPRDTO dto) throws RuleException, BusinessException {
        // No hacemos nada
    }
}
