package es.gossan.kernel.system.lucene.business;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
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
import org.apache.lucene.search.Sort;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;
import org.apache.lucene.search.SortedNumericSortField;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.ISystemConfig;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LuceneIncidenceBusiness implements ILuceneIncidenceBusiness {

    private static final Logger logger = LoggerFactory.getLogger(LuceneIncidenceBusiness.class);

    private IParamGSBusiness paramGSBusiness;
    private IContextApp contextApp;
    private ISystemConfig systemConfig;

    private boolean activeLucene;
    private boolean indexExist;
    private Path pathDirectory;
    private boolean activeSearch;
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
            activeSearch = false;
            indexExist = false;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVE_LUCENE_INCIDENCE);

            String luceneUrl = systemConfig.value(Constantes.SystemConfig.LUCENE_INCIDENCE_URL);

            if (param == null //
                    || !StringUtils.isNumeric(param.getValor()) //
                    || Integer.parseInt(param.getValor()) != 1 //
                    || StringUtils.isBlank(luceneUrl)) {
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

            if (activeLucene) {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVE_LUCENE_SEARCH_INCIDENCE);
                activeSearch = param != null && !StringUtils.isBlank(param.getValor());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);

            activeLucene = false;
            indexExist = false;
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

    @Override
    public List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidenciasPasos) throws RuleException, BusinessException, ApiException {
        if (incidenciasPasos == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, "DTO"));

        if (!activeLucene)
            throw new RuleException(FinalKeyPropertiesEnum.LUCENE_MSG_FUNCTIONALITY_NOT_ACTIVE);

        if (!indexExist)
            throw new RuleException(FinalKeyPropertiesEnum.LUCENE_MSG_BUSINESS_INDEX_NOT_EXIST);

        List<IncidenciasPasosSPDTO> listIncidenciasPasos = new ArrayList<>();

        try {
            try (Directory directory = FSDirectory.open(pathDirectory);

                    DirectoryReader dr = DirectoryReader.open(directory);) {

                IndexSearcher searcher = new IndexSearcher(dr);

                LuceneQuery incidenceQuery = LuceneParserIncidence.get.queryFromIncidence(incidenciasPasos);

                MultiFieldQueryParser queryParser = new MultiFieldQueryParser(incidenceQuery.getFields().toArray(new String[] {}),
                        new ClassicAnalyzer());
                queryParser.setAllowLeadingWildcard(true);

                Query query = queryParser.parse(incidenceQuery.getQueryString());
                TopDocs topDocs = searcher.search(query, Integer.MAX_VALUE,
                        new Sort(new SortField(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name(), Type.STRING, true),
                                new SortedNumericSortField(IncidenciaFieldsLuceneDocument.ID.name(), Type.LONG, true)));

                ScoreDoc[] hits = topDocs.scoreDocs;
                for (int i = 0; i < hits.length; i++) {
                    int docId = hits[i].doc;
                    Document d = searcher.doc(docId);
                    listIncidenciasPasos.add(LuceneParserIncidence.get.incidenceFromDocument(d));
                }
            }
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (ParseException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_EXPRESSION, e);
        }

        return listIncidenciasPasos;
    }

    @Override
    public void createDocument(IncidenciasPasosSPDTO incidenciasPasos) {
        try {
            if (!indexExist) {
                return;
            }

            executor[contextApp.getProfile().id()]
                    .execute(new CreateIncidenceLuceneRunnableImpl(pathDirectory, Collections.singletonList(incidenciasPasos)));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void createDocument(List<IncidenciasPasosSPDTO> listIncidenciasPasos) {
        try {
            if (!indexExist) {
                return;
            }

            executor[contextApp.getProfile().id()].execute(new CreateIncidenceLuceneRunnableImpl(pathDirectory, listIncidenciasPasos));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void updateDocument(IncidenciasPasosSPDTO incidenciasPasos) {
        try {
            if (!indexExist) {
                return;
            }

            executor[contextApp.getProfile().id()].execute(new UpdateIncidenceLuceneRunnableImpl(pathDirectory, incidenciasPasos));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void deleteDocument(long codIncidence) {
        try {
            if (!indexExist) {
                return;
            }

            executor[contextApp.getProfile().id()].execute(new DeleteIncidenceLuceneRunnableImpl(pathDirectory, codIncidence));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public boolean isActiveSearch() {
        return activeSearch;
    }

    @Override
    public boolean isActiveLucene() {
        return activeLucene;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setSystemConfig(ISystemConfig systemConfig) {
        this.systemConfig = systemConfig;
    }

}
