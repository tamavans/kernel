package es.gossan.kernel.excel.xlsx.render;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.excel.dto.HojaExcelDTO;
import es.gossan.kernel.excel.dto.LibroExcelDTO;
import es.gossan.kernel.excel.exception.WriterExcelException;
import es.gossan.kernel.excel.render.IRenderer;
import es.gossan.kernel.excel.xlsx.render.decoradores.DecoradorExcelWriter;
import es.gossan.kernel.excel.xlsx.render.decoradores.ExcelWriter;
import es.gossan.kernel.excel.xlsx.render.decoradores.IExcelWriter;

public class Renderer implements IRenderer {

    /**
     * Atributo factoria para obtener los writers necesarios en cada caso.
     */
    private IExcelWriterFactoria writerFactoria;

    public byte[] generarExcel(LibroExcelDTO libro) throws WriterExcelException {
        ByteArrayOutputStream resultado = null;
        if (libro != null) {
            try {
                IExcelWriter writer = new ExcelWriter(libro);
                XSSFWorkbook libroGenerado = null;

                if (libro.getListaHojas() != null && !libro.getListaHojas().isEmpty()) {
                    for (HojaExcelDTO hoja : libro.getListaHojas()) {
                        DecoradorExcelWriter decorador = generaDecorador(hoja);
                        decorador.setWriter(writer);
                        decorador.establecerHojaTrabajo(hoja);
                        writer = decorador;
                    }
                }
                libroGenerado = writer.escribeDatos();

                resultado = new ByteArrayOutputStream();
                if (libroGenerado != null) {
                    libroGenerado.write(resultado);
                    resultado.close();
                }
            } catch (WriterExcelException | IOException e) {
                throw new WriterExcelException(e.getMessage(), e);
            }
        } else {
            throw new WriterExcelException(BusinessErrorCode.ERROR_INTERNO.getCode());
        }
        return resultado.toByteArray();
    }

    private DecoradorExcelWriter generaDecorador(HojaExcelDTO hoja) throws WriterExcelException {
        DecoradorExcelWriter decorador = null;
        decorador = writerFactoria.obtenerWriter(hoja);
        return decorador;
    }

    public IExcelWriterFactoria getWriterFactoria() {
        return writerFactoria;
    }

    public void setWriterFactoria(IExcelWriterFactoria writerFactoria) {
        this.writerFactoria = writerFactoria;
    }

}
