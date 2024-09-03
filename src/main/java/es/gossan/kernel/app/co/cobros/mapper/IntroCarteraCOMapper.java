package es.gossan.kernel.app.co.cobros.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IntroCarteraCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IntroCarteraCOMapper extends BaseMapperInterface<IntroCarteraCODTO> {
    /**
     * obtenerCodIncidencias
     * 
     * @param intro
     * @return
     */
    List<IntroCarteraCODTO> obtenerCodIncidencias(IntroCarteraCODTO dto) throws GossanMapperException, SQLException;

    /**
     * dado el codigo interno de la factura devuelve el importe del pago junto con el codigo de cliente y el numero de factura
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IntroCarteraCODTO> obtenerDatosPago(IntroCarteraCODTO dto) throws GossanMapperException, SQLException;

    /**
     * Actualiza el codigo de incidencia.
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateIncidencia(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * Actualiza el codigo de la cabecera de caja y el usuario.
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void actualizarCaja(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * Obtiene el ind desaplicado El codIntroCartera será obligatorio.
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long obtenerIndDesaplicado(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * Actualiza los valores FEC_DESAPLICACION, Ind_desaplicado y txt_observaciones
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateIntroCarteraDesplicar(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el listado de introcartera
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    /**
     * Dado un código de incidencia devuelve el importe del haber.
     * 
     * @param dto
     *            será obligatorio informar el código de incidencia.
     * @return devuelve el importe haber dado el codigo de incidencia
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<Double> obtenerImporteIncidencia(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    void updateCambioFactura(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    void updateRefinanciacion(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    void addCargo(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    void fixTxtObsDesaplicado(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

    Long totalMovimientos() throws SQLException, GossanMapperException;

    List<IntroCarteraCODTO> findPagoRemesa(IntroCarteraCODTO dto) throws SQLException, GossanMapperException;

}