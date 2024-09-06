package es.gossan.kernel.app.ra.llamadas.business;

import java.util.List;

import es.gossan.kernel.app.ra.llamadas.mapper.LlamadaRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ILlamadaRABusiness extends IBasicBusiness<LlamadaRADTO, LlamadaRAMapper> {

    void cambiarAbonadoCliente(LlamadaRADTO dto) throws BusinessException;

    List<LlamadaRADTO> llamadasDeAyerPorOperador(LlamadaRADTO dto) throws BusinessException;

    List<LlamadaRADTO> llamadasTotalesMesPorOperador(LlamadaRADTO dto) throws BusinessException;

    List<LlamadaRADTO> numLlamadasPorCarrierMesCurso() throws BusinessException;

    List<LlamadaRADTO> minNumLlamadasPorCarrierMesAnterior() throws BusinessException;

    List<LlamadaRADTO> findOMV(LlamadaRADTO dto) throws RuleException, BusinessException;

}