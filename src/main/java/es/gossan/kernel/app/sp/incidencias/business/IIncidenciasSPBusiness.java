package es.gossan.kernel.app.sp.incidencias.business;

import java.util.List;

import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasSPBusiness extends IBasicBusiness<IncidenciasSPDTO, IncidenciasSPMapper> {

    /***
     * obtiene el lisatdo de incidencias pendiente dado un cliente / abonado o ambos.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<IncidenciasSPDTO> incidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(IncidenciasSPDTO dto) throws BusinessException;

    Long tieneIncidencias(IncidenciasSPDTO dto) throws BusinessException;

    Long tieneIncidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException;

    void updateAbono(IncidenciasSPDTO dto) throws BusinessException;
}