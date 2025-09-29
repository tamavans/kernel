package es.gossan.kernel.app.mk.business;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IDatosGeneralesBIBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.mk.mapper.ServiciosMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServiciosMKBusiness extends AdapterBasicBusiness<ServiciosMKDTO, ServiciosMKMapper> implements IServiciosMKBusiness {

    private static final long serialVersionUID = 2475513908939583331L;

    private static final Logger logger = LoggerFactory.getLogger(ServiciosMKBusiness.class);

    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String FEC_DESDE = "fecDesde";
    private static final String PRODUCTO = "producto";
    private static final String PRODUCTO_ID = "producto.id";
    private static final String IND_ADELANTADO = "IndAdelantado";
    private static final String IND_FACTURACION = "indFacturacion";
    private static final String IND_PROVISIONABLE = "indProvisonable";
    private static final String IND_VISIBLE_FACTURA = "indVisibleFactura";
    private static final String ANADIR_ETIQUETA_MES = "anadirEtiquetaMes";
    private static final String ANADIR_ETIQUETA_TRIMES = "anadirEtiquetaTriMes";

    private static final String TOKEN_MONTH = "%MONTH%";
    private static final String TOKEN_MONTH3 = "%MONTH3%";
    private static final String TOKEN_TXT_TERMINAL = "%TXT_TERMINAL%";
    private static final Integer DESCRIPCION_MAX_LENGTH = 100;

    private IConceptosBIBusiness conceptosBIBusiness;
    private IDatosGeneralesBIBusiness datosGeneralesBIBusiness;
    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validar(dto);

        DatosGeneralesBIDTO datosGenerales = datosGeneralesBIBusiness.obtenerDatosGenerales();

        crearConceptos(dto, datosGenerales);

        Long codCtacontable = establecerCodCtaContable(dto);

        dto.getConceptoCargo().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoCargo());

        dto.getConceptoCargoDevolucion().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoCargoDevolucion().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoCargoDevolucion());

        dto.getConceptoDescuento().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoDescuento().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoDescuento());

        dto.getConceptoDescuentoDevolucion().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoDescuentoDevolucion().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoDescuentoDevolucion());

        dto.setIndProvisonable(false);

        if (dto.getIndVisibleFactura() == null) {
            dto.setIndVisibleFactura(false);
        }
    }

    private Long establecerCodCtaContable(ServiciosMKDTO dto) throws BusinessException {
        Long codCtacontable = null;
        if (dto.getCodCtacontable() != null) {
            codCtacontable = dto.getCodCtacontable();
        } else {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CTA_CONTABLE_DEFECTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    codCtacontable = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    codCtacontable = null;
                    logger.warn(ex.getMessage());
                }
            }
        }
        return codCtacontable;
    }

    private void crearConceptos(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {
        setConceptoCargo(dto, datosGenerales);
        setConceptoDevolucionCargo(dto, datosGenerales);
        setConceptoDescuentoCargo(dto, datosGenerales);
        setConceptoDevolucionDescuentoCargo(dto, datosGenerales);
    }

    private void setConceptoCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {

        String nombre = setEtiquetasDescripcion(dto);

        // 1 Cargo a cliente, debe pagar; 2 - descuento; 3, --Cargo (devolución)
        Long indDebe = (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) ? 1L : 0L; // 0 Abono,
                                                                                                                      // 1 Cargo a cliente
                                                                                                                      // (debe pagarnos)
        Long tipConcepto = TipoConceptoEnum.CARGOS.getValue().longValue();

        ConceptosBIDTO concepto = setConcepto(dto, datosGenerales, nombre, indDebe, tipConcepto);

        dto.setConceptoCargo(concepto);
    }

    private void setConceptoDevolucionCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {

        String nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DEVOLUCION_CARGO, setEtiquetasDescripcion(dto));

        // 1 Cargo a cliente, debe pagar; 2 - descuento; 3, --Cargo (devolución)
        Long indDebe = (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) ? 0L : 1L; // 0 Abono,
                                                                                                                      // 1 Cargo a cliente
                                                                                                                      // (debe pagarnos)
        Long tipConcepto = TipoConceptoEnum.CARGOS.getValue().longValue();

        ConceptosBIDTO concepto = setConcepto(dto, datosGenerales, nombre, indDebe, tipConcepto);

        dto.setConceptoCargoDevolucion(concepto);
    }

    private void setConceptoDescuentoCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {

        String nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO, setEtiquetasDescripcion(dto));

        // 1 Cargo a cliente, debe pagar; 2 - descuento; 3, --Cargo (devolución)
        Long indDebe = (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) ? 0L : 1L; // 0 Abono,
                                                                                                                      // 1 Cargo a cliente
                                                                                                                      // (debe pagarnos)
        Long tipConcepto = TipoConceptoEnum.DESCUENTO.getValue().longValue();

        ConceptosBIDTO concepto = setConcepto(dto, datosGenerales, nombre, indDebe, tipConcepto);

        dto.setConceptoDescuento(concepto);
    }

    private void setConceptoDevolucionDescuentoCargo(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {

        String nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO_DEV, setEtiquetasDescripcion(dto));

        // 1 Cargo a cliente, debe pagar; 2 - descuento; 3, --Cargo (devolución)
        Long indDebe = (dto.getTipoConcepto() != null && dto.getTipoConcepto() == TipoConceptoEnum.CARGOS) ? 1L : 0L; // 0 Abono,
                                                                                                                      // 1 Cargo a cliente
                                                                                                                      // (debe pagarnos)
        Long tipConcepto = TipoConceptoEnum.DESCUENTO.getValue().longValue();

        ConceptosBIDTO concepto = setConcepto(dto, datosGenerales, nombre, indDebe, tipConcepto);

        dto.setConceptoDescuentoDevolucion(concepto);
    }

    private ConceptosBIDTO setConcepto(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales, String nombre, Long indDebe, Long tipConcepto) {

        ConceptosBIDTO concepto = new ConceptosBIDTO();

        concepto.setName(nombre);
        concepto.setProducto(dto.getProducto());
        concepto.setIndDebe(indDebe);
        concepto.setTipConcepto(tipConcepto);
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        concepto.setIndAdelantado(dto.getIndAdelantado().getValue().longValue()); // modo cobro
        concepto.setConceptoCobros(new ConceptosCODTO((indDebe == 1) ? ConceptoCobroEnum.CARGO.getValue() : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);
        concepto.setGrpservicios(formatoGrpServicios(dto, concepto));

        return concepto;
    }

    private List<GRPServicioConceptoDTO> formatoGrpServicios(ServiciosMKDTO dto, ConceptosBIDTO concepto) {

        GRPServicioConceptoDTO grp = new GRPServicioConceptoDTO();

        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        return Arrays.asList(grp);
    }

    @Override
    protected void beforeModify(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {

        super.beforeModify(dto);

        validar(dto);

        if (dto.getIndProvisonable() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, IND_PROVISIONABLE);
        if (dto.getIndVisibleFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, IND_VISIBLE_FACTURA);

        ServiciosMKDTO dtoOld = this.findById(dto);

        if (dto.getConceptoCargo() == null) {
            dto.setConceptoCargo(dtoOld.getConceptoCargo());
        }

        if (dto.getConceptoDescuento() == null) {
            dto.setConceptoDescuento(dtoOld.getConceptoDescuento());
        }

        if (dto.getConceptoCargoDevolucion() == null) {
            dto.setConceptoCargoDevolucion(dtoOld.getConceptoCargoDevolucion());
        }

        if (dto.getConceptoDescuentoDevolucion() == null) {
            dto.setConceptoDescuentoDevolucion(dtoOld.getConceptoDescuentoDevolucion());
        }
    }

    @Override
    protected void afterModify(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {

        super.afterModify(dto);

        List<ConceptosBIDTO> conceptos = Arrays.asList( //
                dto.getConceptoCargo(), //
                dto.getConceptoDescuento(), //
                dto.getConceptoCargoDevolucion(), //
                dto.getConceptoDescuentoDevolucion());

        for (ConceptosBIDTO concepto : conceptos) {

            if (concepto == null || concepto.getId() == null)
                continue;

            concepto = conceptosBIBusiness.findById(concepto);

            boolean modificado = false;

            modificado |= actualizarCuentaContable(dto, concepto);
            modificado |= actualizarIndAdelantado(dto, concepto);
            modificado |= actualizarEtiquetasConcepto(dto, concepto);
            modificado |= actualizarNombresConcepto(dto, concepto);

            if (modificado) {
                conceptosBIBusiness.actualizarPorServicio(concepto);
            }

            actualizarProducto(dto, concepto);
        }
    }

    private boolean actualizarCuentaContable(ServiciosMKDTO dto, ConceptosBIDTO concepto) {

        if (dto.getCodCtacontable() != null && dto.getCodCtacontable().longValue() > 0) {
            concepto.setCodCtacontable(dto.getCodCtacontable());
            return true;
        }

        return false;
    }

    private boolean actualizarIndAdelantado(ServiciosMKDTO dto, ConceptosBIDTO concepto) {

        if (dto.getIndAdelantado() != null
                && (concepto.getIndAdelantado() == null || !dto.getIndAdelantado().getValue().equals(concepto.getIndAdelantado().intValue()))) {
            concepto.setIndAdelantado(dto.getIndAdelantado().getValue().longValue());
            return true;
        }

        return false;
    }

    private boolean actualizarEtiquetasConcepto(ServiciosMKDTO dto, ConceptosBIDTO concepto) {

        boolean modificado = false;
        boolean anadirEtiquetaMes = Boolean.TRUE.equals(dto.getAnadirEtiquetaMes()) && Boolean.FALSE.equals(dto.getAnadirEtiquetaTriMes());
        boolean anadirEtiquetaTriMes = Boolean.TRUE.equals(dto.getAnadirEtiquetaTriMes()) && Boolean.FALSE.equals(dto.getAnadirEtiquetaMes());

        if (dto.getIndFacturacion() != null && dto.getIndFacturacion().getValue() == 1) {
            modificado |= actualizarEtiqueta(concepto, TOKEN_MONTH, anadirEtiquetaMes);
            modificado |= actualizarEtiqueta(concepto, TOKEN_MONTH3, anadirEtiquetaTriMes);
        } else {
            modificado |= actualizarEtiqueta(concepto, TOKEN_MONTH, false);
            modificado |= actualizarEtiqueta(concepto, TOKEN_MONTH3, false);
        }

        modificado |= actualizarEtiqueta(concepto, TOKEN_TXT_TERMINAL, Boolean.TRUE.equals(dto.getAnadirEtiquetaAbonado()));

        return modificado;
    }

    private boolean actualizarEtiqueta(ConceptosBIDTO concepto, String etiqueta, boolean anadirEtiqueta) {

        String nombre = concepto.getName();
        boolean tieneEtiqueta = StringUtils.contains(nombre, etiqueta);

        if (anadirEtiqueta && !tieneEtiqueta) {
            concepto.setName(formatoDescripcionEtiqueta(nombre, etiqueta));
            return true;
        }
        if (!anadirEtiqueta && tieneEtiqueta) {
            concepto.setName(eliminarEtiqueta(nombre, etiqueta));
            return true;
        }

        return false;
    }

    private boolean actualizarNombresConcepto(ServiciosMKDTO dto, ConceptosBIDTO concepto) {

        boolean actualizarNombres = !StringUtils.isBlank(dto.getOldName())
                && !StringUtils.equalsIgnoreCase(dto.getName().trim(), dto.getOldName().trim());

        if (actualizarNombres && StringUtils.containsIgnoreCase(concepto.getName(), dto.getOldName())) {
            concepto.setName(StringUtils.replaceOnce(concepto.getName(), dto.getOldName().trim(), dto.getName().trim()).trim());
            return true;
        }

        return false;
    }

    private void actualizarProducto(ServiciosMKDTO dto, ConceptosBIDTO concepto) throws BusinessException {

        if (dto.getProducto() != null && dto.getProducto().getId() != null
                && (concepto.getProducto() == null || !dto.getProducto().getId().equals(concepto.getProducto().getId()))) {
            concepto.setProducto(dto.getProducto());
            conceptosBIBusiness.actualizarProducto(concepto);
        }
    }

    private String setEtiquetasDescripcion(ServiciosMKDTO dto) {

        String descripcion = dto.getName();
        boolean anadirEtiquetaMes = Boolean.TRUE.equals(dto.getAnadirEtiquetaMes()) && Boolean.FALSE.equals(dto.getAnadirEtiquetaTriMes());
        boolean anadirEtiquetaTriMes = Boolean.TRUE.equals(dto.getAnadirEtiquetaTriMes()) && Boolean.FALSE.equals(dto.getAnadirEtiquetaMes());

        if (anadirEtiquetaMes) {
            descripcion = formatoDescripcionEtiqueta(descripcion, TOKEN_MONTH);
        }
        if (anadirEtiquetaTriMes) {
            descripcion = formatoDescripcionEtiqueta(descripcion, TOKEN_MONTH3);
        }
        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaAbonado())) {
            descripcion = formatoDescripcionEtiqueta(descripcion, TOKEN_TXT_TERMINAL);
        }

        return descripcion.trim();
    }

    private String formatoDescripcionEtiqueta(String descripcion, String etiqueta) {
        return formatoDescripcionMaxLength(descripcion) + " " + etiqueta;
    }

    private String formatoDescripcionMaxLength(String descripcion) {

        String descripcionTrim = descripcion.trim();

        if (descripcionTrim.length() > DESCRIPCION_MAX_LENGTH) {
            return descripcionTrim.substring(0, DESCRIPCION_MAX_LENGTH);
        } else {
            return descripcionTrim;
        }
    }

    private String eliminarEtiqueta(String nombre, String etiqueta) {
        return StringUtils.replace(nombre, etiqueta, StringUtils.EMPTY).trim();
    }

    private void validar(ServiciosMKDTO dto) throws ApiException {

        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, NAME);

        if (dto.getFecDesde() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, FEC_DESDE);

        if (dto.getProducto() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PRODUCTO);

        if (dto.getProducto().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, PRODUCTO_ID);

        if (dto.getIndAdelantado() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, IND_ADELANTADO);

        if (dto.getIndFacturacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, IND_FACTURACION);

        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaMes()) && Boolean.TRUE.equals(dto.getAnadirEtiquetaTriMes()))
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0016, ANADIR_ETIQUETA_MES, ANADIR_ETIQUETA_TRIMES);

        dto.setName(StringUtils.trim(dto.getName()));
    }

    @Override
    public void modifyAll(List<ServiciosMKDTO> servicios) throws RuleException, BusinessException, ApiException {
        if (servicios != null && !servicios.isEmpty()) {
            for (ServiciosMKDTO item : servicios) {
                modify(item);
            }
        }
    }

    @Override
    public List<String> obtenerPaquetes(ServiciosMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0001);
        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0002, ID);
        if (dto.getId().longValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0005, ID);

        try {
            return getDao().obtenerPaquetes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_SERVICIOS_MK_BUSINESS, GenericErrorEnum.ERROR_0001);

        try {
            return getDao().obtenerServiciosVigentes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws BusinessException {
        try {
            return getDao().obtenerServiciosSinAsignar();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void beforeDelete(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
    }

    @Override
    protected void afterDelete(ServiciosMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        CuadrantesDescuentoMKDTO cuadrante = new CuadrantesDescuentoMKDTO();
        cuadrante.setServicio(dto);
        cuadrantesDescuentoMKBusiness.eliminarPorServicio(cuadrante);

        if (dto.getConceptoCargo() != null && dto.getConceptoCargo().getId() != null && !conceptosBIBusiness.enUso(dto.getConceptoCargo()))
            conceptosBIBusiness.delete(dto.getConceptoCargo());

        if (dto.getConceptoCargoDevolucion() != null && dto.getConceptoCargoDevolucion().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoCargoDevolucion()))
            conceptosBIBusiness.delete(dto.getConceptoCargoDevolucion());

        if (dto.getConceptoDescuento() != null && dto.getConceptoDescuento().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoDescuento()))
            conceptosBIBusiness.delete(dto.getConceptoDescuento());

        if (dto.getConceptoDescuentoDevolucion() != null && dto.getConceptoDescuentoDevolucion().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoDescuentoDevolucion()))
            conceptosBIBusiness.delete(dto.getConceptoDescuentoDevolucion());

        crearLogDelete(dto);
    }

    private void crearLogDelete(ServiciosMKDTO dto) throws BusinessException, RuleException, ApiException {
        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription("Servicio [id: " + dto.getId() + "] ");
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR_SERVICIO.name());
        logDTO.setTxtDetalle(UtilsEnum.instance.toStringObject(dto, false));
        logDTO.setClass(ServiciosMKBusiness.class);
        logCCBusiness.create(logDTO);
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setDatosGeneralesBIBusiness(IDatosGeneralesBIBusiness datosGeneralesBIBusiness) {
        this.datosGeneralesBIBusiness = datosGeneralesBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public final void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }
}
