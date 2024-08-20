package es.gossan.kernel.app.cc.almacen.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IVAlmacenCCMapper extends BaseMapperInterface<IVAlmacenCCDTO> {

    Integer exists(IVAlmacenCCDTO criteria) throws GossanMapperException, SQLException;

    List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(IVAlmacenCCDTO criteria) throws GossanMapperException, SQLException;

    Integer enUso(IVAlmacenCCDTO dto) throws GossanMapperException, SQLException;
}
