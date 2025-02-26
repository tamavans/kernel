package es.gossan.kernel.app.mk.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.ComercialMKDTO;
import es.gossan.kernel.app.mk.mapper.ComercialMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ComercialMKBusiness extends AdapterBasicBusiness<ComercialMKDTO, ComercialMKMapper> implements IComercialMKBusiness {

    private static final long serialVersionUID = 19462005097885998L;

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: El campo Comerciales es obligatorio
         */
        ERROR_1001("1001", "El campo Comerciales es obligatorio", FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_NOMBRE), //
        /**
         * Description: El campo Plan es obligatorio
         */
        ERROR_1002("1002", "El campo Plan es obligatorio", FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_PLAN), //

        ;

        private final String code;
        private final String message;
        private final String languageTag;

        private ClassErrorEnum(String code, String message, String languageTag) {
            this.code = code;
            this.message = message;
            this.languageTag = languageTag;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }

        @Override
        public String getLanguageTag() {
            return languageTag;
        }
    }

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ComercialMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_0032, ClassErrorEnum.ERROR_1001);

        if (dto.getPlan() == null || dto.getPlan().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0032, ClassErrorEnum.ERROR_1002);
    }

    @Override
    protected void beforeModify(ComercialMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_0032, ClassErrorEnum.ERROR_1001);

        if (dto.getPlan() == null || dto.getPlan().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0032, ClassErrorEnum.ERROR_1002);
    }
}
