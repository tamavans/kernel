package es.gossan.kernel.system.lucene.business;

import java.util.List;

public class LuceneQuery {

    private List<String> fields;
    private String queryString;

    public LuceneQuery(List<String> fields, String queryString) {
        this.fields = fields;
        this.queryString = queryString;
    }

    public List<String> getFields() {
        return fields;
    }

    public String getQueryString() {
        return queryString;
    }

}
