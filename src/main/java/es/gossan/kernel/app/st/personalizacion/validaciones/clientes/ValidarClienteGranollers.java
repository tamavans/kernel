package es.gossan.kernel.app.st.personalizacion.validaciones.clientes;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Component("validarClienteGranollers")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteGranollers extends ValidarClienteImpl {

    private IFormaPagoCOBusiness formaPagoCOBusiness;
    protected IUtilsMessages utilsMessages;

    // será obligatorio usar el getDAo por probleams de dependencias circular;
    @Override
    public void validar(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (StringUtils.isBlank(dto.getTxtPasswordWeb())) {
            dto.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));
        }

        if (dto.getId() != null && StringUtils.isBlank(dto.getTxtUsuarioWeb())) {
            dto.setTxtUsuarioWeb(dto.getTxtIndfiscal());
        }

        if (IbanUtil.isValid(dto.getTxtNumformatopago())) {
            FormaPagoCODTO fp = formaPagoCOBusiness.findById(dto.getFormapago());
            if (fp.getCodN19() == null || fp.getCodN19().intValue() <= 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO_IBAN));
        }

        super.validar(dto);
    }

}
