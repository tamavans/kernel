package es.gossan.kernel.excel.parser;

import es.gossan.kernel.excel.RequestExcel;
import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.exception.ParserExcelException;

public interface IParser {

    LibroExcelDTO parse(RequestExcel request) throws ParserExcelException;
}
