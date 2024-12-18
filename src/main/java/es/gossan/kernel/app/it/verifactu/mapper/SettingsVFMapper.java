package es.gossan.kernel.app.it.verifactu.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.it.verifactu.SettingVFDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface SettingsVFMapper extends BaseMapperInterface<SettingVFDTO> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    SettingVFDTO getLast(SettingVFDTO dto) throws GossanMapperException, SQLException;

    /**
     * @return Los CIF que tienen aplicados alguna configuración.
     */
    List<SettingVFDTO> getDistinctIdEmisorFactura() throws GossanMapperException, SQLException;
}
