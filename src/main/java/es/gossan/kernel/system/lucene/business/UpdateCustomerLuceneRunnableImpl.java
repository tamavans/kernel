package es.gossan.kernel.system.lucene.business;

import java.nio.file.Path;
import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.Term;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.lucene.GosLuCliente;

public class UpdateCustomerLuceneRunnableImpl implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(UpdateCustomerLuceneRunnableImpl.class);

    private Path pathDirectory;
    private ClienteCCDTO customer;

    public UpdateCustomerLuceneRunnableImpl(Path pathDirectory, ClienteCCDTO customer) {
        this.pathDirectory = pathDirectory;
        this.customer = customer;
    }

    @Override
    public void run() {

        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {
            indexWriter.updateDocuments(new Term(GosLuCliente.COD_CLIENTE.getValue(), customer.getId().toString()),
                    Collections.singleton(LuceneParserCustomer.get.documentFrom(customer)));
            indexWriter.commit();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
