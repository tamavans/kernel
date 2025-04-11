package es.gossan.kernel.app.it.verifactu.mapper;

import java.sql.SQLException;
import java.util.List;

import org.springframework.lang.Nullable;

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
     * Devuelve las comunicaciones pendientes de comunicar de una empresa.
     * 
     * @return Lista de comunicaciones a comunicar de una empresa.
     */
    List<ComunicacionVFDTO> forComunicar(ComunicacionVFCriteriaDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Devuelve las comunicaciones pendientes de procesar de una empresa.
     * 
     * @return Lista de comunicaciones pendientes de procesar de una empresa.
     */
    List<ComunicacionVFDTO> forProcesarRespuesta(ComunicacionVFCriteriaDTO criteria) throws GossanMapperException, SQLException;
}
