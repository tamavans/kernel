package es.gossan.kernel.app.cc.atributos.business;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.kernel.app.cc.atributos.mapper.AtributosMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AtributosBusiness extends AdapterBasicBusiness<AtributosDTO, AtributosMapper> implements IAtributosBusiness {

    private static final long serialVersionUID = -3951669836137559489L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AtributosDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateAtributeCC(dto);
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(0);
            dto.setIndObligatorio(0);
        } else {
            if (dto.getIndObligatorio() == null) {
                dto.setIndObligatorio(0);
            }
        }

        // no es un combo
        if (dto.getIndTipoCampo() != null && dto.getIndTipoCampo().intValue() != 1) {
            dto.setTxtValores(null);
        }

    }

    @Override
    protected void beforeModify(AtributosDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateAtributeCC(dto);
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(0);
            dto.setIndObligatorio(0);
        } else {
            if (dto.getIndObligatorio() == null) {
                dto.setIndObligatorio(0);
            }
        }
    }

    @Override
    protected void beforeDelete(AtributosDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        Integer referencias = null;
        try {
            referencias = getDao().validarBorrar(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (referencias != null && referencias.intValue() > 0) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ATRIBUTOS_NO_BORRAR, dto.getName() != null ? dto.getName() : ""));
        }
    }

    private void validateAtributeCC(AtributosDTO dto) throws RuleException, BusinessException {
        List<ItemDTO<String>> valoresCombo = null;
        Boolean valorComboEncontrado = false;
        SimpleDateFormat sdfDDMMYYYY = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATRIBUTOS_CC_VAL_NAME));
        }

        if (dto.getHistorico() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATRIBUTOS_CC_VAL_HIST));
        }

        if (!StringUtils.isBlank(dto.getDefecto())) {

            dto.setDefecto(dto.getDefecto().trim());

            switch (dto.getIndTipoCampo()) {
                case 0: // texto
                    /*
                     * En este caso no importa el contenido
                     */
                    break;
                case 1: // combo
                    valoresCombo = dto.getValores();

                    for (ItemDTO<String> valor : valoresCombo) {
                        if (StringUtils.equalsIgnoreCase(valor.getValue(), dto.getDefecto())) {
                            valorComboEncontrado = true;
                            break;
                        }
                    }

                    if (Boolean.FALSE.equals(valorComboEncontrado)) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ATRIBUTOS_DEFECTO_NO_VALIDO));
                    }
                    break;
                case 2: // fecha
                    if (StringUtils.equalsIgnoreCase(dto.getDefecto(), "SYSDATE")) {
                        dto.setDefecto(dto.getDefecto().toUpperCase());
                    } else {
                        try {
                            dto.setDefecto(sdfDDMMYYYY.format(sdfDDMMYYYY.parse(dto.getDefecto())));
                        } catch (Exception e) {
                            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ATRIBUTOS_DEFECTO_NO_VALIDO));
                        }
                    }

                    break;
                default:
                    dto.setDefecto(null);
                    break;
            }
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATRIBUTOS_CC_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }
}
