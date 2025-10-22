package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.bi.facturacion.NumFacturaBIDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.v2.BaseMapperInterface;

public interface NumFacturaBIMapper extends BaseMapperInterface<NumFacturaBIDTO, NumFacturaBIDTO> {

    NumFacturaBIDTO findByIdForUpdate(NumFacturaBIDTO criteria) throws GossanMapperException, SQLException;

}
