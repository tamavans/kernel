package es.gossan.kernel.excel;

import es.gossan.kernel.excel.exception.ExcelException;

public interface IExcelFacade {

    byte[] exportarExcel(RequestExcel request) throws ExcelException;
}
