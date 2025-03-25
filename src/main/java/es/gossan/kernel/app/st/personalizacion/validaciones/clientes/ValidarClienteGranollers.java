package es.gossan.kernel.app.st.personalizacion.validaciones.clientes;

import org.iban4j.IbanUtil;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCOCodN19Enum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.app.st.personalizacion.validaciones.IValidarEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteGranollers implements IValidarEntidades<ClienteCCDTO> {

    private IUtilsMessages utilsMessages;
    private IFormasPagoCOBusiness formasPagoCOBusiness;

    @Override
    public void validar(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        // Si se indica como forma de pago un IBAN, es obligatorio indicar una forma de pago bancaria
        if (IbanUtil.isValid(dto.getTxtNumformatopago())) {
            FormaPagoCODTO fp = formasPagoCOBusiness.findById(dto.getFormapago());
            if (fp.getCodN19() == null || fp.getCodN19() == FormaPagoCOCodN19Enum.NO_ES_N19)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO_IBAN));
        }
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

}
