package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;

public interface EmpresaBIMapper extends BaseMapperInterface<EmpresaBIDTO> {
    Long exists(EmpresaBIDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(EmpresaBIDTO dto) throws GossanMapperException, SQLException;
}
