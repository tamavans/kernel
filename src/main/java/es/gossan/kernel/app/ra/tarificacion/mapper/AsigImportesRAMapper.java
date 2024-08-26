package es.gossan.kernel.app.ra.tarificacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface AsigImportesRAMapper extends BaseMapperInterface<AsigImportesRADTO> {

    List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws GossanMapperException, SQLException;

    void modifyAll(List<AsigImportesRADTO> dtoList) throws BusinessException, RuleException, ApiException;
}