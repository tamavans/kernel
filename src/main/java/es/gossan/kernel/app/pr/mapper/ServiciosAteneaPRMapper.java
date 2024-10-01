package es.gossan.kernel.app.pr.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.pr.ServiciosAteneaPRDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ServiciosAteneaPRMapper extends BaseMapperInterface<ServiciosAteneaPRDTO> {

    List<ServiciosAteneaPRDTO> findByPackage(Long codPackage) throws GossanMapperException, SQLException;
}
