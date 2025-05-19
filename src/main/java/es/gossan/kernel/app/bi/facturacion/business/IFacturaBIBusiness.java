package es.gossan.kernel.app.bi.facturacion.business;

import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBICriterialDTO;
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

public interface IFacturaBIBusiness extends IBasicBusiness<FacturaBIDTO, FacturaBICriterialDTO> {

    Long facturasProcesadas(FacturaBIDTO dto) throws BusinessException;

    void actualizarPorDatosActuales(FacturaBIDTO dto) throws BusinessException, RuleException;

    OperationResult<FacturaBIDTO> modificarFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Modifica los datos de la factura pero no conceptos.
     */
    OperationResult<FacturaBIDTO> modificarDatosFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    Long obtenerTipoDocumento(FacturaBIDTO dto) throws BusinessException;

    void deleteAbono(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    FacturaBIDTO findHeader(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> obtenerAbonos(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> obtenerFacturaPorPeriodo(FacturaBIDTO dto) throws BusinessException;

    void actualizarPasoACobros(FacturaBIDTO dto) throws BusinessException;

    void pagar(FacturaBIDTO dto) throws BusinessException, RuleException;

    void pagar(FacturaBIDTO dto, CodigoProcesoPagoEnum modoPago, String descripcion) throws BusinessException, RuleException;

    void pasoACobros(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws BusinessException;

    boolean validarDescargaFactura(FacturaBIDTO dto) throws BusinessException;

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

    OperationResult<FacturaBIDTO> crearFactura(ClientesBIDTO cliente, List<FacturaConceptoBIDTO> fconceptos, ILogCCBusiness.OPERACION operacion)
            throws BusinessException, RuleException, ApiException;

    OperationResult<FacturaBIDTO> crearFactura(ClientesBIDTO dto, FacturaBIDTO factura, List<FacturaConceptoBIDTO> fconceptos,
            ILogCCBusiness.OPERACION operacion) throws BusinessException, RuleException, ApiException;

    OperationResult<FacturaBIDTO> crearAbono(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

    Long pasoProformaInmediata(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

    void pasoACobrosAbono(FacturaBIDTO dto) throws BusinessException, ApiException;

    boolean facturacionCiclica(FacturaBIDTO factura, boolean simulacion) throws BusinessException, ApiException;

    boolean isActiveProcFacturacion();

    boolean isActiveProcCobro();

    FacturaBIDTO totalesFacturas(FacturaBIDTO dto) throws BusinessException;

    void actualizarFechaEnvio(FacturaBIDTO dto) throws RuleException, BusinessException;

    void deshacerPasoACobro(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    byte[] imprime(FacturaBIDTO factura, int origenPeticion) throws BusinessException, RuleException;

    void deshacerPasoACobro(FacturaBIDTO dto, boolean saltarBloqueoCliente) throws BusinessException, RuleException, ApiException;

    void pasoACobros(FacturaBIDTO dto, Date fechaGeneracion) throws BusinessException, RuleException, ApiException;

    boolean facturacionCiclicaMultiProceso(FacturaBIDTO factura, boolean simulacion) throws BusinessException, ApiException;

    byte[] imprimeElectronica(FacturaBIDTO factura) throws BusinessException, RuleException;

    void pararProceso() throws RuleException;

    void actualizarB2BrouterInvoiceId(FacturaBIDTO dto) throws RuleException, BusinessException;

    void actualizarVerifactuRemisionEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException;

    void actualizarVerifactuRegistroEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException;

    void actualizarVerifactuRequerimientoEstado(FacturaBIDTO dto) throws RuleException, BusinessException, ApiException;
}