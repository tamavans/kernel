package es.gossan.kernel.app.cc.almacen.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.app.cc.almacen.mapper.IVProveedorCCMapper;
import es.gossan.kernel.app.ge.direccion.business.IDireccionCCBusiness;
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
public class IVProveedorCCBusiness extends AdapterBasicBusiness<IVProveedorCCDTO, IVProveedorCCMapper> implements IIVProveedorCCBusiness {

    private static final long serialVersionUID = 6697851450253869643L;

    private static final String NAME = "name";

    private GosSecurity gosSecurity;

    private IDireccionCCBusiness direccionCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void securityCreate(IVProveedorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_PROVEEDOR)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IVProveedorCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_PROVEEDOR)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVProveedorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        setup(dto);

        validate(dto);

        if (dto.getDireccion() != null && dto.getDireccion().getLocalidad() != null && dto.getDireccion().getLocalidad().getId() != null
                && dto.getDireccion().getLocalidad().getId().longValue() > 0) {
            direccionCCBusiness.create(dto.getDireccion());
        }
    }

    @Override
    protected void beforeModify(IVProveedorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        setup(dto);

        validate(dto);

        if (dto.getDireccion() != null && dto.getDireccion().getLocalidad() != null && dto.getDireccion().getLocalidad().getId() != null
                && dto.getDireccion().getLocalidad().getId().longValue() > 0) {
            if (dto.getDireccion().getId() != null && dto.getDireccion().getId().longValue() > 0) {
                direccionCCBusiness.modify(dto.getDireccion());
            } else {
                direccionCCBusiness.create(dto.getDireccion());
            }

        }
    }

    @Override
    protected void beforeDelete(IVProveedorCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_PROVEEDOR_VAL_DELETE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void validate(IVProveedorCCDTO dto) throws RuleException, BusinessException, ApiException {

        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_IV_PROVEEDOR_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NAME);

        if (!StringUtils.isBlank(dto.getTxtCcc()) && !IbanUtil.isValid(dto.getTxtCcc())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_PROVEEDOR_CC_VAL_CCC));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

    private void setup(IVProveedorCCDTO dto) {
        dto.setTxtCcc(StringUtils.upperCase(dto.getTxtCcc()));
    }

    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }
}
