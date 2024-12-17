package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ViewFacturaBIMapper extends BaseMapperInterface<ViewFacturaBIDTO> {

    List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws SQLException, GossanMapperException;
}