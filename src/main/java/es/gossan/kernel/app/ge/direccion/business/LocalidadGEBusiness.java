package es.gossan.kernel.app.ge.direccion.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.kernel.app.ge.direccion.mapper.LocalidadGEMapper;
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
public class LocalidadGEBusiness extends AdapterBasicBusiness<LocalidadGEDTO, LocalidadGEMapper> implements ILocalidadGEBusiness {

    private static final long serialVersionUID = 612453533815113824L;
    private static final Logger logger = LoggerFactory.getLogger(LocalidadGEBusiness.class);

    private ISSHBusiness sshBusiness;
    private ICodigoPostalGEBusiness codigoPostalGEBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    // Si el código postal no exixte lo damos de alta para tenerlo disponible en un futuro
    private void createCodigoPostal(LocalidadGEDTO dto) throws BusinessException, RuleException, ApiException {
        CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();

        codigoPostal.setCodPostal(dto.getPostalCode());
        codigoPostal.setLocalidadGEDTO(dto);

        List<CodigoPostalGEDTO> list;

        list = codigoPostalGEBusiness.find(codigoPostal);

        if (list == null || list.isEmpty()) {
            codigoPostalGEBusiness.create(codigoPostal);
        }
    }

    @Override
    protected void beforeCreate(LocalidadGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validaciones(dto);
    }

    @Override
    protected void beforeModify(LocalidadGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validaciones(dto);
    }

    @Override
    public List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            return getDao().obtenerCombo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterCreate(LocalidadGEDTO dto, LocalidadGEDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        createCodigoPostal(dto);

        try {
            sshBusiness.pararProcesoFactuacionBackground();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected void afterModify(LocalidadGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        createCodigoPostal(dto);
    }

    @Override
    protected void beforeDelete(LocalidadGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_PROV));
            }

            getDao().deleteCodigoPostal(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterFindById(LocalidadGEDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NOT_EXISTS));
        }
    }

    private void validaciones(LocalidadGEDTO dto) throws RuleException, BusinessException {
        List<LocalidadGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (StringUtils.isBlank(dto.getPostalCode())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_CPOSTAL));
        } else {
            dto.setPostalCode(StringUtils.trim(dto.getPostalCode()));
        }

        if (dto.getProvinciaGEDTO() != null && dto.getProvinciaGEDTO().getId() != null && dto.getProvinciaGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_PROV));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (LocalidadGEDTO item : list) {
                    if (item.getId() == null) {
                        if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId())
                                && item.getProvinciaGEDTO().getId().equals(dto.getProvinciaGEDTO().getId())) {
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_EXISTS));
                        }
                    } else {
                        if (!item.getId().equals(dto.getId()) //
                                && item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId()) //
                                && item.getProvinciaGEDTO().getId().equals(dto.getProvinciaGEDTO().getId())) {
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_EXISTS));
                        }
                    }
                }
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public void setCodigoPostalGEBusiness(ICodigoPostalGEBusiness codigoPostalGEBusiness) {
        this.codigoPostalGEBusiness = codigoPostalGEBusiness;
    }
}
