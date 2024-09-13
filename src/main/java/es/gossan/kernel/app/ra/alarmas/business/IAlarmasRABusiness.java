package es.gossan.kernel.app.ra.alarmas.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.app.ra.alarmas.mapper.AlarmasRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAlarmasRABusiness extends IBasicBusiness<AlarmasRADTO, AlarmasRAMapper> {

    List<AlarmasRADTO> obtenerAlarmasSMS(AlarmasRADTO dto) throws BusinessException;

    List<AlarmasRADTO> obtenerAvisosPendientes() throws BusinessException;

    /**
     * actualiza las alarmas durante el proceso de envío, si boolejecutado es 0 o 3
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateProcesoEnvioAlarmaCliente(AlarmasRADTO dto) throws BusinessException;

    /**
     * actualiza las alarmas durante el proceso de envío, si boolejecutado es 1
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateProcesoEnvioAlarma(AlarmasRADTO dto) throws BusinessException;

    /**
     * devuelve las alarmas pendientes de envío.
     * 
     * @return
     * @throws BusinessException
     */
    List<AlarmasRADTO> obtenerAlamarmas4ProcesoEnvio(AlarmasRADTO dto) throws BusinessException;

    void borrarBaja(AlarmasRADTO dto) throws BusinessException;
}