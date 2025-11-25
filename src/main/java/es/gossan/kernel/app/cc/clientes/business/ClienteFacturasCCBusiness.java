package es.gossan.kernel.app.cc.clientes.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.bi.facturacion.business.INumSerieBIBusiness;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteFacturasCCMapper;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteFacturasCCBusiness extends AdapterBasicBusiness<ClienteFacturasCCDTO, ClienteFacturasCCMapper>
        implements IClienteFacturasCCBusiness {

    private static final long serialVersionUID = 1848660281516557732L;

    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ClienteFacturasCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "cliente"));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "name"));
        }

        if (dto.getFormapago() == null || dto.getFormapago().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "formapago"));
        }

        FormaPagoCODTO formaPago = formasPagoCOBusiness.findById(new FormaPagoCODTO(dto.getFormapago().getId()));

        if (formaPago.getCodN19() != null && formaPago.getCodN19().getValue() > 0) {
            if (StringUtils.isBlank(dto.getTxtNumformatopago())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_OBLIGATORIO));
            } else {
                dto.setTxtNumformatopago(dto.getTxtNumformatopago().toUpperCase());

                if (!IbanUtil.isValid(dto.getTxtNumformatopago()))
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID));
            }
        }

        // existe cliente
        if (clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(dto.getCliente().getId())) == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        // existe numSerie
        if (dto.getNumSerie() != null && dto.getNumSerie().getId() != null
                && numSerieBIBusiness.findById(new NumSerieBIDTO(dto.getNumSerie().getId())) == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

    }

    @Override
    protected void beforeFindById(ClienteFacturasCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getContador() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeModify(ClienteFacturasCCDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName() + "Desc: dto nulo");
        }

        if (dto.getContador() != null && dto.getContador().intValue() == 1) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_EDIT_GENERICO));
        }
    }

    @Override
    protected void beforeDelete(ClienteFacturasCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_CLIENTE_FACTURAS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getContador() != null && dto.getContador().intValue() == 1) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_DEL_GENERICO));
        }

        List<String> abonados = validarDelete(dto);
        if (!abonados.isEmpty()) {

            // No se pude eliminar, los abonados: lo están usando.
            StringBuilder sbuild = new StringBuilder();
            for (String ab : abonados) {
                sbuild.append(ab).append(", ");
            }
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_DEL_ENUSO,
                    StringUtils.substringBeforeLast(sbuild.toString(), ",") + ";"));

        }
    }

    @Override
    protected void afterDelete(ClienteFacturasCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        try {
            if (!StringUtils.isBlank(dto.getTxtNumformatopago()) && !seUsaEnOtrasFormasDePago(dto) && getDao().validarExisteCliente(dto) == 0
                    && getDao().validarExisteCoRefRemesa(dto) > 0) {
                ReferenciasRemesaCODTO ref = new ReferenciasRemesaCODTO();
                ref.setCodCliente(dto.getCliente().getId());
                ref.setTxtCtaAct(dto.getTxtNumformatopago());
                referenciasRemesaCOBusiness.eliminarMandato(ref);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    private boolean seUsaEnOtrasFormasDePago(ClienteFacturasCCDTO dto) throws BusinessException {
        try {
            return getDao().seUsaEnOtrasFormasDePago(dto) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<String> validarDelete(ClienteFacturasCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null || dto.getContador() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().validarDelete(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setReferenciasRemesaCOBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }
}
