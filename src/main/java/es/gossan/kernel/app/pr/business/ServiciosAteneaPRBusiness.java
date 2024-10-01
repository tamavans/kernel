package es.gossan.kernel.app.pr.business;

import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.pr.ServiciosAteneaPRDTO;
import es.gossan.kernel.app.pr.mapper.ServiciosAteneaPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServiciosAteneaPRBusiness extends AdapterBasicBusiness<ServiciosAteneaPRDTO, ServiciosAteneaPRMapper>
        implements IServiciosAteneaPRBusiness {

    private static final long serialVersionUID = -4095310134807839554L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public Map<Long, ServiciosAteneaPRDTO> mapServicicesByPackage(long codPaquete) throws BusinessException {
        List<ServiciosAteneaPRDTO> servicios = null;
        try {
            servicios = getDao().findByPackage(codPaquete);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (servicios != null && !servicios.isEmpty()) {
            Map<Long, ServiciosAteneaPRDTO> map = new HashMap<>();
            for (ServiciosAteneaPRDTO item : servicios)
                map.put(item.getCodServicio(), item);
            return map;
        }
        return Collections.emptyMap();
    }
}
