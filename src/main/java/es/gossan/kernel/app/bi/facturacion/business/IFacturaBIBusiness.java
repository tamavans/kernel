package es.gossan.kernel.app.bi.facturacion.business;

import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBICriteriaDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.core.OperationResult;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.IBasicBusiness;

public interface IFacturaBIBusiness extends IBasicBusiness<FacturaBIDTO, FacturaBICriteriaDTO> {

    Long facturasProcesadas(FacturaBICriteriaDTO dto) throws BusinessException;

    void actualizarPorDatosActuales(FacturaBIDTO dto) throws BusinessException, RuleException;

    FacturaBIDTO modificarFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Modifica los datos de la factura pero no conceptos.
     */
    FacturaBIDTO modificarDatosFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    Long obtenerTipoDocumento(FacturaBIDTO dto) throws BusinessException;

    FacturaBIDTO findHeader(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws BusinessException;

    void pagar(FacturaBIDTO dto) throws BusinessException, RuleException;

    void pagar(FacturaBIDTO dto, CodigoProcesoPagoEnum modoPago, String descripcion) throws BusinessException, RuleException;

    /**
     * Realiza el paso a cobros de una factura o varias facturas utilizando valores por defecto.
     *
     * <p>
     * Este método es una versión simplificada que delega en {@link #pasoACobros(FacturaBICriteriaDTO, boolean, Date)} aplicando las siguientes
     * reglas:
     * </p>
     * <ul>
     * <li>Se asigna la fecha de generación de la factura ({@code asignarFechaGeneracion = true}).</li>
     * <li>No se especifica fecha de emisión, por lo que se aplicarán las reglas internas para determinarla.</li>
     * </ul>
     */
    OperationResult<FacturaBIDTO> pasoACobros(FacturaBICriteriaDTO dto) throws BusinessException, RuleException, ApiException;

    FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws BusinessException;

    Long facturasEnCobroPorPeriodo(FacturaBIDTO dto) throws BusinessException;

    Long facturasEnRemesas(FacturaBIDTO dto) throws BusinessException;

    Long facturasCanceladas(FacturaBIDTO dto) throws BusinessException;

    void cambioCliente(FacturaBIDTO factura, ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException;

    List<FacturaBIDTO> facturasFormatoM340(FacturaBIDTO dto) throws BusinessException;

    void actualizarFacturasFormatoM340(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> facturasFormatoSII(FacturaBIDTO dto) throws BusinessException;

    Long totalFacturasFormatoSII(FacturaBIDTO dto) throws BusinessException;

    int actualizarFacturasLibroIva(FacturaBIDTO dto) throws BusinessException;

    boolean comprobarEstadoProceso();

    void arrancarProceso() throws RuleException;

    FacturaBIDTO crearFactura(ClientesBIDTO cliente, FacturaBIDTO factura, List<FacturaConceptoBIDTO> conceptos)
            throws BusinessException, RuleException, ApiException;

    FacturaBIDTO crearFactura(ClientesBIDTO cliente, FacturaBIDTO factura, List<FacturaConceptoBIDTO> conceptos, ILogCCBusiness.OPERACION operacion)
            throws BusinessException, RuleException, ApiException;

    FacturaBIDTO crearAbono(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

    Long pasoProformaInmediata(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

    boolean facturacionCiclica(FacturaBICriteriaDTO factura, boolean simulacion) throws BusinessException, ApiException;

    boolean isActiveProcFacturacion();

    boolean isActiveProcCobro();

    FacturaBIDTO totalesFacturas(FacturaBICriteriaDTO dto) throws BusinessException;

    void actualizarFechaEnvio(FacturaBIDTO dto) throws RuleException, BusinessException;

    byte[] imprime(FacturaBIDTO factura, int origenPeticion) throws BusinessException, RuleException;

    /**
     * Realiza el paso a cobros de una factura o varias facturas según los criterios indicados.
     *
     * <p>
     * Este método permite procesar una factura individual (cuando se proporciona un identificador) o un conjunto de facturas (cuando no se indica
     * dicho identificador), aplicando las reglas de negocio correspondientes para la asignación de fechas y validación de permisos.
     * </p>
     *
     * @param dto
     *            Objeto {@link FacturaBICriteriaDTO} con los criterios necesarios para localizar y procesar la(s) factura(s).<br>
     *            Propiedades relevantes:
     *            <ul>
     *            <li>{@code id} – Identificador único de la factura a procesar (opcional). Si no se proporciona, se procesará un ciclo de facturas
     *            según los criterios.</li>
     *            </ul>
     *
     * @param asignarFechaGeneracion
     *            Indicador para establecer (o no) la fecha de generación de la factura en cartera durante el paso a cobros.
     *
     * @param fechaEmision
     *            Fecha de emisión a aplicar durante el proceso. Puede ser {@code null}.<br>
     *            Si es {@code null}, se aplicarán las reglas internas para determinar la fecha.
     *
     * @return Un {@link OperationResult} con la entidad {@link FacturaBIDTO} resultante tras el paso a cobros cuando se procesa una factura
     *         individual.<br>
     *         Puede retornar {@code null} en escenarios donde se procese un ciclo de facturas.
     */
    OperationResult<FacturaBIDTO> pasoACobros(FacturaBICriteriaDTO dto, boolean asignarFechaGeneracion, Date fechaEmision)
            throws BusinessException, RuleException, ApiException;

    boolean facturacionCiclicaMultiProceso(FacturaBICriteriaDTO factura, boolean simulacion) throws BusinessException, ApiException;

    byte[] imprimeElectronica(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

    void pararProceso() throws RuleException;

    void actualizarB2BrouterInvoiceId(FacturaBIDTO dto) throws RuleException, BusinessException;

    void actualizarVerifactuRemisionEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException;

    void actualizarVerifactuRegistroEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException;

    void actualizarVerifactuRequerimientoEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException;
}