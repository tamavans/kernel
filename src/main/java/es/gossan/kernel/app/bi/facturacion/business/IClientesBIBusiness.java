package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ClientesBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IClientesBIBusiness extends IBasicBusiness<ClientesBIDTO, ClientesBIMapper> {

    /**
     * Marca a no facturado el cliente con codigo de periodo y ciclo dentro de la fecha desde.
     */
    void marcarClienteNoFacturado(ClientesBIDTO dto) throws BusinessException;

    void updateDir(ClientesBIDTO dto) throws BusinessException;

    void duplicarCliente(ClientesBIDTO dto) throws BusinessException;

    void generarPeriodosClienteAltaAbonado(ClientesBIDTO dto) throws BusinessException, ApiException;

    void generarPeriodosClienteCambioAbonado(ClientesBIDTO dto) throws BusinessException;

    /**
     * Comprueba que el cliente dado un periodo haya sido facturado
     * 
     * @param dto
     *            Periodo y código de cliente serán datos obligatorios.
     * @return 0 si no facturado o no encontrado, 1 o más si ha sido facturado
     */
    Long comprobarClientePeriodoFacturado(ClientesBIDTO dto) throws BusinessException;

    List<ClientesBIDTO> findBasic(ClientesBIDTO dto) throws BusinessException;

    boolean estaFacturadoElPeriodoActual(ClientesBIDTO dto) throws BusinessException;

}