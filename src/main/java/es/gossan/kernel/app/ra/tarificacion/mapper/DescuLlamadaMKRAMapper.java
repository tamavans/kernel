package es.gossan.kernel.app.ra.tarificacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface DescuLlamadaMKRAMapper extends BaseMapperInterface<DescuLlamadaMKRADTO> {

    List<String> obtenerPrefijos() throws SQLException, GossanMapperException;
}