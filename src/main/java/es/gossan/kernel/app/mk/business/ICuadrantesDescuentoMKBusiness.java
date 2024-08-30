package es.gossan.kernel.app.mk.business;

import java.util.List;

import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.kernel.app.mk.mapper.CuadrantesDescuentoMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface ICuadrantesDescuentoMKBusiness extends IBasicBusiness<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKMapper> {

    List<String> obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException;

    List<String> obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException;

    void eliminarPorServicio(CuadrantesDescuentoMKDTO dto) throws BusinessException;
}
