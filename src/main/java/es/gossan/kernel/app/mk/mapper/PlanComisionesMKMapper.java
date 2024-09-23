package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.mk.comercial.PlanComisionesMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface PlanComisionesMKMapper extends BaseMapperInterface<PlanComisionesMKDTO> {

    Integer enUso(PlanComisionesMKDTO dto) throws GossanMapperException, SQLException;
}
