package es.gossan.kernel.app.bi.process.business;

import es.gossan.kernel.app.bi.process.dto.ProcessDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IProcessBusiness {

    /**
     * @param processDTO
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>datos</li> Lista con la información con los parámetros a enviar. Se vuelcan en el mismo orden que están contenidos en la lista.
     *            <ul>
     *            <li>codCliente</li>
     *            <li>codCliente_P</li>
     *            <li>codPeriodo</li>
     *            <li>codCiclo</li>
     *            <li>fechaDesde</li>
     *            <li>fechaHasta</li>
     *            <li>indAlta</li>
     *            <li>indActuacion</li>
     *            <li>indFormaPago</li>
     *            <li>txtNumFormatopago</li>
     *            <li>txtIndFiscal</li>
     *            <li>txtNombre</li>
     *            <li>txtApellido</li>
     *            <li>txtLastApellido</li>
     *            <li>txtCalle</li>
     *            <li>codPostal</li>
     *            <li>codProvincia</li>
     *            <li>codLocalidad</li>
     *            <li>codPais</li>
     *            <li>catImpositiva</li>
     *            <li>indImpresion</li>
     *            <li>indFacturable</li>
     *            <li>numDiasvenc</li>
     *            <li>codAgrupacion</li>
     *            <li>codCatCliente</li>
     *            <li>codGrpImpresion</li>
     *            <li>codTipCliente</li>
     *            <li>tipoFactura</li>
     *            <li>numEjecucion</li>
     *            <li>fechaEmision</li>
     *            <li>fechaVencimiento</li>
     *            <li>numFactInterno</li>
     *            <li>simulacion</li>
     *            <li>numFactura</li>
     *            <li>username</li>
     *            <li>codNumSerie</li>
     *            </ul>
     *            <li>cargos</li>
     *            </ul>
     * @return El identificador de la factura creada
     */
    long enviarFacturas(ProcessDTO processDTO) throws BusinessException, ApiException, RuleException;
}
