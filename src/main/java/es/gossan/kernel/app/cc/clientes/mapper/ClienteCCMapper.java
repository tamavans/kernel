package es.gossan.kernel.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio CcCliente.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ClienteCCMapper extends BaseMapperInterface<ClienteCCDTO> {
    /**
     * Obtiene el siguiente valor de la secuencia de clientes.
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    long nextId() throws SQLException, GossanMapperException;

    /**
     * Obtiene el siguiente valor de la secuencia de clientes.
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    long secuenceId() throws SQLException, GossanMapperException;

    /**
     * Actualiza el campo cod_tipoCliente del cliente padre. 1= tiene hijos, 0 = no tiene hijos. El oblitario inter informado los campos codClienteP y
     * codTipoCliente
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateSubnivel(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el historico dado un codigo de cliente.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteCCDTO> obtenerHistoricoCliente(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el listado jerarquico superior al nodo seleccionado
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteCCDTO> obtenerPadres(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve los nodos inferiores al nodo seleccionado.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteCCDTO> obtenerHijos(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /* metodos para eliminar un cliente del sistema, eliminan todas las relaciones con otras entidades de bases de datos * */
    void deleteIncidenciasPasos(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteIncidencias(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteBIAbonadoServicio(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void updateStocksAtributos4Del(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteBIAbonado(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteCargos(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonos(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteClientesDelegados(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteClientesDescuentos(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteFactura(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteFacturaSimulacion(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteBIClientes(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteRefRemesa(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    @Deprecated
    void deleteOperaciones(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoArticulo(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoOBS(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoServicio(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoDescTarif(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonadoConsumoMinimo(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteAbonado(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteDireccion(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteDireccionCliente(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteClienteAtributo(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteCartera(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteCancelado(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteIntroCartera(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    @Deprecated
    void deleteQEOperaciones(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteOrdenLista(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void deleteOrdenes(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    // FIN metodos eliminar clientes

    void updatePadreBajaLogica(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void updateBajaLogica(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    void updatePadreRehabilitar(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    Long nombreUnico(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    Integer existe(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    Long siguienteCliente(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    Long anteriorCliente(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    // cambio de cilco de cliente / abonado...
    void updateCambioCicloCCAbonado(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void updateCambioCicloBIAbonado(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void updateCambioCicloRAAcumulado(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void updateCambioCicloRALlamada(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void updateCambioCicloBICargos(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void updateCambioCicloCCCliente(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void updateCambioCicloBICliente(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void updateCambioCicloRAAlarmas(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<PeriodosBIDTO> obtenerPeriodoCliente(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    // fin ...

    List<Long> buscarNombreUnico(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    /**
     * Devuelve una lista de clientes que tienen asociados telefono1 en telefono1 o telefono2
     */
    List<Long> buscarTelefono1Unico(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    /**
     * Devuelve una lista de clientes que tienen asociados telefono2 en telefono1 o telefono2
     */
    List<Long> buscarTelefono2Unico(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<Long> buscarDNIUnico(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<Long> buscarCCCUnico(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<Long> buscarMAILUnico(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void eliminarReferenciasSEPA(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    ClienteCCDTO clienteBasicoPorID(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long buscarWebUserUnico(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<ClienteCCDTO> obtenerClientesHijos(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long comprobarDominio(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<String> tieneAbonadosAteneaSinInstalar(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long perteneceAUnaJerarquia(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void deshacerJerarquiaNodo(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    void deshacerJerarquiaHijos(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<ClienteCCDTO> existeClientePotencial(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<ClienteCCDTO> existeDireccionClientePotencial(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long comprobarLlamadasAntesDeBorrar(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long clienteConPaqueteSeleccionado(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<String> obtenerAbonadosPaquetesBuscador(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    ClienteCCDTO obtenerClienteMail(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long obtenerCategoriaImpostiva(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long obtenerZonaImpostiva(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long contarAbonadosActivos(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<ClienteCCDTO> buscarClienteIPD(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    ClienteCCDTO clienteBasicoPorIDCodSec(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    ClienteCCDTO versionAnteriorCliente(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    List<ClienteCCDTO> findBasic(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long obtenerDominio(ClienteCCDTO cliente) throws SQLException, GossanMapperException;

    Long minCliente(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    Long maxCliente(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    Long tieneAbonadosAtenea(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * @deprecated Utilizada en el proceso de encriptación masivo de txtPasswordWeb.
     */
    @Deprecated(since = "3.1", forRemoval = true)
    List<ClienteCCDTO> getAllForUpdateTxtPasswordWeb() throws SQLException, GossanMapperException;

    /**
     * @deprecated Utilizada en el proceso de encriptación masivo de txtPasswordWeb.
     */
    @Deprecated(since = "3.1", forRemoval = true)
    void updateTxtPasswordWeb(ClienteCCDTO dto) throws SQLException, GossanMapperException;

    ClienteCCDTO checkCredentials(ClienteCCDTO dto) throws SQLException, GossanMapperException;
}
