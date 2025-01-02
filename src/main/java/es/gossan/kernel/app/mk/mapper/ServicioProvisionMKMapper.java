package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.mk.comercial.ServicioProvisionMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ServicioProvisionMKMapper extends BaseMapperInterface<ServicioProvisionMKDTO> {

    List<ServicioProvisionMKDTO> findByPaquetes(ServicioProvisionMKDTO dto) throws SQLException, GossanMapperException;
}