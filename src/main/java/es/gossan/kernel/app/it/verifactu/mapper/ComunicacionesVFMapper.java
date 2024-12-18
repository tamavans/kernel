package es.gossan.kernel.app.it.verifactu.mapper;

import java.sql.SQLException;
import java.util.List;

import javax.annotation.Nullable;

import es.gossan.common.dto.app.it.verifactu.ComunicacionVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.v2.BaseMapperInterface;

public interface ComunicacionesVFMapper extends BaseMapperInterface<ComunicacionVFDTO, ComunicacionVFCriteriaDTO> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La última configuración realizada.
     */
    @Nullable
    ComunicacionVFDTO getLast(ComunicacionVFCriteriaDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve las comunicaciones pendientes de comunicar.
     * 
     * @return Lista de comunicaciones a comunicar.
     */
    List<ComunicacionVFDTO> forComunicar() throws GossanMapperException, SQLException;

    List<ComunicacionVFDTO> find(ComunicacionVFCriteriaDTO criteria) throws GossanMapperException, SQLException;
}
