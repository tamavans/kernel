package es.gossan.kernel.excel;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.exception.ExcelException;
import es.gossan.kernel.excel.parser.IParser;
import es.gossan.kernel.excel.xlsx.render.Renderer;

public class ExcelFacadeXLSX implements IExcelFacade {

    private Renderer renderer;

    @Override
    public byte[] exportarExcel(RequestExcel request) throws ExcelException {
        IParser iparser = null;
        byte[] excel = null;

        if (request == null) {
            throw new ExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }

        iparser = request.getParser();
        if (iparser != null) {
            LibroExcelDTO librosExcel = iparser.parse(request);
            if (librosExcel != null) {
                excel = renderer.generarExcel(librosExcel);
            }
        }
        return excel;
    }

    public void setRenderer(Renderer renderer) {
        this.renderer = renderer;
    }
}
