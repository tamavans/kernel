package es.gossan.kernel.app.pr.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.pr.FelixTemplatePRDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface FelixTemplatePRMapper extends BaseMapperInterface<FelixTemplatePRDTO> {
    void deleteAll(FelixTemplatePRDTO dto) throws GossanMapperException, SQLException;
}
