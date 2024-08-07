package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PeriodosBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PeriodosBIMapper extends BaseMapperInterface<PeriodosBIDTO> {

    Long findPeriodoCliente(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Buscamos el primer periodo no facturado, para que se le facture inmediatamente
     * 
     * @param dto
     *            PeriodosBIDTO
     * @return primer periodo no facturable
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long obtenerPrimerPeriodoNoFacturado(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Obtiene el periodo máximo para un codigo de ciclo.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Date obtenerFechaMaximaPeriodo(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Obtener periodos para las alarmas, será necesario informar el codigo de cliente.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    PeriodosBIDTO obtenerPeriodoAlarma(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve la lista de periodos que están en ra_acumulado por cod_cliente y abonado.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<PeriodosBIDTO> obtenerPeriodosEnRAPorClientes(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    List<PeriodosBIDTO> obtenerPeriodosPendienteCliente(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    List<PeriodosBIDTO> obtenerPeriodoActualCiclo(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    List<PeriodosBIDTO> obtenerPeriodoActual(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * devuelve el siguiente periodo que tiene pendiente de crear, (el siguiente no creado en bi_clientes)
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    PeriodosBIDTO obtenerSiguientePeriodoCliente(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * devuelve el siguiente periodo que va a facturar cliente.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    PeriodosBIDTO obtenerSiguientePeriodoAFacturarCliente(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    List<PeriodosBIDTO> obtenerPeriodoFechaCliente(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<PeriodosBIDTO> obtenerPeriodosClienteFecDesde(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el listado de codPeriodos para la fecha indicada
     * 
     * @param dto
     * @return Lista de códigos de periodo
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<Long> obtenerPeriodosFecha(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    List<PeriodosBIDTO> obtenerPeriodoMes(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

    List<Long> obtenerPeriodosRangoFechas(PeriodosBIDTO dto) throws SQLException, GossanMapperException;

}