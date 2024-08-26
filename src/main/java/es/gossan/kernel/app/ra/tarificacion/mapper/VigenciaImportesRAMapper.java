package es.gossan.kernel.app.ra.tarificacion.mapper;

import java.sql.SQLException;
import java.util.Date;

import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface VigenciaImportesRAMapper extends BaseMapperInterface<VigenciaImportesRADTO> {

    Date findExportar(VigenciaImportesRADTO dto) throws GossanMapperException, SQLException;
}