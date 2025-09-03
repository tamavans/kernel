package es.gossan.kernel.app.cc.clientes.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.clientes.mapper.DireccionClienteCCMapper;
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

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DireccionClienteCCBusiness extends AdapterBasicBusiness<DireccionClienteCCDTO, DireccionClienteCCMapper>
        implements IDireccionClienteCCBusiness {

    private static final long serialVersionUID = -1410641781889644402L;

    private IDireccionCCBusiness direccionCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(DireccionClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        Long tipoDireccion = null;
        try {
            tipoDireccion = getDao().tieneTipoDireccion(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (tipoDireccion != null && tipoDireccion.longValue() > 0) {
            throw new RuleException("El cliente ya tiene un dirección");
        }

        if (dto.getDireccion() != null) {
            dto.setDireccion(direccionCCBusiness.create(dto.getDireccion()));
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                    new Exception("No se ha indicado la dirección dentro de direccionesClientes"));
        }
    }

    @Override
    protected DireccionClienteCCDTO doModify(DireccionClienteCCDTO dto) throws BusinessInternalException {
        return dto; // No hacemos nada, no aplica en este caso.
    }

    @Override
    protected void beforeModify(DireccionClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null || dto.getDireccion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }

        direccionCCBusiness.modify(dto.getDireccion());
    }

    @Override
    protected void beforeDelete(DireccionClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_DIRECCION_CLIENTE_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        direccionCCBusiness.delete(dto.getDireccion());
    }

    @Override
    public List<Long> existeDireccion(DireccionClienteCCDTO dto) throws BusinessException, RuleException {
        if (dto == null || dto.getCliente() == null || dto.getDireccion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {

            return getDao().buscarDireccionUnica(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }
}