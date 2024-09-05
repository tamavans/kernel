package es.gossan.kernel.system.lucene.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;

public interface IGosLuceneBusiness {

    /**
     * Realiza la indexación de todos los clientes del esquema.
     */
    void indexar() throws BusinessException;

    /**
     * Busca un cliente.
     */
    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query) throws RuleException, BusinessException;

    /**
     * Busca un cliente.
     */
    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query, String[] fields) throws RuleException, BusinessException;

    /**
     * Indexa cliente nuevo.
     */
    void indexarCliente(ClienteCCDTO cliente);

    /**
     * Actualiza el índice de un cliente.
     */
    void indexarClienteModificado(ClienteCCDTO cliente);

    /**
     * Elimina el índice de un cliente.
     */
    void eliminarCliente(long codCliente);
}
