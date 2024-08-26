package es.gossan.kernel.app.ge.data.business;

import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.kernel.app.ge.data.mapper.ProductoGEMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IProductoGEBusiness extends IBasicBusiness<ProductoGEDTO, ProductoGEMapper> {

    Long existenProductosServicios(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosPaquetes(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosPlanTarif(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosConcepto(ProductoGEDTO dto) throws BusinessException;

    Long existenProductosNombre(ProductoGEDTO dto) throws BusinessException;
}