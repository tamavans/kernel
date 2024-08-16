package es.gossan.kernel.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.sp.incidencias.MensajesSPDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface MensajesSPMapper extends BaseMapperInterface<MensajesSPDTO> {

    Integer exists(MensajesSPDTO criteria) throws GossanMapperException, SQLException;

}
