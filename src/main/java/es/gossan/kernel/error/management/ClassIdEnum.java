package es.gossan.kernel.error.management;

import es.gossan.kernel.app.bi.facturacion.business.ClientesDescuentosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.EmpresaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.FacturaAbonadoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.FacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.FacturaConceptoBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.CargosBIBusiness;
import es.gossan.kernel.app.cc.abonados.business.AbonadoArticuloCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.AbonadoAtributoCCBusiness;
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
import es.gossan.kernel.security.business.GossanUserDetailsManager;
import es.gossan.kernel.system.communication.mail.business.ConfigMailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailBusiness;
import es.gossan.kernel.system.communication.mail.business.MailSender;
import es.gossan.kernel.system.param.business.ParamGSBusiness;

public enum ClassIdEnum implements IClassIdEnum {

    /**
     * Class: generic
     */
    CLASS_0000("0000", "generic"),
    /**
     * Class: {@link AbonadosDescTarifCCBusiness}
     */
    CLASS_0001("0001", AbonadosDescTarifCCBusiness.class.getName()),
    /**
     * Class: {@link IVOrdenesCCBusiness}
     */
    CLASS_0002("0002", IVOrdenesCCBusiness.class.getName()),
    /**
     * Class: {@link IVStocksAtributosCCBusiness}
     */
    CLASS_0003("0003", IVStocksAtributosCCBusiness.class.getName()),
    /**
     * Class: {@link IVOrdenListaCCBusiness}
     */
    CLASS_0004("0004", IVOrdenListaCCBusiness.class.getName()),
    /**
     * Class: {@link ClienteCCBusiness}
     */
    CLASS_0005("0005", ClienteCCBusiness.class.getName()),
    /**
     * Class: {@link IVAlmacenCCBusiness}
     */
    CLASS_0006("0006", IVAlmacenCCBusiness.class.getName()),
    /**
     * Class: {@link IVArticulosCCBusiness}
     */
    CLASS_0007("0007", IVArticulosCCBusiness.class.getName()),
    /**
     * Class: {@link IVCATArticulosCCBusiness}
     */
    CLASS_0008("0008", IVCATArticulosCCBusiness.class.getName()),
    /**
     * Class: {@link IVProveedorCCBusiness}
     */
    CLASS_0009("0009", IVProveedorCCBusiness.class.getName()),
    /**
     * Class: {@link IVCTOCCBusiness}
     */
    CLASS_0010("0010", IVCTOCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadosCCBusiness}
     */
    CLASS_0011("0011", AbonadosCCBusiness.class.getName()),
    /**
     * Class: {@link CollectionCOBusiness}
     */
    CLASS_0012("0012", CollectionCOBusiness.class.getName()),
    /**
     * Class: {@link CollectionCOBusiness}
     */
    CLASS_0013("0013", GossanUserDetailsManager.class.getName()),
    /**
     * Class: {@link FacturaBIBusiness}
     */
    CLASS_0014("0014", FacturaBIBusiness.class.getName()),
    /**
     * Class: {@link IntroCarteraCOBusiness}
     */
    CLASS_0015("0015", IntroCarteraCOBusiness.class.getName()),
    /**
     * Class: {@link CarteraCOBusiness}
     */
    CLASS_0016("0016", CarteraCOBusiness.class.getName()),
    /**
     * Class: {@link CanceladoCOBusiness}
     */
    CLASS_0017("0017", CanceladoCOBusiness.class.getName()),
    /**
     * Class: {@link ClienteAtributoCCBusiness}
     */
    CLASS_0018("0018", ClienteAtributoCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadoAtributoCCBusiness}
     */
    CLASS_0019("0019", AbonadoAtributoCCBusiness.class.getName()),
    /**
     * Class: {@link AbonadoArticuloCCBusiness}
     */
    CLASS_0020("0020", AbonadoArticuloCCBusiness.class.getName()),
    /**
     * Class: {@link AsignacionesSPBusiness}
     */
    CLASS_0021("0021", AsignacionesSPBusiness.class.getName()),
    /**
     * Class: {@link PaquetesMKBusiness}
     */
    CLASS_0022("0022", PaquetesMKBusiness.class.getName()),
    /**
     * Class: {@link ServiciosMKBusiness}
     */
    CLASS_0023("0023", ServiciosMKBusiness.class.getName()),
    /**
     * Class: {@link PaqueteServicioMKBusiness}
     */
    CLASS_0024("0024", PaqueteServicioMKBusiness.class.getName()),
    /**
     * Class: {@link AsignacionesUsuariosSPBusiness}
     */
    CLASS_0025("0025", AsignacionesUsuariosSPBusiness.class.getName()),
    // /**
    // * Class: {@link TrabajosSPBusiness}
    // */
    // CLASS_0026("0026", TrabajosSPBusiness.class.getName()),
    /**
     * Class: {@link ParamGSBusiness}
     */
    CLASS_0027("0027", ParamGSBusiness.class.getName()),
    /**
     * Class: {@link DireccionCCBusiness}
     */
    CLASS_0028("0028", DireccionCCBusiness.class.getName()),
    /**
     * Class: {@link MailSender}
     */
    CLASS_0029("0029", MailSender.class.getName()),
    /**
     * Class: {@link MailBusiness}
     */
    CLASS_0030("0030", MailBusiness.class.getName()),
    /**
     * Class: {@link FacturaMailBusiness}
     */
    CLASS_0031("0031", FacturaMailBusiness.class.getName()),
    /**
     * Class: {@link ComercialMKBusiness}
     */
    CLASS_0032("0032", ComercialMKBusiness.class.getName()),
    /**
     * Class: {@link ModosTrabajoVFBusiness}
     */
    CLASS_0033("0033", ModosTrabajoVFBusiness.class.getName()),
    /**
     * Class: {@link RegistrosVFBusiness}
     */
    CLASS_0034("0034", RegistrosVFBusiness.class.getName()),
    /**
     * Class: {@link RegistrosVFBusiness}
     */
    CLASS_0035("0035", ComunicacionesVFBusiness.class.getName()),
    /**
     * Class: {@link EventosVFBusiness}
     */
    CLASS_0036("0036", EventosVFBusiness.class.getName()),
    /**
     * Class: {@link ExcepcionesVFBusiness}
     */
    CLASS_0037("0037", ExcepcionesVFBusiness.class.getName()),
    /**
     * Class: {@link EmpresaBIBusiness}
     */
    CLASS_0038("0038", EmpresaBIBusiness.class.getName()),
    /**
     * Class: {@link CtasPagosCOBusiness}
     */
    CLASS_0039("0039", CtasPagosCOBusiness.class.getName()),

