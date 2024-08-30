package es.gossan.kernel.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface CuadrantesDescuentoMKMapper extends BaseMapperInterface<CuadrantesDescuentoMKDTO> {

    List<String> obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO dto) throws SQLException, GossanMapperException;

    List<String> obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorServicio(CuadrantesDescuentoMKDTO dto) throws SQLException, GossanMapperException;
}
