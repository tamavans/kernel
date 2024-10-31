package es.gossan.kernel.excel.xlsx.render;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.excel.dto.HojaExcelDTO;
import es.gossan.kernel.excel.exception.WriterExcelException;
import es.gossan.kernel.excel.xlsx.estilos.EstilosFacade;
import es.gossan.kernel.excel.xlsx.render.decoradores.DecoradorExcelGrafica;
import es.gossan.kernel.excel.xlsx.render.decoradores.DecoradorExcelResultados;
import es.gossan.kernel.excel.xlsx.render.decoradores.DecoradorExcelWriter;

public class ExcelWriterFactoria implements IExcelWriterFactoria {

    /**
     * Método que obtiene un writer a partir de una factoria.
     * 
     * @throws WriterExcelException
     */
    public DecoradorExcelWriter obtenerWriter(HojaExcelDTO hoja) throws WriterExcelException {
        if (hoja != null && hoja.getTipo() != null) {

            DecoradorExcelWriter decorador = null;
            switch (hoja.getTipo()) {
                case DECORADOR_GRAFICA:
                    decorador = new DecoradorExcelGrafica();
                    decorador.setEstilosFacade(new EstilosFacade());
                    break;
                case DECORADOR_RESULTADOS:
                    decorador = new DecoradorExcelResultados();
                    decorador.setEstilosFacade(new EstilosFacade());
                    break;
                default:
                    decorador = null;
            }

            if (decorador != null) {
                return decorador;
            } else {
                throw new WriterExcelException(BusinessErrorCode.ERROR_INTERNO.getCode());
            }
        } else {
            throw new WriterExcelException(BusinessErrorCode.ERROR_INTERNO.getCode());
        }
    }

}
