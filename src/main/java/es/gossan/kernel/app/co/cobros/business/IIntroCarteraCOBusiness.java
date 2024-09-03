package es.gossan.kernel.app.co.cobros.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.app.co.cobros.mapper.IntroCarteraCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIntroCarteraCOBusiness extends IBasicBusiness<IntroCarteraCODTO, IntroCarteraCOMapper> {

    /**
     * Obtiene los códigos de incidencia para un numFactInterno
     * 
     * @param dto
     * @return
     * @throws BusinessException
     * @throws ApiException
     */
    List<IntroCarteraCODTO> obtenerCodIncidencias(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    /**
     * dado el codigo interno de la factura devuelve el importe del pago junto con el codigo de cliente y el numero de factura
     * 
     * @param dto
     *            dto.factura.id será obligatorio.
     * @return
     * @throws ApiException
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IntroCarteraCODTO> obtenerDatosPago(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    /**
     * Actualiza el codIncidencia
     * 
     * @param dto
     * @throws BusinessException
     * @throws ApiException
     */
    void updateIncidencia(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    Long obtenerIndDesaplicado(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    void updateIntroCarteraDesplicar(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    /**
     * Asigna la caja a la que pertenece le cobro.
     * 
     * @param dto
     * @throws BusinessException
     * @throws ApiException
     */
    void actualizarCaja(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    List<Double> obtenerImporteIncidencia(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    void updateCambioFactura(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    void updateRefinanciacion(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    void addCargo(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    void fixTxtObsDesaplicado(IntroCarteraCODTO dto) throws BusinessException, ApiException;

    Long totalMovimientos() throws BusinessException;

    List<IntroCarteraCODTO> findPagoRemesa(IntroCarteraCODTO dto) throws BusinessException, ApiException;

}