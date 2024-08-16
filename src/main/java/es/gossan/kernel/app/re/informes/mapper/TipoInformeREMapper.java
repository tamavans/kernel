package es.gossan.kernel.app.re.informes.mapper;

import java.sql.SQLException;

import es.gossan.common.dto.app.re.informes.TipoInformeREDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface TipoInformeREMapper extends BaseMapperInterface<TipoInformeREDTO> {

    Integer exists(TipoInformeREDTO criteria) throws GossanMapperException, SQLException;

    Integer erasable(TipoInformeREDTO criteria) throws GossanMapperException, SQLException;
}
