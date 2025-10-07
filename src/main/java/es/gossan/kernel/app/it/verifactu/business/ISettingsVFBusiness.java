package es.gossan.kernel.app.it.verifactu.business;

import java.io.InputStream;
import java.nio.file.Path;

import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ISettingsVFBusiness {

    void persistir(SettingVFDTO dto, InputStream certificado) throws RuleException, BusinessException, ApiException;

    SettingVFDTO recuperar() throws RuleException, BusinessException, ApiException;

    Path getCertificadoRuta(SettingVFDTO dto) throws BusinessException;

}