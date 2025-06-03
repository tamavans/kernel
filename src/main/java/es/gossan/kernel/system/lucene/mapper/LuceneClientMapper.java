package es.gossan.kernel.system.lucene.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface LuceneClientMapper {

    List<ClienteCCDTO> find(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> findAbonados(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoArticuloCCDTO> findAbonadosArticulos(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    List<DireccionClienteCCDTO> findDirecciones(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    List<IVStocksAtributosCCDTO> findStocksAtributos(ClienteCCDTO dto) throws SQLException, GossanMapperException;

}
