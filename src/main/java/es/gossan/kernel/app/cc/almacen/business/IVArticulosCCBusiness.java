package es.gossan.kernel.app.cc.almacen.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.DatosGeneralesBIDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.co.cobros.ConceptoCobroEnum;
import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;
import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IDatosGeneralesBIBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVArticulosCCMapper;
import es.gossan.kernel.app.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVArticulosCCBusiness extends AdapterBasicBusiness<IVArticulosCCDTO, IVArticulosCCMapper> implements IIVArticulosCCBusiness {

    private static final int MAX_TXT_CONCEPTO = 100;

    private static final long serialVersionUID = -3278420746598357556L;

    private static final String ID = "id";
    private static final String TXT_MARCA = "txtMarca";
    private static final String TXT_MODELO = "txtModelo";
    private static final String NAME = "name";
    private static final String COD_GRUPO_SERVICIO = "codGrupoServicio";
    private static final String COD_PRODUCTO = "codProducto";
    private static final String CONCEPTO = "concepto";

    private transient GosSecurity gosSecurity;
    private IDatosGeneralesBIBusiness datosGeneralesBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void securityCreate(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ARTICULO)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ARTICULO)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        defaultValues(dto);

        validate(dto);

        crearConceptos(dto);
    }

    private void validate(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (StringUtils.isBlank(dto.getTxtMarca())) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, TXT_MARCA);
        }

        if (StringUtils.isBlank(dto.getTxtModelo())) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, TXT_MODELO);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NAME);
        }

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ARTICULO_ACTIVAR_VAL_UNICO_MARCA_MODELO);
            if (param == null || StringUtils.isBlank(param.getValor())) {
                if (getDao().exists(dto) > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
                }
            } else {

                if (getDao().existsMarcaModelo(dto) > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    private void crearConceptos(IVArticulosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getConcepto() == null || dto.getConcepto().getId() == null) {
            // Validar que se informa grpServicio.
            if (dto.getCodGrupoServicio() == null) {
                throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_GRUPO_SERVICIO);
            }
            if (dto.getCodProducto() == null) {
                throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_PRODUCTO);
            }

            // obtener datos generales
            DatosGeneralesBIDTO datosGenerales = datosGeneralesBIBusiness.obtenerDatosGenerales();
            ConceptosBIDTO concepto = null;
            GRPServicioConceptoDTO grp = null;
            GregorianCalendar gc = new GregorianCalendar();
            gc.add(Calendar.YEAR, -1);
            List<ConceptosBIDTO> list = new ArrayList<>();

            concepto = new ConceptosBIDTO();
            dto.setConcepto(concepto);

            // nombre del concepto
            String name = generarNombreConceptoCargo(dto);

            // Concepto cargo ########################################
            concepto.setName(name);

            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            // 1 Cargo a cliente debe pagar
            // 3, --Cargo; 2 - descuento
            concepto.setIndDebe(1l);// El cliente paga

            concepto.setTipConcepto(TipoConceptoEnum.CARGOS.getValue().longValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);
            concepto.setImporte(dto.getImpVenta());

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto devolución cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoCargoDevolucion(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            concepto.setIndDebe(0l);
            concepto.setTipConcepto(TipoConceptoEnum.CARGOS.getValue().longValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setImporte(dto.getImpVenta());
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto Descuento cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoDescuento(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            concepto.setIndDebe(0l);
            concepto.setTipConcepto(TipoConceptoEnum.DESCUENTO.getValue().longValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setImporte(dto.getImpVenta());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto Devolucion Descuento cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoDescuentoDevolucion(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            // 3, --Cargo; 2 - descuento
            concepto.setIndDebe(1l);

            concepto.setTipConcepto(TipoConceptoEnum.DESCUENTO.getValue().longValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setImporte(dto.getImpVenta());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // crear los cuatro conceptos.
            Long idConceptoOrigen = null;
            if (!list.isEmpty()) {
                // persistimos los conceptos creados.
                for (ConceptosBIDTO item : list) {
                    if (idConceptoOrigen == null) {
                        conceptosBIBusiness.create(item);
                        idConceptoOrigen = item.getId();
                    } else {
                        item.setCodConceptoOrig(idConceptoOrigen);
                        conceptosBIBusiness.create(item);
                    }
                }

                // informamos el concpeto al que pertenecerá el artículo.
                dto.setConcepto(list.get(0));
            }
        }
    }

    private String generarNombreConceptoCargo(IVArticulosCCDTO dto) {
        String nombre = "";

        if (StringUtils.isBlank(dto.getConcepto().getName())) {
            if (!StringUtils.isBlank(dto.getName())) {
                nombre = dto.getName();
            }
            if (!StringUtils.isBlank(dto.getTxtMarca())) {
                nombre += " " + StringUtils.trim(dto.getTxtMarca());
            }
            if (!StringUtils.isBlank(dto.getTxtModelo())) {
                nombre += " " + StringUtils.trim(dto.getTxtModelo());
            }
            nombre = StringUtils.substring(nombre, 0, MAX_TXT_CONCEPTO);
        } else {
            nombre = dto.getConcepto().getName();
        }

        return nombre.trim();
    }

    private String generarNombreConceptoCargoDevolucion(String nombre) {
        nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DEVOLUCION_CARGO, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    @Override
    protected void beforeModify(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        defaultValues(dto);

        validate(dto);

        modificarConceptos(dto);
    }

    private void modificarConceptos(IVArticulosCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getConcepto() == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, CONCEPTO);
        }

        ConceptosBIDTO conceptoCargo = conceptosBIBusiness.findById(dto.getConcepto());

        GRPServicioConceptoDTO grpServicioConceptoFind = new GRPServicioConceptoDTO();
        grpServicioConceptoFind.setConcepto(conceptoCargo);

        conceptoCargo.setGrpservicios(grpServicioConceptoBusiness.find(grpServicioConceptoFind));
        conceptoCargo.setName(generarNombreConceptoCargo(dto));
        conceptoCargo.setImporte(dto.getImpVenta());

        conceptosBIBusiness.modify(conceptoCargo);

        ConceptosBIDTO conceptoFind = new ConceptosBIDTO();
        conceptoFind.setCodConceptoOrig(conceptoCargo.getId());

        List<ConceptosBIDTO> otrosConceptos = conceptosBIBusiness.find(conceptoFind);

        for (ConceptosBIDTO conceptoLoop : otrosConceptos) {

            grpServicioConceptoFind.setConcepto(conceptoLoop);

            conceptoLoop.setGrpservicios(grpServicioConceptoBusiness.find(grpServicioConceptoFind));

            if (conceptoLoop.getTipConcepto() == TipoConceptoEnum.CARGOS.getValue().longValue() && conceptoLoop.getIndDebe() == 0) {
                conceptoLoop.setName(generarNombreConceptoCargoDevolucion(conceptoCargo.getName()));
            } else if (conceptoLoop.getTipConcepto() == TipoConceptoEnum.DESCUENTO.getValue().longValue() && conceptoLoop.getIndDebe() == 0) {
                conceptoLoop.setName(generarNombreConceptoDescuento(conceptoCargo.getName()));
            } else if (conceptoLoop.getTipConcepto() == TipoConceptoEnum.DESCUENTO.getValue().longValue() && conceptoLoop.getIndDebe() == 1) {
                conceptoLoop.setName(generarNombreConceptoDescuentoDevolucion(conceptoCargo.getName()));
            }

            conceptoLoop.setImporte(conceptoCargo.getImporte());
            conceptosBIBusiness.modify(conceptoLoop);
        }
    }

    private String generarNombreConceptoDescuento(String nombre) {
        nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    private String generarNombreConceptoDescuentoDevolucion(String nombre) {
        nombre = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO_DEV, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    @Override
    protected void beforeDelete(IVArticulosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_DELETE));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    @Override
    public List<IVArticulosCCDTO> getComboArticulosCC() throws RuleException, BusinessException {
        List<IVArticulosCCDTO> result = null;
        try {
            result = getDao().getComboAll();
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
        return result;
    }

    @Override
    public IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getConcepto() == null || dto.getConcepto().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            return getDao().buscarPorConcepto(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getName() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NAME);

        try {
            return getDao().findArticuloMarcaModelo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public IVArticulosCCDTO findByIdMin(IVArticulosCCDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getName() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_ARTICULOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ID);

        try {
            return getDao().getByIdMin(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void defaultValues(IVArticulosCCDTO dto) {
        dto.setFecActualizacion(new Date());

        if (dto.getIdentificadorAbonado() == null)
            dto.setIdentificadorAbonado(0);

        if (dto.getNumAtributos() == null)
            dto.setNumAtributos(1l);

        if (dto.getIndGenCargoExtra() == null)
            dto.setIndGenCargoExtra(0);

        if (dto.isBidentificadorAbonado())
            dto.setNumAtributos(1l);

        if (dto.getImpVenta() == null)
            dto.setImpVenta(0d);

        if (dto.getUnidadesMinimas() == null)
            dto.setUnidadesMinimas(0d);
    }

    public void setDatosGeneralesBIBusiness(IDatosGeneralesBIBusiness datosGeneralesBIBusiness) {
        this.datosGeneralesBIBusiness = datosGeneralesBIBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setGrpServicioConceptoBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        this.grpServicioConceptoBusiness = grpServicioConceptoBusiness;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }
}
