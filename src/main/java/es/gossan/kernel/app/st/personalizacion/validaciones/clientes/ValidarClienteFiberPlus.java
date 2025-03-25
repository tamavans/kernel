package es.gossan.kernel.app.st.personalizacion.validaciones.clientes;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.app.st.personalizacion.validaciones.IValidarEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarClienteFiberPlus implements IValidarEntidades<ClienteCCDTO> {

    private IUtilsMessages utilsMessages;

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        if (cliente != null) {

            String iban = StringUtils.trim(cliente.getTxtNumformatopago());
            if (!StringUtils.isBlank(iban)) {
                // si la entidad es una de estas
                // [13:28:39] Onlycable: Francisco (rebu): 0019
                // [13:28:39] Onlycable: Francisco (rebu): 0217
                // [13:28:41] Onlycable: Francisco (rebu): 0236
                // [13:28:43] Onlycable: Francisco (rebu): 1465

                // --> la forma de pago no puede ser :
                // pago 9,41 ni 50

                String entidad = StringUtils.substring(iban, 4, 8);
                if (cliente.getFormapago() != null && cliente.getFormapago().getId() != null

                        && (cliente.getFormapago().getId().longValue() == 1l)

                        && (!StringUtils.startsWith(iban, "ES") || StringUtils.equalsIgnoreCase("0019", entidad)
                                || StringUtils.equalsIgnoreCase("0130", entidad) || StringUtils.equalsIgnoreCase("0217", entidad)
                                || StringUtils.equalsIgnoreCase("0236", entidad) || StringUtils.equalsIgnoreCase("1465", entidad))) {
                    // ---> El IBAN es extragenero utiliza una forma de pago SEPA BASICO
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_IBAN_EXTRANFPGO));
                }
            }

            if (!StringUtils.isBlank(cliente.getTxtUsuarioWeb()) && StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_PASS_OBL));
            }

            if (!StringUtils.isBlank(cliente.getTxtPasswordWeb()) && StringUtils.trim(cliente.getTxtPasswordWeb()).length() < 6) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_PASS));
            }

            cliente.setIndFacturable(1);
        }

    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

}
