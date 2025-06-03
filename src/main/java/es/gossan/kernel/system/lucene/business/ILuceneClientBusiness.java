package es.gossan.kernel.system.lucene.business;

import java.util.List;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ILuceneClientBusiness {

    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query) throws RuleException, BusinessException;

    List<GosLuceneDataDTO> search(GosLuceneQueryDTO query, String[] fields) throws RuleException, BusinessException;

    void createDocument(ClienteCCDTO cliente);

    void createDocument(ClienteCCDTO cliente, boolean getBefore);

    void updateDocument(ClienteCCDTO cliente);

    void updateDocument(ClienteCCDTO cliente, boolean getBefore);

    void deleteDocument(long codCliente);

    void cleanPath() throws BusinessException;

    boolean isActiveLucene();

    List<ClienteCCDTO> findClientes() throws BusinessException;

}
