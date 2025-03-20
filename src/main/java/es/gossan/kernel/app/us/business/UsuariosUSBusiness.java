package es.gossan.kernel.app.us.business;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.us.UsuarioUSDTO;
import es.gossan.kernel.app.us.mapper.UsuariosUSMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;

public class UsuariosUSBusiness extends AdapterBasicBusiness<UsuarioUSDTO, UsuariosUSMapper> implements IUsuariosUSBusiness {

    private static final long serialVersionUID = -1307132528575561239L;

    private static final Logger logger = LoggerFactory.getLogger(UsuariosUSBusiness.class);

    @Override
    public void init() {
        // Nada que hacer
    }

    public void save(UsuarioUSDTO dto) {
        if (dto != null && !StringUtils.isBlank(dto.getName()) && !StringUtils.isBlank(dto.getPasswd())) {
            try {
                Long count = getDao().exists(dto);
                if (count != null && count.longValue() > 0) {
                    getDao().update(dto);
                } else {
                    getDao().save(dto);
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

}
