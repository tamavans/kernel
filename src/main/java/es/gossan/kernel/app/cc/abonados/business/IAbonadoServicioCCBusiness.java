package es.gossan.kernel.app.cc.abonados.business;

import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoServicioCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAbonadoServicioCCBusiness extends IBasicBusiness<AbonadoServicioCCDTO, AbonadoServicioCCMapper> {

    /**
     * Obtiene el listado de servicios de un abonado que estan vigentes
     */
    List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(AbonadoServicioCCDTO dto) throws RuleException, BusinessException;

    /**
     * Realiza al suspensión del aboando en el periodo indicado
     * 
     * @param dto
     *            será obligatorios el id abonado, fecha desde y fecha hasta.
     * @throws RuleException
     *             si llegan los datos obligatorios informados o la fecha hasta es inferior a desde
     * @throws BusinessException
     *             si no se informa el código de abonado o se produce un error interno.
     */
    void altaSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException;

    void altaSuspension(List<AbonadoServicioCCDTO> list) throws RuleException, BusinessException, ApiException;

    void eliminarSuspensionesVigenteYFuturas(AbonadoServicioCCDTO dto) throws BusinessException;

    void cerrarSuspension(AbonadoServicioCCDTO dto) throws BusinessException;

    void actualizarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException;

    /**
     * devuelve la lista de suspensiones dado un codigo de abonado
     */
    List<AbonadoServicioCCDTO> buscarSuspension(AbonadoServicioCCDTO dto) throws BusinessException;

    void eliminarSuspension(AbonadoServicioCCDTO dto) throws RuleException, BusinessException, ApiException;

    /**
     * devuelve todos los servicios del abonado vigentes y no vigentes.
     */
    List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(AbonadoServicioCCDTO dto) throws BusinessException;

    Long validarBonificaionOnly(AbonadoServicioCCDTO dto) throws BusinessException;

    void deleteServiciosNoVinculados(AbonadoServicioCCDTO dto) throws BusinessException;

    Long obtenerCiclosPendientes(AbonadoServicioCCDTO dto) throws BusinessException;

    /**
     * elimina las suspensiones de un abonado
     */
    void eliminarSuspensiones(AbonadoServicioCCDTO dto) throws BusinessException;

    List<AbonadoServicioCCDTO> findBasic(AbonadoServicioCCDTO dto) throws BusinessException;

    List<AbonadoServicioCCDTO> findRequiredServices(AbonadoServicioCCDTO dto) throws BusinessException;

    Date getDefaultFecHasta(AbonadoServicioCCDTO dto) throws BusinessException, ApiException;
}
