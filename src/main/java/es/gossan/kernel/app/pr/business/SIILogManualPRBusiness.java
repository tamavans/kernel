package es.gossan.kernel.app.pr.business;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.app.pr.aeat.SIILogStatus;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.kernel.app.pr.mapper.SIILogManualPRMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SIILogManualPRBusiness extends AdapterBasicBusiness<SIILogManualPRDTO, SIILogManualPRMapper> implements ISIILogManualPRBusiness {

    private static final long serialVersionUID = 6922246715951060474L;

    private IParamGSBusiness paramGSBusiness;
    private IContextApp contextApp;

    public static final String GEN_DIR = "/generados/";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(SIILogManualPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        GosUserDTO user = contextApp.getUser();
        if (user != null)
            dto.setUser(user.getUsername());
        else
            dto.setUser("-");
        dto.setStatus(SIILogStatus.PENDING.getValue());

    }

    @Override
    public StreamDTO recoverFile(SIILogManualPRDTO dto) throws RuleException, BusinessException, ApiException {

        StringBuilder pathFile = new StringBuilder();
        SIILogManualPRDTO log = findById(dto);
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SII_PATH);
        if (param != null && !StringUtils.isBlank(param.getValor()))
            pathFile.append(param.getValor());

        try {
            return new StreamDTO(FileUtils.readFileToByteArray(new File(pathFile.append(GEN_DIR).append(log.getFichero()).toString())),
                    log.getFichero());
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}