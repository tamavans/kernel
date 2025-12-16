package es.gossan.kernel.error.management;

import es.gossan.kernel.app.bi.facturacion.business.ClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.ClientesDescuentosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.EmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.FacturaAbonadoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.FacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.FacturaConceptoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.CargosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.FacturaSimulacionAbonadoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.FacturaSimulacionConceptoBIBusiness;
import es.gossan.kernel.app.cc.abonados.business.AbonadoArticuloCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.AbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.AbonadoServicioCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.AbonadosCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.AbonadosDescTarifCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVAlmacenCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVArticulosCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVCATArticulosCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVCTOCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVOrdenListaCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVOrdenesCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVProveedorCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVStocksAtributosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.ClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.ClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.ClienteFacturasCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.DireccionClienteCCBusiness;
import es.gossan.kernel.app.co.cajas.business.CajasCOBusiness;
import es.gossan.kernel.app.co.cobros.business.CanceladoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.CarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.CollectionCOBusiness;
import es.gossan.kernel.app.co.cobros.business.CtasPagosCOBusiness;
import es.gossan.kernel.app.co.cobros.business.FormasPagoCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IntroCarteraCOBusiness;
import es.gossan.kernel.app.ge.comunicaciones.business.ComunicacionesBusiness;
import es.gossan.kernel.app.ge.direccion.business.CallCallesCCBusiness;
import es.gossan.kernel.app.ge.direccion.business.DireccionCCBusiness;
import es.gossan.kernel.app.it.verifactu.business.ComunicacionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.DetectarAnomaliasRegistroEventoBusiness;
import es.gossan.kernel.app.it.verifactu.business.DetectarAnomaliasRegistroFacturacionBusiness;
import es.gossan.kernel.app.it.verifactu.business.EventosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ExcepcionesVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.ModosTrabajoVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.RegistrosVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.SettingsVFBusiness;
import es.gossan.kernel.app.it.verifactu.business.VerificacionAnomaliasVFBusiness;
import es.gossan.kernel.app.mk.business.AgrupacionesDescuentosMKBusiness;
import es.gossan.kernel.app.mk.business.AgrupacionesMKBusiness;
import es.gossan.kernel.app.mk.business.ComercialMKBusiness;
import es.gossan.kernel.app.mk.business.CuadrantesDescuentoMKBusiness;
import es.gossan.kernel.app.mk.business.PaqueteDominioMKBusiness;
import es.gossan.kernel.app.mk.business.PaqueteServicioMKBusiness;
import es.gossan.kernel.app.mk.business.PaquetesMKBusiness;
import es.gossan.kernel.app.mk.business.ServiciosMKBusiness;
import es.gossan.kernel.app.re.informes.business.InformesREBusiness;
import es.gossan.kernel.app.sp.data.business.AsignacionesSPBusiness;
import es.gossan.kernel.app.sp.data.business.AsignacionesUsuariosSPBusiness;
import es.gossan.kernel.app.sp.incidencias.business.IncidenciasPasosSPBusiness;
import es.gossan.kernel.core.mail.business.FacturaMailBusiness;
import es.gossan.kernel.core.mail.business.RecoverPassMailBusiness;
import es.gossan.kernel.security.business.GossanUserDetailsManager;
import es.gossan.kernel.system.communication.mail.business.ConfigMailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailSender;
import es.gossan.kernel.system.param.business.ParamGSBusiness;

public enum ClassIdEnum implements IClassIdEnum {

