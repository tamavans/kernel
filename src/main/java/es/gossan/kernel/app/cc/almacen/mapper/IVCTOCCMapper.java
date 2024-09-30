package es.gossan.kernel.app.cc.almacen.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IVCTOCCMapper extends BaseMapperInterface<IVCTOCCDTO> {

    Integer consultaReferencia(IVCTOCCDTO dto) throws SQLException, GossanMapperException;

    Integer enUso(IVCTOCCDTO dto) throws SQLException, GossanMapperException;

    Integer equiposDisponibles() throws SQLException, GossanMapperException;

    List<IVCTOCCDTO> findAvailable(IVCTOCCDTO dto) throws SQLException, GossanMapperException;
}
