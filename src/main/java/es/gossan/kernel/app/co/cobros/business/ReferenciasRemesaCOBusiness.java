package es.gossan.kernel.app.co.cobros.business;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.app.cc.clientes.business.IClienteFacturasCCBusiness;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.co.cobros.mapper.ReferenciasRemesaCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Component("referenciasRemesaCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ReferenciasRemesaCOBusiness extends AdapterBasicBusiness<ReferenciasRemesaCODTO, ReferenciasRemesaCOMapper>
        implements IReferenciasRemesaCOBusiness {

    private static final long serialVersionUID = -190656420929146287L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getRefRemesa())) {
            dto.setRefRemesa(generaRefRemesa(dto));
        }

        // Busco si ya existe la referencia
        ReferenciasRemesaCODTO referenciasRemesaFind = new ReferenciasRemesaCODTO();
        referenciasRemesaFind.setRefRemesa(dto.getRefRemesa());

        if (!find(referenciasRemesaFind).isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
        }
    }

    @Override
    public String generaRefRemesa(ReferenciasRemesaCODTO dto) {
        return (new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date())) + new DecimalFormat("0000000000").format(dto.getCodCliente());
    }

    @Override
    protected void beforeFindById(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        // No hacemos nada
    }

    @Override
    public void actualizarCuenta(ReferenciasRemesaCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null || StringUtils.isBlank(dto.getTxtCtaAct())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            getDao().actualizarCuenta(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public int tipoCliente(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            return getDao().tipoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void eliminarMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodCliente() == null || StringUtils.isBlank(dto.getTxtCtaAct())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            getDao().eliminarMandato(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void actualizaMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El parámetro dto es obligatorio");
        }

        if (dto.getCodCliente() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codCliente"));
        }

        if (StringUtils.isBlank(dto.getRefRemesa())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "refRemesa"));
        }

        // Busco si ya existe la referencia
        ReferenciasRemesaCODTO referenciasRemesaFind = new ReferenciasRemesaCODTO();
        referenciasRemesaFind.setRefRemesa(dto.getRefRemesa());

        if (!find(referenciasRemesaFind).isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
        }

        try {
            getDao().actualizaMandato(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * Crea o modifica el mandato
     */
    @Override
    public void establecerMandato(ReferenciasRemesaCODTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El parámetro dto es obligatorio");
        }

        if (dto.getCodCliente() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codCliente"));
        }

        if (StringUtils.isBlank(dto.getTxtCtaAct())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "txtCtaAct"));
        }

        if (StringUtils.isBlank(dto.getRefRemesa())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "refRemesa"));
        }

        if (!IbanUtil.isValid(dto.getTxtCtaAct())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALOR_NO_VALIDO, "txtCtaAct"));
        }

        ClienteCCDTO cliente;

        try {
            // No es posible realizar la inyección con Spring ya que se producen una referencia circular
            IClienteCCBusiness clienteCCBusiness = ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_BUSINESS, IClienteCCBusiness.class);

            cliente = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodCliente()));
        } catch (Exception e) {
            throw new RuleException("Se ha producido un error en la búsqueda del cliente");
        }

        // Verifico si la cuenta está asociada al cliente
        if (!StringUtils.equalsIgnoreCase(dto.getTxtCtaAct(), cliente.getTxtNumformatopago())) {

            // No es posible realizar la inyección con Spring ya que se producen una referencia circular
            IClienteFacturasCCBusiness clienteFacturasCCBusiness = ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_FACTURAS_BUSINESS, IClienteFacturasCCBusiness.class);

            List<ClienteFacturasCCDTO> listClienteFacturas = clienteFacturasCCBusiness.find(new ClienteFacturasCCDTO(dto.getCodCliente()));
            boolean txtNumFormaPagoEncontrada = false;

            if (listClienteFacturas != null) {
                for (ClienteFacturasCCDTO clienteFacturasLoop : listClienteFacturas) {
                    if (StringUtils.equalsIgnoreCase(dto.getTxtCtaAct(), clienteFacturasLoop.getTxtNumformatopago())) {
                        txtNumFormaPagoEncontrada = true;
                    }
                }
            }

            if (!txtNumFormaPagoEncontrada) {
                throw new RuleException("El valor de txtCtaAct no está asociado al cliente");
            }
        }

        // Estas propiedades no se pueden utilizar
        dto.setFecMandato(null);
        dto.setCodRemesa(null);
        dto.setTxtCtaAnt(null);

        ReferenciasRemesaCODTO referenciasRemesa = null;

        List<ReferenciasRemesaCODTO> listReferenciasRemesas = find(new ReferenciasRemesaCODTO(dto.getCodCliente()));

        // El cliente tiene configurada multifactura
        if (tipoCliente(dto) > 0) {

            for (ReferenciasRemesaCODTO referenciasRemesaLoop : listReferenciasRemesas) {
                if (StringUtils.equalsIgnoreCase(dto.getTxtCtaAct(), referenciasRemesaLoop.getTxtCtaAct())) {
                    referenciasRemesa = referenciasRemesaLoop;
                    break;
                }
            }
        } else {

            if (!listReferenciasRemesas.isEmpty()) {
                if (listReferenciasRemesas.size() > 1) {
                    for (ReferenciasRemesaCODTO referenciasRemesaLoop : listReferenciasRemesas) {
                        if (StringUtils.equalsIgnoreCase(dto.getTxtCtaAct(), referenciasRemesaLoop.getTxtCtaAct())) {
                            referenciasRemesa = referenciasRemesaLoop;
                        } else {
                            eliminarMandato(referenciasRemesaLoop);
                        }
                    }
                } else {
                    referenciasRemesa = listReferenciasRemesas.get(0);
                }
            }
        }

        if (referenciasRemesa != null) {
            if (!StringUtils.equalsIgnoreCase(dto.getTxtCtaAct(), referenciasRemesa.getTxtCtaAct())) {
                actualizarCuenta(dto);
            }

            if (!StringUtils.equalsIgnoreCase(dto.getRefRemesa(), referenciasRemesa.getRefRemesa())) {
                referenciasRemesa.setRefRemesa(dto.getRefRemesa());
                actualizaMandato(dto);
            }
        } else {
            create(dto);
        }
    }
}
