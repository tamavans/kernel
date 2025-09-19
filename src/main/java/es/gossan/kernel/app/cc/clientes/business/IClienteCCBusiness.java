package es.gossan.kernel.app.cc.clientes.business;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CCCLiente.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IClienteCCBusiness extends IBasicBusiness<ClienteCCDTO, ClienteCCMapper> {

    /**
     * Historico del cliente, si el id o el dto es null devuelve excepcion businessEx.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<ClienteCCDTO> obtenerHistoricoCliente(ClienteCCDTO dto) throws BusinessException;

    /**
     * Devuelve el listado jerarquico completo del nodo seleccionado
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteCCDTO> obtenerJerarquiaTotal(ClienteCCDTO dto) throws BusinessException;

    /**
     * Devuelve los nodos inferiores al nodo seleccionado.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteCCDTO> obtenerHijos(ClienteCCDTO dto) throws BusinessException;

    /**
     * Aplica la baja logica sobre un cliente.
     * 
     * @param dto
     * @throws BusinessException
     * @throws ApiException
     */
    void bajaLogicaCliente(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Rehabilita al cliente.
     * 
     * @param dto
     * @throws BusinessException
     * @throws ApiException
     */
    void rehabilitarClienteEnBaja(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException;

    // indica si el nombre es unico o no,
    @Deprecated
    Boolean nombreUnico(ClienteCCDTO dto) throws BusinessException;

    boolean validarCodigo(ClienteCCDTO dto) throws RuleException, BusinessException;

    Long siguienteCliente(ClienteCCDTO dto) throws BusinessException;

    Long anteriorCliente(ClienteCCDTO dto) throws BusinessException;

    // metdoso para validar el clientes
    List<Long> buscarNombreUnico(ClienteCCDTO dto) throws BusinessException;

    List<Long> buscarTelefono1Unico(ClienteCCDTO dto) throws BusinessException;

    List<Long> buscarTelefono2Unico(ClienteCCDTO dto) throws BusinessException;

    List<Long> buscarDNIUnico(ClienteCCDTO dto) throws BusinessException;

    List<Long> buscarCCCUnico(ClienteCCDTO dto) throws BusinessException;

    List<Long> buscarMAILUnico(ClienteCCDTO dto) throws BusinessException;

    void eliminarReferenciasSEPA(ClienteCCDTO dto) throws BusinessException;

    List<ClienteCCDTO> obtenerClientesHijos(ClienteCCDTO dto) throws BusinessException;

    void comprobarDominio(ClienteCCDTO dto) throws RuleException, BusinessException;

    boolean perteneceAUnaJerarquia(ClienteCCDTO cliente) throws BusinessException;

    void deshacerJerarquia(ClienteCCDTO cliente) throws BusinessException;

    List<ClienteCCDTO> existeClientePotencial(ClienteCCDTO dto) throws BusinessException;

    List<ClienteCCDTO> existeDireccionClientePotencial(ClienteCCDTO dto) throws BusinessException;

    void altaClientePotencial(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Realiza un find si aplicar los métodos: securityFind, beforeFind y afterFind
     */
    List<ClienteCCDTO> threadFind(ClienteCCDTO dto) throws BusinessException;

    ClienteCCDTO clienteBasicoPorID(ClienteCCDTO dto) throws BusinessException;

    Boolean clienteConPaqueteSeleccionado(ClienteCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> obtenerAbonadosPaquetesBuscador(ClienteCCDTO cliente) throws BusinessException;

    ClienteCCDTO obtenerClienteMail(ClienteCCDTO cliente) throws BusinessException;

    Long obtenerCategoriaImpostiva(ClienteCCDTO cliente) throws BusinessException;

    Long obtenerZonaImpostiva(ClienteCCDTO cliente) throws BusinessException;

    List<ClienteCCDTO> buscarClienteIPD(ClienteCCDTO cliente) throws BusinessException;

    boolean esClientePotencial(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException;

    List<ClienteCCDTO> findBasic(ClienteCCDTO cliente) throws BusinessException;

    Optional<DomainDTO> obtenerDominio(ClienteCCDTO cliente) throws BusinessException;

    Long minCliente() throws BusinessException;

    Long maxCliente() throws BusinessException;

    Locale findLocale(ClienteCCDTO cliente);

    Locale findLocale(ClienteCCDTO cliente, Locale localeDefault);

    /**
     * @deprecated Utilizada en el proceso de encriptación masivo de txtPasswordWeb.
     */
    @Deprecated(since = "3.1", forRemoval = true)
    List<ClienteCCDTO> getAllForUpdateTxtPasswordWeb() throws BusinessException, RuleException, ApiException;

    /**
     * @deprecated Utilizada en el proceso de encriptación masivo de txtPasswordWeb.
     */
    @Deprecated(since = "3.1", forRemoval = true)
    void updateTxtPasswordWeb(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException;

    boolean checkCredentials(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException;
}