    /**
     * Class: {@link DetectarAnomaliasRegistroEventoBusiness}
     */
    CLASS_0040("0040", DetectarAnomaliasRegistroEventoBusiness.class.getName()),

    /**
     * Class: {@link DetectarAnomaliasRegistroFacturacionBusiness}
     */
    CLASS_0041("0041", DetectarAnomaliasRegistroFacturacionBusiness.class.getName()),

    /**
     * Class: {@link CajasCOBusiness}
     */
    CLASS_0042("0042", CajasCOBusiness.class.getName()),

    /**
     * Class: {@link SettingsVFBusiness}
     */
    CLASS_0043("0043", SettingsVFBusiness.class.getName()),

    /**
     * Class: {@link SettingsVFBusiness}
     */
    CLASS_0044("0044", VerificacionAnomaliasVFBusiness.class.getName()),

    /**
     * Class: {@link ComunicacionesBusiness}
     */
    CLASS_0045("0045", ComunicacionesBusiness.class.getName()),

    /**
     * Class: {@link CargosBIBusiness}
     */
    CLASS_0046("0046", CargosBIBusiness.class.getName()),

    /**
     * Class: {@link ClienteFacturasCCBusiness}
     */
    CLASS_0047("0047", ClienteFacturasCCBusiness.class.getName()),

    /**
     * Class: {@link DireccionClienteCCBusiness}
     */
    CLASS_0048("0048", DireccionClienteCCBusiness.class.getName()),

    /**
     * Class: {@link FacturaAbonadoBIBusiness}
     */
    CLASS_0049("0049", FacturaAbonadoBIBusiness.class.getName()),

    /**
     * Class: {@link FacturaConceptoBIBusiness}
     */
    CLASS_0050("0050", FacturaConceptoBIBusiness.class.getName()),

    /**
     * Class: {@link ConfigMailBusiness}
     */
    CLASS_0051("0051", ConfigMailBusiness.class.getName()),

    /**
     * Class: {@link IncidenciasPasosSPBusiness}
     */
    CLASS_0052("0052", IncidenciasPasosSPBusiness.class.getName()),

    /**
     * Class: {@link PaqueteDominioMKBusiness}
     */
    CLASS_0053("0053", PaqueteDominioMKBusiness.class.getName()),

    /**
     * Class: {@link CallCallesCCBusiness}
     */
    CLASS_0054("0054", CallCallesCCBusiness.class.getName()),

    /**
     * Class: {@link InformesREBusiness}
     */
    CLASS_0055("0055", InformesREBusiness.class.getName()),

    /**
     * Class: {@link CuadrantesDescuentoMKBusiness}
     */
    CLASS_0056("0056", CuadrantesDescuentoMKBusiness.class.getName()),

    /**
     * Class: {@link AgrupacionesDescuentosMKBusiness}
     */
    CLASS_0057("0057", AgrupacionesDescuentosMKBusiness.class.getName()),

    /**
     * Class: {@link AgrupacionesMKBusiness}
     */
    CLASS_0058("0058", AgrupacionesMKBusiness.class.getName()),

    /**
     * Class: {@link ClientesDescuentosBIBusiness}
     */
    CLASS_0059("0059", ClientesDescuentosBIBusiness.class.getName()),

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
