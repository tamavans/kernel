package es.gossan.kernel.system.lucene.business;

import java.nio.file.Path;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.search.Query;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument;

public class UpdateIncidenceLuceneRunnableImpl implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(UpdateIncidenceLuceneRunnableImpl.class);

    private Path pathDirectory;
    private IncidenciasPasosSPDTO incidence;

    public UpdateIncidenceLuceneRunnableImpl(Path pathDirectory, IncidenciasPasosSPDTO incidence) {
        this.pathDirectory = pathDirectory;
        this.incidence = incidence;
    }

    @Override
    public void run() {

        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {

            MultiFieldQueryParser queryParser = new MultiFieldQueryParser(new String[] { IncidenciaFieldsLuceneDocument.ID.name() },
                    new StandardAnalyzer());
            queryParser.setPhraseSlop(0);

            Query query = queryParser.parse(incidence.getIncidencia().getId().toString());
            indexWriter.deleteDocuments(query);

            indexWriter.addDocument(LuceneParserIncidence.get.documentFromIncidence(incidence));
            indexWriter.commit();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
