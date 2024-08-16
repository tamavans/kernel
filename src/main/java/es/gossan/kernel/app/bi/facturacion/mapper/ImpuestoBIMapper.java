package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;

public interface ImpuestoBIMapper extends BaseMapperInterface<ImpuestoBIDTO> {

    List<ImpuestoBIDTO> obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws SQLException, GossanMapperException;

    Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws SQLException, GossanMapperException;
}
