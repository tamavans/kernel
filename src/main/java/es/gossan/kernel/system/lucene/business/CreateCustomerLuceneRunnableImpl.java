package es.gossan.kernel.system.lucene.business;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;

public class CreateCustomerLuceneRunnableImpl implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(CreateCustomerLuceneRunnableImpl.class);

    private Path pathDirectory;
    private ClienteCCDTO customer;

    public CreateCustomerLuceneRunnableImpl(Path pathDirectory, ClienteCCDTO customer) {
        this.pathDirectory = pathDirectory;
        this.customer = customer;
    }

    @Override
    public void run() {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {

            indexWriter.addDocument(LuceneParserCustomer.get.documentFrom(customer));
            indexWriter.commit();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
