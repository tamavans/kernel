package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.Date;
import java.util.List;

import es.gossan.kernel.app.ra.llamadas.mapper.AnomaliaRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAnomaliaRABusiness extends IBasicBusiness<AnomaliaRADTO, AnomaliaRAMapper> {

    void crearAnomaliaCliente(AnomaliaRADTO dto) throws BusinessException;

    void prepararRetasa(AnomaliaRADTO dto) throws BusinessException;

    int prepararRetasaPorBloques(AnomaliaRADTO dto) throws BusinessException;

    Date findIniLlamada(AnomaliaRADTO dto) throws BusinessException;

    Long consultaTotalAnomalias(AnomaliaRADTO dto) throws BusinessException;

    List<AnomaliaRADTO> obtenerCarriers(AnomaliaRADTO dto) throws BusinessException;

    List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException;

}