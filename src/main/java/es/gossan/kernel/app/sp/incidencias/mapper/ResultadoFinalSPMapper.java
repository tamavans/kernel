package es.gossan.kernel.app.sp.incidencias.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.ResultadoFinalSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ResultadoFinalSPMapper extends BaseMapperInterface<ResultadoFinalSPDTO> {

    Long existe(ResultadoFinalSPDTO dto) throws GossanMapperException, SQLException;

    Integer erasable(ResultadoFinalSPDTO criteria) throws GossanMapperException, SQLException;
}