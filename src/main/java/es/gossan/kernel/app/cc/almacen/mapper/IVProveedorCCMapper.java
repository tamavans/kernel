package es.gossan.kernel.app.cc.almacen.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IVProveedorCCMapper extends BaseMapperInterface<IVProveedorCCDTO> {

    Integer exists(IVProveedorCCDTO criteria) throws GossanMapperException, SQLException;

    Integer enUso(IVProveedorCCDTO dto) throws GossanMapperException, SQLException;

}
