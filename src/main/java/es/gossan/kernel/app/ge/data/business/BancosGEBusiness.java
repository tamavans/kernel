package es.gossan.kernel.app.ge.data.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.iban4j.BicFormatException;
import org.iban4j.BicUtil;
import org.iban4j.IbanUtil;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.BancosGEDTO;
import es.gossan.kernel.app.ge.data.mapper.BancosGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BancosGEBusiness extends AdapterBasicBusiness<BancosGEDTO, BancosGEMapper> implements IBancosGEBusiness {

    private static final long serialVersionUID = -1165281877642835358L;

    private static final String COD_BANCO = "codBanco";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeFindById(BancosGEDTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(dto.getCodBanco()))
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, COD_BANCO);
    }

    @Override
    protected void beforeCreate(BancosGEDTO dto) throws RuleException, BusinessException, ApiException {

        super.beforeCreate(dto);

        validarDatosBanco(dto);
        comprobarRepetido(dto);
    }

    private void comprobarRepetido(BancosGEDTO dto) throws BusinessException, RuleException, ApiException {

        List<BancosGEDTO> list = this.findAll(null);

        if (list != null && !list.isEmpty()) {
            for (BancosGEDTO item : list) {
                if (StringUtils.equalsIgnoreCase(item.getCodBanco(), dto.getCodBanco())) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_CODIGO_REPETIDO));
                }
            }
        }
    }

    @Override
    protected void beforeModify(BancosGEDTO dto) throws RuleException, BusinessException, ApiException {

        validarDatosBanco(dto);
    }

    @Override
    protected void beforeDelete(BancosGEDTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(dto.getCodBanco()))
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, COD_BANCO);
    }

    private void validarDatosBanco(BancosGEDTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(dto.getCodBanco()) || StringUtils.length(dto.getCodBanco()) > 10)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_COD_BANCO));

        if (StringUtils.isBlank(dto.getName()) || StringUtils.length(dto.getName()) > 100)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_DES_BANCO));

        if (StringUtils.isBlank(dto.getTxtSWIFT()) || StringUtils.length(dto.getTxtSWIFT()) > 11)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_SWIFT));

        validarCodBanco(dto.getCodBanco());

        if (!validarBic(dto.getTxtSWIFT()))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_SWIFT_INVALID));
    }

    private void validarCodBanco(String codBanco) throws RuleException {
        String codPais = codBanco.substring(0, 2);
        String codEntidad = codBanco.substring(2);

        if (codPais.length() != 2 || !codPais.matches("[a-zA-Z]+"))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_COD_BANCO_COD_PAIS));

        if (!codEntidad.matches("[A-Za-z0-9]+"))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_COD_BANCO_COD_ENTIDAD));
    }

    private boolean validarBic(String bic) {
        try {
            BicUtil.validate(bic);
            return true;
        } catch (BicFormatException e) {
            return false;
        }
    }

    public String calcularCodigoBanco(String iban) throws RuleException {
        iban = StringUtils.upperCase(iban);

        if (!IbanUtil.isValid(iban))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_IBAN_INVALID));

        String codPais = IbanUtil.getCountryCode(iban);
        String codEntidad = IbanUtil.getBankCode(iban);

        return codPais + codEntidad;
    }
}
