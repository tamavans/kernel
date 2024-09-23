package es.gossan.kernel.app.ge.data.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.OperacionesLogGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.ge.data.mapper.OperacionesLogGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class OperacionesLogGEBusiness extends AdapterBasicBusiness<OperacionesLogGEDTO, OperacionesLogGEMapper> implements IOperacionesLogGEBusiness {

    private static final long serialVersionUID = 3196815797980953172L;
    private static final Logger logger = LoggerFactory.getLogger(OperacionesLogGEBusiness.class);

    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void addOperacion(USERTASK op) {

        if (isEnable()) {
            OperacionesLogGEDTO dto = new OperacionesLogGEDTO();
            dto.setName(op.name());
            dto.setFecEjecucion(UtilsEnum.instance.limpiarFecha(new Date()));

            synchronized (OperacionesLogGEBusiness.class) {
                try {
                    if (getDao().updateOneMore(dto) <= 0) {
                        getDao().createOp(dto);
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex));
                }
            }
        }
    }

    private boolean isEnable() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DISABLE_OPLOG);
            return param == null || StringUtils.isBlank(param.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return false;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}