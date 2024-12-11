package es.gossan.kernel.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadoPaqueteRelacionados;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface AbonadosCCMapper extends BaseMapperInterface<AbonadosCCDTO> {
    /**
     * Obtiene el siguiente valor de la secuencia de clientes.
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    long nextId() throws SQLException, GossanMapperException;

    /**
     * Busqueda avanzada de abonados.
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadosCCDTO> findFineGranular(AbonadosCCDTO criteria) throws SQLException, GossanMapperException;

    /**
     * marca con baja lógica aquellas versiones del abonado que esten vigentes en la fecha baja.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    int bajaLogica(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * temporal mientras están las dos versiones, borrar en el futuro
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    int bajaLogicaCodSec(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Borra todas la vigencias superiorres a al fecha de baja
     * 
     * @param dto
     *            obligatorio id y codSec
     * @throws SQLException
     * @throws GossanMapperException
     */
    int deletePostBajaLogica(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * devuelve el número de versiones posteriores a la fecha de baja
     * 
     * @param dto
     *            obligatorio informar id y fecBaja
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long consultaVersionesAbonadoPostFecBaja(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve null si no esta vigente el abonado en la fecha indicada y el codsec si lo encuentra.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long consultaAbonadoVigenteFecBaja(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Anula la baja del abonado, marcando la fecha baja a null y fecha hasta.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    int anularBajaAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    int cambiarAbonadoCliente(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long consultaDireccionAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    int acutalizarDireccionCambioCliente(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> obtenerHistoricoAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> obtenerAbonadosCombo(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    // Deletes para eliminar todas las referencias al abonado.
    void eliminarReferenciasStock(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteBIAbonadoServicios(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteBIAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    @Deprecated
    void deleteQEOperaciones(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadosOBS(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoServicios(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoConumoMinimo(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteDireccionAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoCargosExtra(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteDescuentoTarifario(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoAtributo(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void eliminarReferenciasIncidencias(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> costeTotalPaqueteActual(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> costeTotalPaqueteUltimoCodSec(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    // devuelve 1 o mayor si el cliente asocido al abonado está en baja. en otro caso 0
    Long abonadoConClienteBaja(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    // Devuelve 1 o mayor que 1 si el txtTerminal
    Long existeTxtTerminal(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long existeTxtTerminalMismocliente(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long consultaSecEnBIAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void updateLockStatus(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Date obtenerFecDesdeInicial(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void refreshToken(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void desinstalarAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> obtenerAbonadosPlantarifario(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<Long> obtenerTodoServiciosOpcionales(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void actualizarAboandoIPTV(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long comprobarLlamadasAntesDeBorrar(AbonadosCCDTO cliente) throws SQLException, GossanMapperException;

    AbonadosCCDTO getMinimalById(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<String> descuentosAbonado(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<String> descuentosAbonadoCompatible(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<String> obtenerAbonadosTelefonos(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long obtenerCodSec(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long obtenerCodCliente(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> getChilds(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoPaqueteRelacionados> abonadosConPaquetesRelacinados(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long obtenerDominio(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    void updateMigraManual(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    Long countSubscriberByCustomer(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> searchByCustomerAndTxtTerminal(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> findByListId4OMV(List<Long> list) throws SQLException, GossanMapperException;

    Long existe(AbonadosCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosCCDTO> findBasic(AbonadosCCDTO dto) throws SQLException, GossanMapperException;
}
