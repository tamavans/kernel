package es.gossan.kernel.app.cc.abonados.business;

import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoAtributoCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAbonadoAtributoCCBusiness extends IBasicBusiness<AbonadoAtributoCCDTO, AbonadoAtributoCCMapper> {

    AbonadoAtributoCCDTO persistir(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException, ApiException;

    List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException;

    void deleteAllByAttrib(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException;

    List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException;

    List<AbonadoAtributoCCDTO> obtenerContratosPortabilidadesMasMovil() throws BusinessException;
}