package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface GRPServicioConceptoMapper extends BaseMapperInterface<GRPServicioConceptoDTO> {

    List<GRPServicioConceptoDTO> obtenerIntervalo(GRPServicioConceptoDTO dto) throws SQLException, GossanMapperException;

    void actualizarUltima(GRPServicioConceptoDTO dto) throws SQLException, GossanMapperException;
}