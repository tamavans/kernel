package es.gossan.kernel.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AbonadosDescTarifCCMapper extends BaseMapperInterface<AbonadosDescTarifCCDTO> {

    List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws SQLException, GossanMapperException;
}