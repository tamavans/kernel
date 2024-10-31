package es.gossan.kernel.excel.xlsx.estilos;

import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.excel.estilos.TipoEstilo;
import es.gossan.kernel.excel.exception.EstiloException;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloAlineacionIzquierda;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloCabecera;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloCelda;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloDato;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloDatoIzq;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloFecha;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloImagen;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloNumerico;
import es.gossan.kernel.excel.xlsx.estilos.basic.EstiloNumericoDecimal;

public class EstilosFacade implements IEstilosFacade {

    private IEstilo componente;

    public void aplicarEstilos(TipoEstilo tipo, XSSFCell celda) throws EstiloException {
        if (tipo != null && celda != null) {
            componente = new EstiloCelda();

            switch (tipo) {
                case CABECERA:
                    anidarEstiloCabecera();
                    break;
                case DATOS:
                    anidarEstiloDato();
                    break;
                case DATOS_IZQ:
                    anidarEstiloDatoIzq();
                    break;
                case EMPTY_DATOS:
                    anidarEstiloDato();
                    break;
                case FECHA:
                    anidarEstiloFecha();
                    break;
                case DATOS_FECHA:
                    anidarEstiloDato();
                    anidarEstiloFecha();
                    break;
                case DATOS_NUMERICOS:
                    anidarEstiloDato();
                    anidarEstiloNumero();
                    break;
                case DATOS_NUMERICOS_DECIMAL:
                    anidarEstiloDato();
                    anidarEstiloNumeroDec();
                    break;
                case IMAGEN:
                    anidarEstiloImagen();
                    break;
                default:
                    break;
            }

            anidarEstiloAlineacionIzquierda();

            componente.aplicarEstilos(celda);
        } else {
            throw new EstiloException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }

    }

    private void anidarEstiloImagen() {
        EstiloCeldaDecorador estiloCeldaImagen = new EstiloImagen();
        estiloCeldaImagen.setComponent(componente);
        componente = estiloCeldaImagen;
    }

    private void anidarEstiloNumero() {
        EstiloCeldaDecorador estiloCeldaDecoNum = new EstiloNumerico();
        estiloCeldaDecoNum.setComponent(componente);
        componente = estiloCeldaDecoNum;
    }

    private void anidarEstiloNumeroDec() {
        EstiloCeldaDecorador estiloCeldaDecoNum = new EstiloNumericoDecimal();
        estiloCeldaDecoNum.setComponent(componente);
        componente = estiloCeldaDecoNum;
    }

    private void anidarEstiloFecha() {
        EstiloCeldaDecorador estiloCeldaDecoFecha = new EstiloFecha();
        estiloCeldaDecoFecha.setComponent(componente);
        componente = estiloCeldaDecoFecha;
    }

    private void anidarEstiloDato() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloDato();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }

    private void anidarEstiloDatoIzq() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloDatoIzq();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }

    private void anidarEstiloCabecera() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloCabecera();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }

    private void anidarEstiloAlineacionIzquierda() {
        EstiloCeldaDecorador estiloCeldaDecorador = new EstiloAlineacionIzquierda();
        estiloCeldaDecorador.setComponent(componente);
        componente = estiloCeldaDecorador;
    }
}
