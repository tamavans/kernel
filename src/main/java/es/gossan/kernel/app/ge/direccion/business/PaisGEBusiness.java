package es.gossan.kernel.app.ge.direccion.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.kernel.app.ge.direccion.mapper.PaisGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.ssh.ISSHBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaisGEBusiness extends AdapterBasicBusiness<PaisGEDTO, PaisGEMapper> implements IPaisGEBusiness {

    private static final long serialVersionUID = 2416694458727545987L;
    private static final Logger logger = LoggerFactory.getLogger(PaisGEBusiness.class);

    private ISSHBusiness sshBusiness;

    @Override
    public void init() {
        // No hacrmos nada
    }

    @Override
    protected void beforeCreate(PaisGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        List<PaisGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_DEFAULT));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    @Override
    protected void beforeModify(PaisGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        List<PaisGEDTO> list = null;
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_COUNTRY_VAL_DEFAULT));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {

                for (PaisGEDTO item : list) {
                    if (StringUtils.equalsIgnoreCase(dto.getName(), item.getName()) && !dto.getId().equals(item.getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
                    }
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    @Override
    protected void beforeDelete(PaisGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_COUNTRY));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(PaisGEDTO dto, PaisGEDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        try {
            sshBusiness.pararProcesoFactuacionBackground();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    public List<PaisGEDTO> obtenerPaisDefault() throws BusinessException {
        try {
            return getDao().obtenerPaisDefault();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }
}
