package es.gossan.kernel.app.mk.business;

import java.util.List;

import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.kernel.app.mk.mapper.PaqueteServicioMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IPaqueteServicioMKBusiness extends IBasicBusiness<PaqueteServicioMKDTO, PaqueteServicioMKMapper> {

    void modifyAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException, ApiException;

    void createAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException, ApiException;

    void borrarPorPaquete(PaqueteServicioMKDTO dto) throws BusinessException, ApiException;

    List<PaqueteServicioMKDTO> findByAbonadoPackages(PaqueteServicioMKDTO dto) throws BusinessException, ApiException;

    void borrarPorPaqueteServicio(PaqueteServicioMKDTO dto) throws BusinessException, ApiException;
}
