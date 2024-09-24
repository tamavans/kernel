package es.gossan.kernel.app.pr.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.pr.aeat.Libro340PRDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface Libro340PRMapper extends BaseMapperInterface<Libro340PRDTO> {

    Integer consultaSecuencia(Libro340PRDTO dto) throws SQLException, GossanMapperException;
}
