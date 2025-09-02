package es.gossan.kernel.app.mk.business;

import java.util.List;

import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.v2.IBasicBusiness;

public interface ICuadrantesDescuentoMKBusiness extends IBasicBusiness<CuadrantesDescuentoMKDTO, CuadrantesDescuentoMKDTO> {

    List<String> obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException;

    List<String> obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO dto) throws BusinessException;

    void eliminarPorServicio(CuadrantesDescuentoMKDTO dto) throws BusinessException;
}
