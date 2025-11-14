package es.gossan.kernel.app.bi.facturacion.exportar.business;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoAbonoEnum;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.it.aeat.sii.suministroinformacion.ClaveTipoComunicacionType;
import es.gossan.it.aeat.sii.suministroinformacion.ClaveTipoFacturaType;
import es.gossan.it.aeat.sii.suministroinformacion.CountryType2;
import es.gossan.it.aeat.sii.suministroinformacion.DetalleExentaType;
import es.gossan.it.aeat.sii.suministroinformacion.DetalleIVAEmitidaType;
import es.gossan.it.aeat.sii.suministroinformacion.IDFacturaARType;
import es.gossan.it.aeat.sii.suministroinformacion.ObjectFactory;
import es.gossan.it.aeat.sii.suministroinformacion.SujetaType;
import es.gossan.it.aeat.sii.suministroinformacion.TipoOperacionSujetaNoExentaType;
import es.gossan.it.aeat.sii.suministrolr.LRfacturasEmitidasType;
import es.gossan.it.aeat.sii.suministrolr.SuministroLRFacturasEmitidas;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaConceptoBIBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AEATGenerarSII implements IAEATGenerarSII {

    private static final Logger logger = LoggerFactory.getLogger(AEATGenerarSII.class);

    private DecimalFormat siiNumberFormat;
    private SimpleDateFormat sdfYear;
    private SimpleDateFormat sdfMonth;
    private SimpleDateFormat sdfDate;
    private ObjectFactory siiObjectFactory;

    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;

    public AEATGenerarSII(IFacturaBIBusiness facturaBIBusiness, IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        super();
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
        this.facturaBIBusiness = facturaBIBusiness;

        siiNumberFormat = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);
        sdfYear = new SimpleDateFormat("yyyy");
        sdfMonth = new SimpleDateFormat("MM");
        sdfDate = new SimpleDateFormat("dd-MM-yyyy");

        siiObjectFactory = new ObjectFactory();
    }

    public double roundNumber(double number) {
        return roundNumber(number, 2);
    }

    private double roundNumber(double number, int decimales) {
        return BigDecimal.valueOf(number).setScale(decimales, RoundingMode.HALF_UP).doubleValue();
    }

    public String formatNumber(double number) {
        return StringUtils.replace(siiNumberFormat.format(number), ",", ".");
    }

    @Override
    public SuministroLRFacturasEmitidas generar(ClaveTipoComunicacionType tipoComunicacion, EmpresaBIDTO empresa, int idFicheroSii,
            List<FacturaBIDTO> facturas) throws BusinessException, ApiException {

        SuministroLRFacturasEmitidas suministro = crearCabecera(tipoComunicacion, empresa);

        LRfacturasEmitidasType facturaXML = null;
        for (FacturaBIDTO facturaGossan : facturas) {
            try {
                facturaXML = crearFactura(suministro, facturaGossan);
                facturaXML.getFacturaExpedida().setTipoDesglose(siiObjectFactory.createFacturaExpedidaTypeTipoDesglose());

                incluirContraParte(facturaXML, facturaGossan);

                incluirDetalleImpuestos(facturaXML, facturaGossan);

                suministro.getRegistroLRFacturasEmitidas().add(facturaXML);

                actualizarFactura(facturaGossan, idFicheroSii);
            } catch (Exception ex) {
                logger.error(facturaGossan.getId().toString());
                logger.error(ex.getMessage());
                throw ex;
            }

        }

        return suministro;
    }

    private LRfacturasEmitidasType crearFactura(SuministroLRFacturasEmitidas suministro, FacturaBIDTO facturaGossan) throws BusinessException {

        LRfacturasEmitidasType facturaXML = new LRfacturasEmitidasType();

        // periodo impositivo
        facturaXML.setPeriodoLiquidacion(siiObjectFactory.createRegistroSiiPeriodoLiquidacion());
        facturaXML.getPeriodoLiquidacion().setEjercicio(sdfYear.format(facturaGossan.getFecEmision()));
        facturaXML.getPeriodoLiquidacion().setPeriodo(sdfMonth.format(facturaGossan.getFecEmision()));

        // id factura
        facturaXML.setIDFactura(siiObjectFactory.createIDFacturaExpedidaType());
        facturaXML.getIDFactura().setIDEmisorFactura(siiObjectFactory.createIDFacturaExpedidaTypeIDEmisorFactura());
        facturaXML.getIDFactura().getIDEmisorFactura().setNIF(suministro.getCabecera().getTitular().getNIF());
        facturaXML.getIDFactura().setFechaExpedicionFacturaEmisor(sdfDate.format(facturaGossan.getFecEmision()));
        facturaXML.getIDFactura().setNumSerieFacturaEmisor(StringUtils.substring(facturaGossan.getNumFactura(), 0, 60));

        // datos de factura
        facturaXML.setFacturaExpedida(siiObjectFactory.createFacturaExpedidaType());

        facturaXML.getFacturaExpedida().setRefExterna(String.valueOf(facturaGossan.getId()));

        if (facturaGossan.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            facturaXML.getFacturaExpedida().setTipoFactura(setClaveTipoFacturaType(facturaGossan));
            facturaXML.getFacturaExpedida().setTipoRectificativa("I");
            FacturaBIDTO datosFactura = facturaBIBusiness.findHeader(new FacturaBIDTO(facturaGossan.getNumFactref()));
            if (datosFactura != null) {
                facturaXML.getFacturaExpedida().setFacturasRectificadas(siiObjectFactory.createFacturaTypeFacturasRectificadas());
                IDFacturaARType fref = siiObjectFactory.createIDFacturaARType();
                fref.setFechaExpedicionFacturaEmisor(sdfDate.format(datosFactura.getFecEmision()));
                fref.setNumSerieFacturaEmisor(datosFactura.getNumFactura());
                facturaXML.getFacturaExpedida().getFacturasRectificadas().getIDFacturaRectificada().add(fref);
            }
        } else {
            facturaXML.getFacturaExpedida().setTipoFactura(ClaveTipoFacturaType.F_1);
        }

        actualizarImporteTotalFactura(facturaGossan, facturaXML);

        facturaXML.getFacturaExpedida().setDescripcionOperacion(String.valueOf(facturaGossan.getClienteDTO().getId()) + " - "
                + facturaGossan.getClienteDTO().getName() + " - " + facturaGossan.getNumFactura());

        facturaXML.getFacturaExpedida().setClaveRegimenEspecialOTrascendencia("01");
        return facturaXML;
    }

    private static ClaveTipoFacturaType setClaveTipoFacturaType(FacturaBIDTO factura) {

        // Existe 4 posibles valores R1 | R2 | R3 | R4,
        // en https://dfb.microsoftcrmportals.com/es-ES/ARTICULO/?CODE=KA-01695 se ofrece más información.

        switch (TipoAbonoEnum.valueOf(factura.getTipoAbono().toString())) {
            case ART_80_1_80_2_ERROR_FUNDADO_EN_DERECHO:
                return ClaveTipoFacturaType.R_1;
            case ART_80_3:
                return ClaveTipoFacturaType.R_2;
            case ART_80_4:
                return ClaveTipoFacturaType.R_3;
            case RESTO:
                return ClaveTipoFacturaType.R_4;
            default:
                throw new IllegalArgumentException(
                        String.format("%s=%s", TipoAbonoEnum.class, TipoAbonoEnum.valueOf(factura.getTipoAbono().toString())));
        }
    }

    private void actualizarImporteTotalFactura(FacturaBIDTO facturaGossan, LRfacturasEmitidasType facturaXML) {
        facturaXML.getFacturaExpedida().setImporteTotal(formatNumber(roundNumber(facturaGossan.getTotFactura())));
        if (facturaGossan.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            facturaXML.getFacturaExpedida().setImporteTotal("-" + facturaXML.getFacturaExpedida().getImporteTotal());
        }
    }

    private SuministroLRFacturasEmitidas crearCabecera(ClaveTipoComunicacionType tipoComunicacion, EmpresaBIDTO empresa) {
        SuministroLRFacturasEmitidas suministro = new SuministroLRFacturasEmitidas();

        // cabecera
        suministro.setCabecera(siiObjectFactory.createCabeceraSii());
        suministro.getCabecera().setTipoComunicacion(tipoComunicacion);
        suministro.getCabecera().setIDVersionSii("1.1");
        suministro.getCabecera().setTitular(siiObjectFactory.createPersonaFisicaJuridicaESType());
        suministro.getCabecera().getTitular().setNIF(empresa.getCif());
        suministro.getCabecera().getTitular().setNombreRazon(empresa.getName());

        return suministro;
    }

    private void incluirContraParte(LRfacturasEmitidasType facturaXML, FacturaBIDTO f) {

        // contraparte
        facturaXML.getFacturaExpedida().setContraparte(siiObjectFactory.createPersonaFisicaJuridicaType());

        // identificador contraparte

        // CASO CIF DNI NIF
        if (f.getClienteDTO().getTipoIdentificador().getId().intValue() == TipoIdentificacionEnum.CIF.getValue()

                || f.getClienteDTO().getTipoIdentificador().getId().intValue() == TipoIdentificacionEnum.DNI.getValue()

                || f.getClienteDTO().getTipoIdentificador().getId().intValue() == TipoIdentificacionEnum.NIF.getValue()) {
            if (!f.getClienteDTO().getCensado()) {
                facturaXML.getFacturaExpedida().getContraparte().setIDOtro(siiObjectFactory.createIDOtroType());
                facturaXML.getFacturaExpedida().getContraparte().getIDOtro().setCodigoPais(CountryType2.ES);
                facturaXML.getFacturaExpedida().getContraparte().getIDOtro()
                        .setID(StringUtils.replace(StringUtils.replace(f.getClienteDTO().getTxtIndfiscal(), "-", ""), " ", ""));
                facturaXML.getFacturaExpedida().getContraparte().getIDOtro().setIDType("07");
            } else {
                facturaXML.getFacturaExpedida().getContraparte()
                        .setNIF(StringUtils.replace(StringUtils.replace(f.getClienteDTO().getTxtIndfiscal(), "-", ""), " ", ""));
            }
        } else {

            // CASO NIE CENSADO
            if (f.getClienteDTO().getTipoIdentificador().getId().intValue() == TipoIdentificacionEnum.NIE.getValue()
                    && f.getClienteDTO().getCensado()) {
                facturaXML.getFacturaExpedida().getContraparte()
                        .setNIF(StringUtils.replace(StringUtils.replace(f.getClienteDTO().getTxtIndfiscal(), "-", ""), " ", ""));
            } else {
                // CASO PASAPORTE, NIE NO CENSADO Y OTROS
                facturaXML.getFacturaExpedida().getContraparte().setIDOtro(siiObjectFactory.createIDOtroType());
                if (f.getClienteDTO().getNacionalidad() != null && f.getClienteDTO().getNacionalidad().getId() != null
                        && f.getClienteDTO().getNacionalidad().getCodIso() != null) {
                    facturaXML.getFacturaExpedida().getContraparte().getIDOtro()
                            .setCodigoPais(CountryType2.fromValue(f.getClienteDTO().getNacionalidad().getCodIso()));
                }
                facturaXML.getFacturaExpedida().getContraparte().getIDOtro()
                        .setID(StringUtils.replace(StringUtils.replace(f.getClienteDTO().getTxtIndfiscal(), "-", ""), " ", ""));
                if (f.getClienteDTO().getTipoIdentificador().getId().intValue() == TipoIdentificacionEnum.PASAPORTE.getValue()) {
                    facturaXML.getFacturaExpedida().getContraparte().getIDOtro().setIDType("03");
                } else {
                    facturaXML.getFacturaExpedida().getContraparte().getIDOtro().setIDType("06");
                }
            }
        }

        facturaXML.getFacturaExpedida().getContraparte().setNombreRazon(f.getClienteDTO().getNameReverse());
    }

    private void incluirDetalleImpuestos(LRfacturasEmitidasType facturaXML, FacturaBIDTO facturaGossan) throws BusinessException, ApiException {

        SujetaType sujeta = siiObjectFactory.createSujetaType();

        facturaXML.getFacturaExpedida().getTipoDesglose().setDesgloseFactura(siiObjectFactory.createTipoSinDesgloseType());
        facturaXML.getFacturaExpedida().getTipoDesglose().getDesgloseFactura().setSujeta(sujeta);

        List<FacturaConceptoBIDTO> totalConceptos = obtenerImpuestosFactura(facturaGossan.getId());
        Map<Long, FacturaConceptoBIDTO> conceptosBase = new TreeMap<>();
        Map<Long, FacturaConceptoBIDTO> exentos = new TreeMap<>();
        List<FacturaConceptoBIDTO> impuestos = new ArrayList<>(3);

        for (FacturaConceptoBIDTO concepto : totalConceptos) {
            if (concepto.getTipConcepto().longValue() == TipoConceptoEnum.CARGOS.getValue()) {
                conceptosBase.put(concepto.getIndOrden(), concepto);
                exentos.put(concepto.getIndOrden(), concepto);
            } else if (concepto.getTipConcepto().longValue() == TipoConceptoEnum.IMPUESTO.getValue()) {
                impuestos.add(concepto);
            }
        }

        facturaGossan.setTotNeto(0d);
        facturaGossan.setAcumIva(0d);
        facturaGossan.setTotFactura(0d);
        facturaGossan.setTotPagar(0d);

        double acumuladoRetenciones = 0d;
        for (FacturaConceptoBIDTO impuestoConcepto : impuestos) {
            if (esRetencion(impuestoConcepto)) {
                acumuladoRetenciones += impuestoConcepto.getImpFacturable();
            } else {
                incluirImpuesto(facturaGossan, sujeta, impuestoConcepto, conceptosBase, exentos);
            }
        }

        if (!exentos.isEmpty())
            incluirDetalleExento(facturaGossan, sujeta, exentos);

        if (acumuladoRetenciones > 0) {
            facturaGossan.setTotFactura(facturaGossan.getTotFactura() + acumuladoRetenciones);
        }

        actualizarImporteTotalFactura(facturaGossan, facturaXML);
    }

    private List<FacturaConceptoBIDTO> obtenerImpuestosFactura(Long facturaId) throws BusinessException, ApiException {
        try {
            return facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(facturaId));
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private boolean esRetencion(FacturaConceptoBIDTO impuestoConcepto) {
        return impuestoConcepto.getIndDebe() != null && impuestoConcepto.getIndDebe().intValue() == 0;
    }

    private void incluirImpuesto(FacturaBIDTO factura, SujetaType desglose, FacturaConceptoBIDTO impuestoConcepto,
            Map<Long, FacturaConceptoBIDTO> conceptos, Map<Long, FacturaConceptoBIDTO> exentos) {

        if (desglose.getNoExenta() == null) {
            desglose.setNoExenta(siiObjectFactory.createSujetaTypeNoExenta());
            desglose.getNoExenta().setTipoNoExenta(TipoOperacionSujetaNoExentaType.S_1);
            desglose.getNoExenta().setDesgloseIVA(siiObjectFactory.createSujetaTypeNoExentaDesgloseIVA());
        }

        DetalleIVAEmitidaType impuesto = siiObjectFactory.createDetalleIVAEmitidaType();
        impuesto.setTipoImpositivo(formatNumber(roundNumber(impuestoConcepto.getPrcImpuesto())));

        BigDecimal base = calcularBase(impuestoConcepto, conceptos, exentos);

        double roundBase = roundNumber(base.doubleValue());
        double roundCuotaRepercutiva = roundNumber(base.multiply(BigDecimal.valueOf(impuestoConcepto.getPrcImpuesto() / 100)).doubleValue());

        impuesto.setBaseImponible(formatNumber(roundBase));
        impuesto.setCuotaRepercutida(formatNumber(roundCuotaRepercutiva));

        if (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            impuesto.setBaseImponible("-" + impuesto.getBaseImponible());
            impuesto.setCuotaRepercutida("-" + impuesto.getCuotaRepercutida());
        }
        desglose.getNoExenta().getDesgloseIVA().getDetalleIVA().add(impuesto);

        // Actualizo los totales de la factura para evitar problemas por redondeo
        factura.setTotNeto(factura.getTotNeto() + roundBase);
        factura.setAcumIva(factura.getAcumIva() + roundCuotaRepercutiva);
        factura.setTotFactura(factura.getTotFactura() + roundBase + roundCuotaRepercutiva);
        factura.setTotPagar(factura.getTotFactura());
    }

    private BigDecimal calcularBase(FacturaConceptoBIDTO impuestoConcepto, Map<Long, FacturaConceptoBIDTO> conceptos,
            Map<Long, FacturaConceptoBIDTO> exentos) {

        BigDecimal base = BigDecimal.ZERO;
        if (conceptos.size() <= 600) {
            Long[] idConceptos = conceptosAplicables(impuestoConcepto);
            for (Long id : idConceptos) {
                base = base.add(BigDecimal.valueOf(obtenerImporteConcepto(conceptos.get(id))));
                exentos.remove(id);
            }
        } else {
            base = base.add(BigDecimal.valueOf(impuestoConcepto.getImpFacturable()))
                    .multiply(BigDecimal.valueOf(100 / impuestoConcepto.getPrcImpuesto()));
            exentos.clear();
        }

        return base;
    }

    private double obtenerImporteConcepto(FacturaConceptoBIDTO concepto) {
        int signo = 1;
        if (concepto.getTipConcepto().longValue() == TipoConceptoEnum.CARGOS.getValue() && concepto.getIndDebe() == 0) {
            signo = -1;
        }
        return concepto.getImpFacturable() * signo;
    }

    private Long[] conceptosAplicables(FacturaConceptoBIDTO impuestoConcepto) {
        String relacionConceptos = impuestoConcepto.getTxtRelacion();

        if (!StringUtils.isBlank(impuestoConcepto.getTxtRelacion2())) {
            relacionConceptos += impuestoConcepto.getTxtRelacion2();
        }

        String[] slineas = StringUtils.split(relacionConceptos, Constantes.App.FACTURA_TOKEN_IMP);
        if (slineas.length > 0) {
            Long[] idConceptos = new Long[slineas.length];
            for (int i = 0; i < slineas.length; i++)
                idConceptos[i] = Long.parseLong(slineas[i]);
            return idConceptos;
        }
        return new Long[] {};
    }

    private void incluirDetalleExento(FacturaBIDTO factura, SujetaType sujeta, Map<Long, FacturaConceptoBIDTO> exentos) {
        sujeta.setExenta(siiObjectFactory.createSujetaTypeExenta());
        DetalleExentaType detalleExenta = siiObjectFactory.createDetalleExentaType();

        double totalExento = 0d;
        for (FacturaConceptoBIDTO conceptoExento : exentos.values()) {
            totalExento += obtenerImporteConcepto(conceptoExento);
        }

        detalleExenta.setBaseImponible(formatNumber(roundNumber(totalExento)));
        if (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            detalleExenta.setBaseImponible("-" + detalleExenta.getBaseImponible());
        }
        sujeta.getExenta().getDetalleExenta().add(detalleExenta);

        // Actualizo los totales de la factura para evitar problemas por redondeo
        factura.setTotFactura(factura.getTotFactura() + totalExento);
        factura.setTotPagar(factura.getTotFactura());
    }

    private void actualizarFactura(FacturaBIDTO factura, Integer idLibro) {
        try {
            FacturaBIDTO facturaActualizar = new FacturaBIDTO(factura.getId());
            facturaActualizar.setIndLibroIva(idLibro);
            facturaBIBusiness.actualizarFacturasLibroIva(facturaActualizar);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }
}
