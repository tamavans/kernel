package es.gossan.kernel.app.ge.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ProductoGEMapper extends BaseMapperInterface<ProductoGEDTO> {

    Long existenProductosNombre(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosServicios(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosPaquetes(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosPlanTarif(ProductoGEDTO dto) throws SQLException, GossanMapperException;

    Long existenProductosConcepto(ProductoGEDTO dto) throws SQLException, GossanMapperException;

}