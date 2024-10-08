package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AbonadosServicioBIMapper extends BaseMapperInterface<AbonadosServicioBIDTO> {

    List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el listado de servicio por tipofacturación último codsec.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadosServicioBIDTO> serviciosParaRehabilitar(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    int existeServicioYNoBaja(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void updateRehabilitacionProrrateo(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosServicioBIDTO> findCCMatch(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void cerrarSuspension(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    Integer solapeDeFechasGenerico(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;
}