    /**
     * Class: generic
     */
    CLASS_GENERIC("0000", "generic"),
    /**
     * Class: {@link AbonadosDescTarifCCBusiness}
     */
    CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS("0001", AbonadosDescTarifCCBusiness.class.getName()),
    /**
     * Class: {@link IVOrdenesCCBusiness}
     */
    CLASS_IV_ORDENES_CC_BUSINESS("0002", IVOrdenesCCBusiness.class.getName()),
    /**
     * Class: {@link IVStocksAtributosCCBusiness}
     */
    CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS("0003", IVStocksAtributosCCBusiness.class.getName()),
    /**
     * Class: {@link IVOrdenListaCCBusiness}
     */
    CLASS_IV_ORDEN_LISTA_CC_BUSINESS("0004", IVOrdenListaCCBusiness.class.getName()),
    /**
     * Class: {@link ClienteCCBusiness}
     */
    CLASS_CLIENTE_CC_BUSINESS("0005", ClienteCCBusiness.class.getName()),
    /**
     * Class: {@link IVAlmacenCCBusiness}
     */
    CLASS_IV_ALMACEN_CC_BUSINESS("0006", IVAlmacenCCBusiness.class.getName()),
    /**
     * Class: {@link IVArticulosCCBusiness}
     */
    CLASS_IV_ARTICULOS_CC_BUSINESS("0007", IVArticulosCCBusiness.class.getName()),
    /**
     * Class: {@link IVCATArticulosCCBusiness}
     */
    CLASS_IV_CAT_ARTICULOS_CC_BUSINESS("0008", IVCATArticulosCCBusiness.class.getName()),
    /**
     * Class: {@link IVProveedorCCBusiness}
     */
    CLASS_IV_PROVEEDOR_CC_BUSINESS("0009", IVProveedorCCBusiness.class.getName()),
    /**
     * Class: {@link IVCTOCCBusiness}
     */
    CLASS_IV_CTO_CC_BUSINESS("0010", IVCTOCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadosCCBusiness}
     */
    CLASS_ABONADOS_CC_BUSINESS("0011", AbonadosCCBusiness.class.getName()),
    /**
     * Class: {@link CollectionCOBusiness}
     */
    CLASS_COLLECTION_CO_BUSINESS("0012", CollectionCOBusiness.class.getName()),
    /**
     * Class: {@link GossanUserDetailsManager}
     */
    CLASS_GOSSAN_USER_DETAILS_MANAGER("0013", GossanUserDetailsManager.class.getName()),
    /**
     * Class: {@link FacturaBIBusiness}
     */
    CLASS_FACTURA_BI_BUSINESS("0014", FacturaBIBusiness.class.getName()),
    /**
     * Class: {@link IntroCarteraCOBusiness}
     */
    CLASS_INTRO_CARTERA_CO_BUSINESS("0015", IntroCarteraCOBusiness.class.getName()),
    /**
     * Class: {@link CarteraCOBusiness}
     */
    CLASS_CARTERA_CO_BUSINESS("0016", CarteraCOBusiness.class.getName()),
    /**
     * Class: {@link CanceladoCOBusiness}
     */
    CLASS_CANCELADO_CO_BUSINESS("0017", CanceladoCOBusiness.class.getName()),
    /**
     * Class: {@link ClienteAtributoCCBusiness}
     */
    CLASS_CLIENTE_ATRIBUTO_CC_BUSINESS("0018", ClienteAtributoCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadoAtributoCCBusiness}
     */
    CLASS_ABONADO_ATRIBUTO_CC_BUSINESS("0019", AbonadoAtributoCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadoArticuloCCBusiness}
     */
    CLASS_ABONADO_ARTICULO_CC_BUSINESS("0020", AbonadoArticuloCCBusiness.class.getName()),
    /**
     * Class: {@link AsignacionesSPBusiness}
     */
    CLASS_ASIGNACIONES_SP_BUSINESS("0021", AsignacionesSPBusiness.class.getName()),
    /**
     * Class: {@link PaquetesMKBusiness}
     */
    CLASS_PAQUETES_MK_BUSINESS("0022", PaquetesMKBusiness.class.getName()),
    /**
     * Class: {@link ServiciosMKBusiness}
     */
    CLASS_SERVICIOS_MK_BUSINESS("0023", ServiciosMKBusiness.class.getName()),
    /**
     * Class: {@link PaqueteServicioMKBusiness}
     */
    CLASS_PAQUETE_SERVICIO_MK_BUSINESS("0024", PaqueteServicioMKBusiness.class.getName()),
    /**
     * Class: {@link AsignacionesUsuariosSPBusiness}
     */
    CLASS_ASIGNACIONES_USUARIOS_SP_BUSINESS("0025", AsignacionesUsuariosSPBusiness.class.getName()),
    // /**
    // * Class: {@link TrabajosSPBusiness}
    // */
    // CLASS_TRABAJOS_SP_BUSINESS("0026", TrabajosSPBusiness.class.getName()),
    /**
     * Class: {@link ParamGSBusiness}
     */
    CLASS_PARAM_GS_BUSINESS("0027", ParamGSBusiness.class.getName()),
    /**
     * Class: {@link DireccionCCBusiness}
     */
    CLASS_DIRECCION_CC_BUSINESS("0028", DireccionCCBusiness.class.getName()),
    /**
     * Class: {@link MailSender}
     */
    CLASS_MAILS_ENDER("0029", MailSender.class.getName()),
    /**
     * Class: {@link MailBusiness}
     */
    CLASS_MAIL_BUSINESS("0030", MailBusiness.class.getName()),
    /**
     * Class: {@link FacturaMailBusiness}
     */
    CLASS_FACTURA_MAIL_BUSINESS("0031", FacturaMailBusiness.class.getName()),
    /**
     * Class: {@link ComercialMKBusiness}
     */
    CLASS_COMERCIAL_MK_BUSINESS("0032", ComercialMKBusiness.class.getName()),
    /**
     * Class: {@link ModosTrabajoVFBusiness}
     */
    CLASS_MODOS_TRABAJO_VF_BUSINESS("0033", ModosTrabajoVFBusiness.class.getName()),
    /**
     * Class: {@link RegistrosVFBusiness}
     */
    CLASS_REGISTROS_VF_BUSINESS("0034", RegistrosVFBusiness.class.getName()),
    /**
     * Class: {@link ComunicacionesVFBusiness}
     */
    CLASS_COMUNICACIONES_VF_BUSINESS("0035", ComunicacionesVFBusiness.class.getName()),
    /**
     * Class: {@link EventosVFBusiness}
     */
    CLASS_EVENTOS_VF_BUSINESS("0036", EventosVFBusiness.class.getName()),
    /**
     * Class: {@link ExcepcionesVFBusiness}
     */
    CLASS_EXCEPCIONES_VF_BUSINESS("0037", ExcepcionesVFBusiness.class.getName()),
    /**
     * Class: {@link EmpresaBIBusiness}
     */
    CLASS_EMPRESA_BI_BUSINESS("0038", EmpresaBIBusiness.class.getName()),
    /**
     * Class: {@link CtasPagosCOBusiness}
     */
    CLASS_CTASPAGOS_CO_BUSINESS("0039", CtasPagosCOBusiness.class.getName()),

