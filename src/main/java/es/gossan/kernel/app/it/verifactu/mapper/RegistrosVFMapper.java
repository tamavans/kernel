package es.gossan.kernel.app.it.verifactu.mapper;

import java.sql.SQLException;
import java.util.List;

import org.springframework.lang.Nullable;

import es.gossan.common.dto.app.it.verifactu.RegistroVFCriteriaDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.v2.BaseMapperInterface;

public interface RegistrosVFMapper extends BaseMapperInterface<RegistroVFDTO, RegistroVFCriteriaDTO> {

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return El último registro existente, {@code null} si no existe registros.
     */
    @Nullable
    RegistroVFDTO getLast(RegistroVFDTO dto) throws GossanMapperException, SQLException;

    /**
     * @param dto
     *            Permite aplicar filtros.
     * @return La primera configuración realizada.
     */
    RegistroVFDTO getFirst(RegistroVFDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve hasta 1000 registros pendientes de comunicar para una empresa y proceso.
     * 
     * @param dto
     *            Registro para informar la empresa y proceso.
     * @return Lista de registros a comunicar.
     */
    List<RegistroVFDTO> forComunicar(RegistroVFDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve siguiente valor de la secuencia asociado a los registro.
     * 
     * @return Siguiente valor.
     */
    Long getNextSequenceValue() throws GossanMapperException, SQLException;

    /**
     * Lista de registro para mostrar en pantalla con información adicional de las propiedades de tipo objecto.
     * 
     * @param dto
     *            Registro para filtrar el resultado
     * @return Lista de registros.
     */
    List<RegistroVFDTO> view(RegistroVFDTO dto) throws GossanMapperException, SQLException;

    /**
     * @return Listado de registros para incluir en el resumen de eventos de Verifactu.
     */
    List<RegistroVFDTO> getRegistrosResumen(RegistroVFDTO dto) throws GossanMapperException, SQLException;

}
