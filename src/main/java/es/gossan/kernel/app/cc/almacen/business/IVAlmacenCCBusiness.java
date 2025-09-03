package es.gossan.kernel.app.cc.almacen.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.app.cc.almacen.mapper.IVAlmacenCCMapper;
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
import es.gossan.kernel.security.GosSecurity;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVAlmacenCCBusiness extends AdapterBasicBusiness<IVAlmacenCCDTO, IVAlmacenCCMapper> implements IIVAlmacenCCBusiness {

    private static final long serialVersionUID = -1030342053236753280L;

    private static final String NAME = "name";
    private static final String COD_ARTICULO = "codArticulo";

    private GosSecurity gosSecurity;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void securityCreate(IVAlmacenCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ALMACEN)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IVAlmacenCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ALMACEN)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVAlmacenCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateCC(dto);
    }

    @Override
    protected void beforeModify(IVAlmacenCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateCC(dto);
    }

    private void validateCC(IVAlmacenCCDTO dto) throws RuleException, BusinessException, ApiException {

        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_IV_ALMACEN_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NAME);

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(IVAlmacenCCDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ALMACEN_CC_BUSINESS, GenericErrorEnum.ERROR_0001);
        if (dto.getCodArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ALMACEN_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_ARTICULO);

        try {
            return getDao().obtenerAlmacenesPorAticulo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeDelete(IVAlmacenCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ALMACEN_VAL_DELETE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }
}