    /**
     * Class: {@link DetectarAnomaliasRegistroEventoBusiness}
     */
    CLASS_DETECTAR_ANOMALIAS_REGISTRO_EVENTO_BUSINESS("0040", DetectarAnomaliasRegistroEventoBusiness.class.getName()),

    /**
     * Class: {@link DetectarAnomaliasRegistroFacturacionBusiness}
     */
    CLASS_DETECTAR_ANOMALIAS_REGISTRO_FACTURACION_BUSINESS("0041", DetectarAnomaliasRegistroFacturacionBusiness.class.getName()),

    /**
     * Class: {@link CajasCOBusiness}
     */
    CLASS_CAJASCO_BUSINESS("0042", CajasCOBusiness.class.getName()),

    /**
     * Class: {@link SettingsVFBusiness}
     */
    CLASS_SETTINGS_VF_BUSINESS("0043", SettingsVFBusiness.class.getName()),

    /**
     * Class: {@link VerificacionAnomaliasVFBusiness}
     */
    CLASS_VERIFICACION_ANOMALIAS_VF_BUSINESS("0044", VerificacionAnomaliasVFBusiness.class.getName()),

    /**
     * Class: {@link ComunicacionesBusiness}
     */
    CLASS_COMUNICACIONES_BUSINESS("0045", ComunicacionesBusiness.class.getName()),

    /**
     * Class: {@link CargosBIBusiness}
     */
    CLASS_CARGOS_BI_BUSINESS("0046", CargosBIBusiness.class.getName()),

