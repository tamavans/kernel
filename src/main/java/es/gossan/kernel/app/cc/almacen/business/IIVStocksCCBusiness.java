package es.gossan.kernel.app.cc.almacen.business;

import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IIVStocksCCBusiness extends IBasicBusiness<IVStocksCCDTO, IVStocksCCMapper> {

    public Double calcularTotal(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos asignados.
     * 
     * @param dto
     * @return
     */
    public Double calcularAsignados(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos libres.
     * 
     * @param dto
     * @return
     */
    public Integer calcularLibres(IVStocksCCDTO dto) throws BusinessException;

    /**
     * Devuelve el número total de equipos sin referencia.
     * 
     * @param dto
     * @return
     */
    public Integer calcularSinReferencia(IVStocksCCDTO dto) throws BusinessException;
}
