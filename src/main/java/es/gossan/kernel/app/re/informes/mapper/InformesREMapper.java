package es.gossan.kernel.app.re.informes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface InformesREMapper extends BaseMapperInterface<InformesREDTO> {

    Integer exists(InformesREDTO criteria) throws GossanMapperException, SQLException;

    Integer erasable(InformesREDTO criteria) throws GossanMapperException, SQLException;

    void anadirPermiso(InformesREDTO dto) throws GossanMapperException, SQLException;

    List<String> listarPermisos() throws GossanMapperException, SQLException;
}
