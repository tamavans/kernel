package es.gossan.kernel.system.lucene.business;

import java.nio.file.Path;
import java.util.List;

import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;

public class CreateIncidenceLuceneRunnableImpl implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(CreateIncidenceLuceneRunnableImpl.class);

    private Path pathDirectory;
    private List<IncidenciasPasosSPDTO> listIncidence;

    public CreateIncidenceLuceneRunnableImpl(Path pathDirectory, List<IncidenciasPasosSPDTO> listIncidence) {
        super();
        this.pathDirectory = pathDirectory;
        this.listIncidence = listIncidence;
    }

    @Override
    public void run() {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {

            for (IncidenciasPasosSPDTO incidence : listIncidence) {
                indexarIncidencia(incidence, indexWriter);
            }

            indexWriter.commit();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void indexarIncidencia(IncidenciasPasosSPDTO incidence, IndexWriter indexWriter) {
        try {
            indexWriter.addDocument(LuceneParserIncidence.get.documentFromIncidence(incidence));
        } catch (Exception e) {
            logger.error(String.format("Error al indexar la incidencia %d", incidence.getIncidencia().getId()), e);
        }
    }
}
