package es.gossan.kernel.app.cc.almacen.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IVStocksAtributosCCMapper extends BaseMapperInterface<IVStocksAtributosCCDTO> {

    /**
     * Localiza todos los equipos libres para un articulo.
     */
    List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Obtener el código máximo de secuencia para su posterior actualización en el movimiento de almacen a almacen
     */
    void updateAlmacenAlmacen(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Realiza la busqueda y devuelve txtTErminal del abonado
     */
    List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

    List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;
}
