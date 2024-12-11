package es.gossan.kernel.app.co.cobros.business;

import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ICollectionCOBusiness {

    /**
     * @param dto
     * @return Identificador de Cartera generado o actualizado. Si no se crea o modificada ningún registro se devuelve un 0.
     */
    long desaplicarPago(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    void desaplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    void desaplicarFacturaAbono(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    Double refinanciarDeuda(final CollectionsCODTO dto) throws BusinessException, RuleException;

    /**
     * @param dto
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>[CheckBloqueaoCliente] Verifica si el cliente está en bloqueo</li>
     *            <li>[codCtaPago]</li>
     *            <li>[codRemesa]</li>
     *            <li>codIntroCartera</li>
     *            <li>codProceso --> CodigoProcesoPagoEnum</li>
     *            <li>fecCargo</li>
     *            <li>importe</li>
     *            <li>[importeAdicional]</li>
     *            <li>[txtObservaciones]</li>
     *            <li>[txtObservacionesImporteAdicional]</li>
     *            <li>[realizaPago]</li>
     *            </ul>
     * @return Identificador de IntroCartera generado
     */
    Long vfnPagos(final CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * @param dto
     *            Propiedades utilizada:
     *            <ul>
     *            <li>codCliente</li>
     *            <li>codFormaPago</li>
     *            <li>codProceso</li>
     *            <li>[codProcesoSubtipo]</li>
     *            <li>importe</li>
     *            <li>[titular]</li>
     *            <li>[txtFormaPago]</li>
     *            <li>[txtObservaciones]</li>
     *            </ul>
     * @return Identificador de cartera generado
     */
    Long ingresoACuenta(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    Double amortizar(CollectionsCODTO dto) throws BusinessException;
}