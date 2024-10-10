package es.gossan.kernel.app.cc.almacen.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IVStocksCCMapper extends BaseMapperInterface<IVStocksCCDTO> {

    public Integer exsist(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve el número total de equipos.
     * 
     * @param dto
     * @return
     */
    public Integer calcularTotal(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve el número total de equipos asignados.
     * 
     * @param dto
     * @return
     */
    public Integer calcularAsignados(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve el número total de equipos libres.
     * 
     * @param dto
     * @return
     */
    public Integer calcularLibres(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve el número total de equipos sin referencia.
     * 
     * @param dto
     * @return
     */
    public Integer calcularSinReferencia(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve el número máximo de secuencia.
     * 
     * @param dto
     * @return
     */
    public Integer calcularSeqMaxima(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve el número máximo de entradas.
     * 
     * @param dto
     *            informar el codigo de articulo y codigo almacen
     * @return suma total de todos los articulos que han entrado en el almacen.
     */
    public Double calcularEntradasTotales(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve el número máximo de salidas.
     * 
     * @param dto
     *            informar el codigo de articulo y codigo almacen
     * @return suma total de todos los articulos que han salido en el almacen.
     */
    public Double calcularSalidasTotales(IVStocksCCDTO dto) throws GossanMapperException, SQLException;

    /**
     * 
     * @param dto
     * @return Devuelve el total de entradas al almacen sin contar con el proveedor.
     * @throws GossanMapperException
     * @throws SQLException
     */
    public Double calcularEntradasTotalesMenosProveedor(IVStocksCCDTO dto) throws GossanMapperException, SQLException;
}