    /**
     * Class: {@link ClienteFacturasCCBusiness}
     */
    CLASS_CLIENTE_FACTURAS_CC_BUSINESS("0047", ClienteFacturasCCBusiness.class.getName()),

    /**
     * Class: {@link DireccionClienteCCBusiness}
     */
    CLASS_DIRECCION_CLIENTE_CC_BUSINESS("0048", DireccionClienteCCBusiness.class.getName()),

    /**
     * Class: {@link FacturaAbonadoBIBusiness}
     */
    CLASS_FACTURA_ABONADO_BI_BUSINESS("0049", FacturaAbonadoBIBusiness.class.getName()),

    /**
     * Class: {@link FacturaConceptoBIBusiness}
     */
    CLASS_FACTURA_CONCEPTO_BI_BUSINESS("0050", FacturaConceptoBIBusiness.class.getName()),

    /**
     * Class: {@link ConfigMailBusiness}
     */
    CLASS_CONFIG_MAIL_BUSINESS("0051", ConfigMailBusiness.class.getName()),

    /**
     * Class: {@link IncidenciasPasosSPBusiness}
     */
    CLASS_INCIDENCIAS_PASOS_SP_BUSINESS("0052", IncidenciasPasosSPBusiness.class.getName()),

    /**
     * Class: {@link PaqueteDominioMKBusiness}
     */
    CLASS_PAQUETE_DOMINIO_MK_BUSINESS("0053", PaqueteDominioMKBusiness.class.getName()),

    /**
     * Class: {@link CallCallesCCBusiness}
     */
    CLASS_CALL_CALLES_CC_BUSINESS("0054", CallCallesCCBusiness.class.getName()),

    /**
     * Class: {@link InformesREBusiness}
     */
    CLASS_INFORMES_RE_BUSINESS("0055", InformesREBusiness.class.getName()),

    /**
     * Class: {@link CuadrantesDescuentoMKBusiness}
     */
    CLASS_CUADRANTES_DESCUENTO_MK_BUSINESS("0056", CuadrantesDescuentoMKBusiness.class.getName()),

    /**
     * Class: {@link AgrupacionesDescuentosMKBusiness}
     */
    CLASS_AGRUPACIONES_DESCUENTOS_MK_BUSINESS("0057", AgrupacionesDescuentosMKBusiness.class.getName()),

    /**
     * Class: {@link AgrupacionesMKBusiness}
     */
    CLASS_AGRUPACIONES_MK_BUSINESS("0058", AgrupacionesMKBusiness.class.getName()),

    /**
     * Class: {@link ClientesDescuentosBIBusiness}
     */
    CLASS_CLIENTES_DESCUENTOS_BI_BUSINESS("0059", ClientesDescuentosBIBusiness.class.getName()),

    /**
     * Class: {@link ClientesBIBusiness}
     */
    CLASS_CLIENTES_BI_BUSINESS("0060", ClientesBIBusiness.class.getName()),

    /**
     * Class: {@link FacturaSimulacionAbonadoBIBusiness}
     */
    CLASS_FACTURA_SIMULACION_ABONADO_BI_BUSINESS("0061", FacturaSimulacionAbonadoBIBusiness.class.getName()),

    /**
     * Class: {@link FacturaSimulacionConceptoBIBusiness}
     */
    CLASS_FACTURA_SIMULACION_CONCEPTO_BI_BUSINESS("0062", FacturaSimulacionConceptoBIBusiness.class.getName()),

    /**
     * Class: {@link FormasPagoCOBusiness}
     */
    CLASS_FORMAS_PAGO_CO_BUSINESS("0065", FormasPagoCOBusiness.class.getName()),

    /**
     * Class: {@link RecoverPassMailBusiness}
     */
    CLASS_RECOVER_PASS_MAIL_BUSINESS("0066", RecoverPassMailBusiness.class.getName()),

    /**
     * Class: {@link AbonadoServicioCCBusiness}
     */
    CLASS_ABONADO_SERVICIO_CC_BUSINESS("0067", AbonadoServicioCCBusiness.class.getName()),

    ;

    private final String code;
    private final String name;

    private ClassIdEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return code + ": " + name;
    }
}
