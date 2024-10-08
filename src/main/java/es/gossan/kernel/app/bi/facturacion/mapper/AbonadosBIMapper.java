package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AbonadosBIMapper extends BaseMapperInterface<AbonadosBIDTO> {

    void modificarFacturaInmediata(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void cambiarAbonadoCliente(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void baja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void deletePostBajaLogica(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long consultaAbonadoVigenteFecBaja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long maxCodSec(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void modificarFechaHasta(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void anularBaja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long versiones(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long facturado(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorDesinstalacion(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarAbonadosDescTarif(AbonadosBIDTO dto) throws SQLException, GossanMapperException;
}
