package es.gossan.kernel.app.it.verifactu.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.helpers.core.utils.CacheUtil;
import es.gossan.it.aeat.verifactu.suministroinformacion.SiNoType;
import es.gossan.it.aeat.verifactu.suministroinformacion.SistemaInformaticoType;
import es.gossan.kernel.app.bi.facturacion.business.IEmpresaBIBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.versiones.business.IVersionesBusiness;
import es.gossan.kernel.versiones.dto.VersionesDTO;
import lombok.Setter;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SistemaInformaticoSuministroInformacionBusiness implements ISistemaInformaticoBusiness<SistemaInformaticoType> {

    @Setter
    private IVersionesBusiness versionesBusiness;
    @Setter
    private IEmpresaBIBusiness empresaBIBusiness;
    @Setter
    private ISettingsVFBusiness settingsVFBusiness;
    @Setter
    private IContextApp contextApp;

    @Override
    public SistemaInformaticoType generar() throws RuleException, BusinessException, ApiException {

        GosUserDTO user = contextApp.getUser();
        String profile = user.getConnectionProfile().name();

        SistemaInformaticoType sistemaInformaticoType = (SistemaInformaticoType) CacheUtil.service.getResource( //
                profile, //
                this.getClass().getName(), //
                String.format("%s.%s", SistemaInformaticoType.class.getPackageName(), SistemaInformaticoType.class.getName()));

        if (sistemaInformaticoType == null) {
            SettingVFDTO setting = settingsVFBusiness.recuperar();
            VersionesDTO version = versionesBusiness.getLastVersion();
            List<EmpresaBIDTO> listEmpresa = empresaBIBusiness.findAll(null);

            if (listEmpresa == null || listEmpresa.isEmpty())
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No existen empresas en el sistema");

            sistemaInformaticoType = new SistemaInformaticoType();

            sistemaInformaticoType.setNombreRazon(NOMBRE_RAZON);
            sistemaInformaticoType.setNIF(NIF);
            sistemaInformaticoType.setNombreSistemaInformatico(NOMBRE_SISTEMA_INFORMCATICO);
            sistemaInformaticoType.setIdSistemaInformatico(ID_SISTEMA_INFORMATICO);
            sistemaInformaticoType.setVersion(version.getVersion());
            sistemaInformaticoType.setNumeroInstalacion(setting.getNumeroInstalacion());
            sistemaInformaticoType.setTipoUsoPosibleSoloVerifactu(SiNoType.N);
            sistemaInformaticoType.setTipoUsoPosibleMultiOT(SiNoType.S);
            sistemaInformaticoType.setIndicadorMultiplesOT(listEmpresa.size() == 1 ? SiNoType.S : SiNoType.N); // Indicador de que el sistema
                                                                                                               // informático, en el momento de la
                                                                                                               // generación de este registro, está
                                                                                                               // soportando la facturación de más de
                                                                                                               // un
                                                                                                               // obligado tributario.

            CacheUtil.service.addResource(//
                    profile, //
                    this.getClass().getName(), //
                    String.format("%s.%s", SistemaInformaticoType.class.getPackageName(), SistemaInformaticoType.class.getName()), //
                    sistemaInformaticoType, //
                    CacheUtil.MAX_TIME_ALIVE_60_M);
        }

        return sistemaInformaticoType;
    }

}
