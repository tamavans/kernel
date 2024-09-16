package es.gossan.kernel.app.sp.pda.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.sp.pda.GeoPositionPDASPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface GeoPositionPDASPMapper extends BaseMapperInterface<GeoPositionPDASPDTO> {

    List<Date> comboFecha(GeoPositionPDASPDTO dto) throws GossanMapperException, SQLException;

    List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws GossanMapperException, SQLException;
}