package es.gossan.kernel.system.lucene.business;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.search.Query;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import es.gossan.common.dto.lucene.GosLuCliente;

public class DeleteCustomerLuceneRunnableImpl implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(DeleteCustomerLuceneRunnableImpl.class);

    private Path pathDirectory;
    private long customer;

    public DeleteCustomerLuceneRunnableImpl(Path pathDirectory, long customer) {
        this.pathDirectory = pathDirectory;
        this.customer = customer;
    }

    @Override
    public void run() {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {

            MultiFieldQueryParser queryParser = new MultiFieldQueryParser(new String[] { GosLuCliente.COD_CLIENTE.getValue() },
                    new StandardAnalyzer());
            queryParser.setPhraseSlop(0);
            Query query = queryParser.parse(String.valueOf(customer));

            indexWriter.deleteDocuments(query);
            indexWriter.commit();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
