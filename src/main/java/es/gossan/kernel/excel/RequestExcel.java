package es.gossan.kernel.excel;

import es.gossan.kernel.excel.parser.IParser;

public class RequestExcel {

    private IParser parser;

    private String nameFile;

    public RequestExcel() {
    }

    public RequestExcel(IParser parser) {
        this.parser = parser;
    }

    public IParser getParser() {
        return parser;
    }

    public void setParser(IParser parser) {
        this.parser = parser;
    }

    public String getNameFile() {
        return nameFile;
    }

    public void setNameFile(String nameFile) {
        this.nameFile = nameFile;
    }

}
