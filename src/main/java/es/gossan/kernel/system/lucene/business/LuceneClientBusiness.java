package es.gossan.kernel.system.lucene.business;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.analysis.standard.ClassicAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.lucene.GosLuCliente;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.ISystemConfig;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.lucene.mapper.LuceneClientMapper;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LuceneClientBusiness implements ILuceneClientBusiness {

    private static final String TOKEN_FUZZY = "~";

    private static final Logger logger = LoggerFactory.getLogger(LuceneClientBusiness.class);

    private static final int MAX_HITS = 200;

    private static String[] notFuzzyToken = new String[] { "AND", "OR", "NOT" };

    static {
        Arrays.sort(notFuzzyToken);
    }

    private LuceneClientMapper dao;
    private IContextApp contextApp;
    private ISystemConfig systemConfig;

    private boolean activeLucene;
    private boolean indexExist;
    private Path pathDirectory;
    private static final Executor[] executor;

    static {
        executor = new Executor[ConnectionProfileEnum.values().length - 1];

        for (int i = 0; i < executor.length; i++) {
            executor[i] = Executors.newSingleThreadExecutor();
        }
    }

    public void init() {
        try {
            activeLucene = true;
            indexExist = false;

            String luceneUrl = systemConfig.value(Constantes.SystemConfig.LUCENE_CLIENT_URL);

            if (StringUtils.isBlank(luceneUrl)) {
                activeLucene = false;
            } else {
                pathDirectory = Paths.get(Paths.get(luceneUrl).toString() + File.separator + contextApp.getProfile().name());

                if (pathDirectory == null) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format("Directorio %s no válido", luceneUrl));
                } else {
                    if (Files.exists(pathDirectory)) {
                        indexExist = Files.isDirectory(pathDirectory);
                    } else {
                        indexExist = Files.createDirectories(pathDirectory) != null;
                    }
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);

            activeLucene = false;
        }
    }

    @Override
    public void cleanPath() throws BusinessException {
        try {
            if (Files.exists(pathDirectory)) {
                for (File file : pathDirectory.toFile().listFiles()) {
                    Files.delete(file.toPath());
                }
            } else {
                Files.createDirectories(pathDirectory);
            }
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void addRelationsInfo(ClienteCCDTO cliente) throws GossanMapperException, SQLException {
        ClienteCCDTO filterCodCliente = new ClienteCCDTO(cliente.getId());

        cliente.setDirecciones(dao.findDirecciones(cliente));

        cliente.setArticulos(dao.findStocksAtributos(cliente));

        cliente.setAbonados(dao.findAbonados(filterCodCliente));

        cliente.setArticulosAbonados(dao.findAbonadosArticulos(filterCodCliente));
    }

    @Override
    public void createDocument(ClienteCCDTO cliente) {
        createDocument(cliente, true);
    }

    @Override
    public void createDocument(ClienteCCDTO cliente, boolean getBefore) {
        try {
            if (!indexExist) {
                return;
            }

            if (getBefore)
                cliente = findCliente(cliente.getId());

            executor[contextApp.getProfile().id()].execute(new CreateCustomerLuceneRunnableImpl(pathDirectory, cliente));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private ClienteCCDTO findCliente(long codCliente) throws BusinessException {
        ClienteCCDTO cliente = null;

        try {
            List<ClienteCCDTO> list = dao.find(new ClienteCCDTO(codCliente));
            if (list != null && !list.isEmpty()) {
                cliente = list.get(0);
                addRelationsInfo(cliente);
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return cliente;
    }

    @Override
    public List<ClienteCCDTO> findClientes() throws BusinessException {
        List<ClienteCCDTO> list = null;

        try {
            list = dao.find(new ClienteCCDTO());
            if (list != null && !list.isEmpty()) {
                for (ClienteCCDTO item : list) {
                    addRelationsInfo(item);
                }
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return list;
    }

    @Override
    public void updateDocument(ClienteCCDTO cliente) {
        updateDocument(cliente, true);
    }

    @Override
    public void updateDocument(ClienteCCDTO cliente, boolean getBefore) {
        try {
            if (!indexExist) {
                return;
            }

            if (getBefore)
                cliente = findCliente(cliente.getId());

            executor[contextApp.getProfile().id()].execute(new UpdateCustomerLuceneRunnableImpl(pathDirectory, cliente));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void deleteDocument(long codCliente) {
        try {
            if (!indexExist) {
                return;
            }

            executor[contextApp.getProfile().id()].execute(new DeleteCustomerLuceneRunnableImpl(pathDirectory, codCliente));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public List<GosLuceneDataDTO> search(GosLuceneQueryDTO queryDTO) throws RuleException, BusinessException {
        return search(queryDTO, GosLuCliente.toArray());
    }

    @Override
    public List<GosLuceneDataDTO> search(GosLuceneQueryDTO queryDTO, String[] fields) throws RuleException, BusinessException {
        if (!activeLucene)
            throw new RuleException(FinalKeyPropertiesEnum.LUCENE_MSG_FUNCTIONALITY_NOT_ACTIVE);

        if (!indexExist)
            throw new RuleException(FinalKeyPropertiesEnum.LUCENE_MSG_BUSINESS_INDEX_NOT_EXIST);

        List<GosLuceneDataDTO> resultados = new ArrayList<>();

        // comprobamos que se ha informado una query string
        if (queryDTO != null && !StringUtils.isBlank(queryDTO.getQueryString())) {
            try {
                Directory directory = FSDirectory.open(pathDirectory);
                DirectoryReader dr = DirectoryReader.open(directory);
                IndexSearcher searcher = new IndexSearcher(dr);

                MultiFieldQueryParser queryParser = new MultiFieldQueryParser(fields, new ClassicAnalyzer());
                queryParser.setAllowLeadingWildcard(true);

                int limit = MAX_HITS;

                if (queryDTO.getQueryLimit() != null) {
                    limit = queryDTO.getQueryLimit();
                }

                Query query = queryParser.parse(queryDTO.getQueryString());

                TopDocs topDocs = searcher.search(query, limit);

                ScoreDoc[] hits = topDocs.scoreDocs;

                logger.debug("{} Record(s) Found", hits.length);
                if (hits.length == 0 && queryDTO.isActiveFuzzySearch()) {
                    logger.debug("fuzzy search active!");
                    String[] token = queryDTO.getQueryString().split(" ");
                    StringBuilder queryString = new StringBuilder();
                    if (token != null && token.length > 0) {
                        for (String item : token) {
                            if (isFuzzyToken(item))
                                queryString.append(" " + item + TOKEN_FUZZY);
                        }

                        if (!StringUtils.isBlank(queryString.toString())) {
                            query = queryParser.parse(queryString.toString());

                            topDocs = searcher.search(query, limit);
                            hits = topDocs.scoreDocs;
                            logger.debug("{} Record(s) Found", hits.length);
                        } else {
                            logger.debug("queryString is blank");
                        }
                    }
                }

                for (int i = 0; i < hits.length; i++) {
                    int docId = hits[i].doc;
                    Document d = searcher.doc(docId);
                    resultados.add(new GosLuceneDataDTO(LuceneParserCustomer.get.customerFrom(d)));
                }

                dr.close();
                directory.close();
            } catch (IOException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (ParseException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_EXPRESSION, e);
            }
        } else {
            throw new RuleException(FinalKeyPropertiesEnum.SEARCH_EMPTY_QUERY_STRING);
        }

        return resultados;
    }

    private boolean isFuzzyToken(String token) {
        return token.matches("\\w+:{0,1}\\w+") && Arrays.binarySearch(notFuzzyToken, token.toUpperCase()) < 0;
    }

    @Override
    public boolean isActiveLucene() {
        return activeLucene;
    }

    public void setDao(LuceneClientMapper dao) {
        this.dao = dao;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setSystemConfig(ISystemConfig systemConfig) {
        this.systemConfig = systemConfig;
    }
}