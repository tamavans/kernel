package es.gossan.kernel.app.ge.data.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.ge.data.mapper.ProductoGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProductoGEBusiness extends AdapterBasicBusiness<ProductoGEDTO, ProductoGEMapper> implements IProductoGEBusiness {

    private static final long serialVersionUID = 6383644347477393184L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ProductoGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_MANAGER_PRODUCT_EMPTY_NAME));
        }
        Long existe = existenProductosNombre(dto);
        if (existe != null && existe > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_MANAGER_PRODUCT_VALID_NAME));
        }
    }

    @Override
    protected void beforeModify(ProductoGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_MANAGER_PRODUCT_EMPTY_NAME));
        }
        Long existe = existenProductosNombre(dto);
        if (existe != null && existe > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_MANAGER_PRODUCT_VALID_NAME));
        }
    }

    @Override
    protected void beforeDelete(ProductoGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        Long existeconceptos = existenProductosConcepto(dto);
        Long existePaquete = existenProductosPaquetes(dto);
        Long existeServicios = existenProductosServicios(dto);
        Long existePlantarif = existenProductosPlanTarif(dto);

        if ((existeconceptos != null && existeconceptos > 0) || (existePaquete != null && existePaquete > 0)
                || (existeServicios != null && existeServicios > 0) || (existePlantarif != null && existePlantarif > 0)) {
            // El producto no se puede borrar porque es usado en {0} paquetes, {1} servicios, {2} plan tarifarios, {3} conceptos.
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_MANAGER_PRODUCT_VALID_ERESABLE,
                    existePaquete != null ? String.valueOf(existePaquete.longValue()) : "0",
                    existeServicios != null ? String.valueOf(existeServicios.longValue()) : "0",
                    existePlantarif != null ? String.valueOf(existePlantarif.longValue()) : "0",
                    existeconceptos != null ? String.valueOf(existeconceptos.longValue()) : "0"));
        }

    }

    @Override
    public Long existenProductosNombre(ProductoGEDTO dto) throws BusinessException {
        try {
            return getDao().existenProductosNombre(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }

    @Override
    public Long existenProductosServicios(ProductoGEDTO dto) throws BusinessException {
        try {
            return getDao().existenProductosServicios(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }

    @Override
    public Long existenProductosPaquetes(ProductoGEDTO dto) throws BusinessException {
        try {
            return getDao().existenProductosPaquetes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }

    @Override
    public Long existenProductosPlanTarif(ProductoGEDTO dto) throws BusinessException {
        try {
            return getDao().existenProductosPlanTarif(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }

    @Override
    public Long existenProductosConcepto(ProductoGEDTO dto) throws BusinessException {
        try {
            return getDao().existenProductosConcepto(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }
}