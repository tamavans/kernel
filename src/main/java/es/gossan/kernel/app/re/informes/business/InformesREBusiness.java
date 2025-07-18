package es.gossan.kernel.app.re.informes.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.re.informes.BKInformesREDTO;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.kernel.app.re.informes.mapper.InformesREMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class InformesREBusiness extends AdapterBasicBusiness<InformesREDTO, InformesREMapper> implements IInformesREBusiness {

    private static final long serialVersionUID = 5511271116533359955L;

    private static final Logger logger = LoggerFactory.getLogger(InformesREBusiness.class);

    private IContextApp contextApp;
    private IBKInformesREBusiness bkInformesREBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(InformesREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (dto.getIndDescatalogado() == null) {
            dto.setIndDescatalogado(0);
        }
        validateRE(dto);
    }

    @Override
    protected void beforeModify(InformesREDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getFichero())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_NAME));
        }
    }

    @Override
    protected void beforeFindById(InformesREDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0055, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(dto.getFichero()))
            throw new ApiException(ClassIdEnum.CLASS_0055, GenericErrorEnum.ERROR_0002, "fichero");
    }

    private void validateRE(InformesREDTO dto) throws RuleException, BusinessException {

        if (StringUtils.isBlank(dto.getFichero())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_NAME));
        }

        if (StringUtils.isBlank(dto.getDescription())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_DESCRIPTION));
        }

        if (dto.getInforme() == null) {
            // TODO: Pendiente de definir la extensión del archivo.
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_FILE));
        }

        if (dto.getTipo() == null || dto.getTipo().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_TYPE));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_EXISTS));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeDelete(InformesREDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_INFORMES));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterDelete(InformesREDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        BKInformesREDTO bkInfo = new BKInformesREDTO();
        try {
            BeanUtils.copyProperties(bkInfo, dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        bkInfo.setFechOperacion(new Date());
        GosUserDTO user = contextApp.getUser();
        if (user != null && !StringUtils.isBlank(user.getUsername())) {
            bkInfo.setUsername(user.getUsername());
        } else {
            logger.error("Usuario no encontrado al copiar el informe a bkups.");
            bkInfo.setUsername("Desconocido");
        }

        bkInformesREBusiness.create(bkInfo);
    }

    @Override
    public void anadirPermiso(InformesREDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getFichero())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan Parámetros");
        }

        if (StringUtils.isBlank(dto.getTxtPermiso())) {
            // El campo Permiso es obligatorio
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_BUS_VAL_PERMISO_OBL));
        }

        if (StringUtils.contains(dto.getTxtPermiso().trim(), " ")) {
            // El campo Permiso no puede tener espacios.
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_BUS_VAL_PERMISO_FORMATO));
        }
        try {
            getDao().anadirPermiso(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void eliminarPermiso(InformesREDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getFichero())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan Parámetros");
        }

        try {
            dto.setTxtPermiso("");
            getDao().anadirPermiso(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<String> listarPermisos() throws BusinessException {
        try {
            return getDao().listarPermisos();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setBkInformesREBusiness(IBKInformesREBusiness bkInformesREBusiness) {
        this.bkInformesREBusiness = bkInformesREBusiness;
    }

}
