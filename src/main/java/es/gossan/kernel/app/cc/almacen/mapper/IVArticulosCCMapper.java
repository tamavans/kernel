package es.gossan.kernel.app.cc.almacen.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface IVArticulosCCMapper extends BaseMapperInterface<IVArticulosCCDTO> {

    Integer exists(IVArticulosCCDTO criteria) throws GossanMapperException, SQLException;

    List<IVArticulosCCDTO> getComboAll() throws GossanMapperException, SQLException;

    Integer existsMarcaModelo(IVArticulosCCDTO criteria) throws GossanMapperException, SQLException;

    IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws GossanMapperException, SQLException;

    List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws GossanMapperException, SQLException;

    Integer enUso(IVArticulosCCDTO criteria) throws GossanMapperException, SQLException;

    IVArticulosCCDTO getByIdMin(IVArticulosCCDTO dto) throws GossanMapperException, SQLException;
}
