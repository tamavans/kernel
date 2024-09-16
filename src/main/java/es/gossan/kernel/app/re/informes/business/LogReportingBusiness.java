package es.gossan.kernel.app.re.informes.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.re.informes.LogReportDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.re.informes.mapper.LogReportingMapper;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LogReportingBusiness implements ILogReportingBusiness {

    @Qualifier("logReportingDAO")
    private LogReportingMapper dao;

    @Override
    public void addTrace(LogReportDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumIni()) || StringUtils.isBlank(dto.getNumFin()) || StringUtils.isBlank(dto.getTxtNombre())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            dto.setFecEjecucion(new Date());
            dao.trace(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public LogReportingMapper getDao() {
        return dao;
    }

    public void setDao(LogReportingMapper dao) {
        this.dao = dao;
    }

}
