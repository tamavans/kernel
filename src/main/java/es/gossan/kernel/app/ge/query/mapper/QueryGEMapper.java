package es.gossan.kernel.app.ge.query.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface QueryGEMapper extends BaseMapperInterface<QueryGEDTO> {

    Long obtenerOrdenMaximo(QueryGEDTO dto) throws SQLException, GossanMapperException;

    List<String> permisosQuerys() throws SQLException, GossanMapperException;
}