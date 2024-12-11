package es.gossan.kernel.app.cc.almacen.business;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;
import es.gossan.kernel.security.GosSecurity;

@Component("ivOrdenesCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVOrdenesCCBusiness extends AdapterBasicBusiness<IVOrdenesCCDTO, IVOrdenesCCMapper> implements IIVOrdenesCCBusiness {

    private static final long serialVersionUID = -3395353042601164445L;

    public enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: La orden está cerrada y no puede modificarse
         */
        ERROR_1001("1001", "La orden está cerrada y no puede modificarse"), //
        /**
         * Description: No se puede crear una orden vacía. Debe agregar artículos al listado de artículos la orden
         */
        ERROR_1002("1002", "No se puede crear una orden vacía. Debe agregar artículos al listado de artículos la orden"), //
        /**
         * Description: Solo pueden modificarse órdenes que estén abiertas y sean de tipo PROVEEDOR a ALMACÉN
         */
        ERROR_1003("1003", "Solo pueden modificarse órdenes que estén abiertas y sean de tipo PROVEEDOR a ALMACÉN"), //

        ;

        private final String code;
        private final String message;

        private ClassErrorEnum(String code, String message) {
            this.code = code;
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + message;
        }
    }

    private static final String NAME = "name";
    private static final String IND_ORDEN = "indOrden";
    private static final String ARTICULOS = "articulos";
    private static final String COD_ORIGEN = "codOrigen";
    private static final String COD_DESTINO = "codDestino";
    private static final String PROVEEDOR = "proveedor";
    private static final String ALMACEN = "almacen";
    private static final String CLIENTE = "cliente";

    private transient GosSecurity gosSecurity;
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    private IIVProveedorCCBusiness ivProveedorCCBusiness;
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IIVStocksCCBusiness ivStocksCCBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void afterFindById(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        IVOrdenListaCCDTO filtro = null;
        super.afterFindById(dto);

        if (dto != null) {
            filtro = new IVOrdenListaCCDTO();
            filtro.setCodOrden(dto.getId());
            dto.setArticulos(ivOrdenListaCCBusiness.find(filtro));

            if (dto.getIndOrden() != null && dto.getCodOrigen() != null) {
                switch (TipoOrdenesEnum.fromValue(dto.getIndOrden())) {
                    case PROVEEDOR_ALMACEN:
                        dto.setProveedorOrig(ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen(), null)));
                        break;
                    case ALMACEN_CLIENTE, ALMACEN_ALMACEN:
                        dto.setAlmacenOrig(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null)));
                        break;
                    case CLIENTE_ALMACEN:
                        dto.setClienteOrigen(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen())));
                        break;
                    default:
                        throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0012, IND_ORDEN, dto.getIndOrden());
                }
            }

            if (dto.getIndOrden() != null && dto.getCodDestino() != null) {
                switch (TipoOrdenesEnum.fromValue(dto.getIndOrden())) {
                    case PROVEEDOR_ALMACEN, ALMACEN_ALMACEN:
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                    case ALMACEN_CLIENTE:
                        dto.setClienteDestino(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino())));
                        break;
                    case CLIENTE_ALMACEN:
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                    default:
                        throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0012, IND_ORDEN, dto.getIndOrden());
                }
            }
        }
    }

    @Override
    protected void securityCreate(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.securityCreate(dto);
        switch (TipoOrdenesEnum.fromValue(dto.getIndOrden())) {
            case PROVEEDOR_ALMACEN:
                if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ORDEN_PROVEEDOR)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
                }
                break;
            case ALMACEN_ALMACEN:
                if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_ORDEN_ALMACEN)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
                }
                break;
            default:
                break;
        }
    }

    @Override
    protected void securityModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_ORDEN))
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
    }

    @Override
    protected void beforeCreate(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        dto.setFecFin(null);

        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, NAME);

        if (dto.getIndOrden() == null)
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, IND_ORDEN);

        if (dto.getCodOrigen() == null)
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, COD_ORIGEN);

        if (dto.getCodDestino() == null)
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, COD_DESTINO);

        if (dto.getArticulos() == null)
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, ARTICULOS);

        if (dto.getArticulos().isEmpty())
            throw new ApiException(ClassIdEnum.CLASS_0002, ClassErrorEnum.ERROR_1002);

        if (dto.getIndOrden().intValue() == TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()) {

            IVProveedorCCDTO origen = ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, PROVEEDOR);

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

            // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
            // MAP articulo - cantidad
            Map<Long, Double> map = new HashMap<>();
            Double total = null;

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {

                item.setFecFin(new Date());

                if (map.containsKey(item.getArticulo().getId())) {
                    total = map.get(item.getArticulo().getId());
                    total += item.getNumUnidades();
                } else {
                    total = item.getNumUnidades();
                }

                map.put(item.getArticulo().getId(), total);
            }

            // calcularTotal
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null));
            stock.setArticulo(new IVArticulosCCDTO());
            Double iTotal = null;

            for (Entry<Long, Double> entry : map.entrySet()) {

                stock.getArticulo().setId(entry.getKey());
                iTotal = ivStocksCCBusiness.calcularTotal(stock);

                if (iTotal == null || entry.getValue().doubleValue() > iTotal.doubleValue())
                    // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_TOTAL_MOV));
            }

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_CLIENTE.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

            ClienteCCDTO destino = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, CLIENTE);

            Map<Long, Double> cantidades = new HashMap<>(); // articulo, cantidad.

            for (IVOrdenListaCCDTO fila : dto.getArticulos()) {

                if (fila.getArticulo() != null
                        && (fila.getArticulo().getNumAtributos() == null || fila.getArticulo().getNumAtributos().intValue() == 0)) {

                    if (cantidades.containsKey(fila.getArticulo().getId())) {
                        cantidades.put(fila.getArticulo().getId(),
                                cantidades.get(fila.getArticulo().getId()) + (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                    } else {
                        cantidades.put(fila.getArticulo().getId(), (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                    }
                }
            }

            for (Entry<Long, Double> item : cantidades.entrySet()) {

                Double total = ivStocksCCBusiness
                        .calcularTotal(new IVStocksCCDTO(new IVAlmacenCCDTO(dto.getCodOrigen()), new IVArticulosCCDTO(item.getKey(), null)));

                if (total == null || total < item.getValue()) {

                    // El almacen ({0}) no dispone de sufcientes existencias ({1}) para el artículo ({2})
                    DecimalFormat df = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);
                    IVAlmacenCCDTO almacen = new IVAlmacenCCDTO(dto.getCodOrigen());
                    almacen = ivAlmacenCCBusiness.findById(almacen);
                    IVArticulosCCDTO articulo = new IVArticulosCCDTO(item.getKey(), null);
                    articulo = ivArticulosCCBusiness.findById(articulo);

                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_SUPERA_STOCK, almacen.getName(),
                            df.format(total), articulo.getName()));
                }
            }

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.CLIENTE_ALMACEN.getValue()) {

            ClienteCCDTO origen = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, CLIENTE);

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_BASURA.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);
        }

        cerrarOrden(dto);
    }

    @Override
    protected void afterCreate(IVOrdenesCCDTO dto, IVOrdenesCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getArticulos() == null)
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, ARTICULOS);

        if (dto.getArticulos().isEmpty())
            throw new ApiException(ClassIdEnum.CLASS_0002, ClassErrorEnum.ERROR_1002);

        for (IVOrdenListaCCDTO item : dto.getArticulos()) {
            if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {
                item.setCodOrden(dto.getId());
                item.setOrden(dto);
                ivOrdenListaCCBusiness.create(item);
            }
        }

        dto.setFecOrden(new Date());
    }

    @Override
    protected void beforeModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        IVOrdenesCCDTO old = findById(dto);
        dto.setFecFin(old.getFecFin());

        if (dto.getFecFin() != null)
            throw new ApiException(ClassIdEnum.CLASS_0002, ClassErrorEnum.ERROR_1001);

        if (StringUtils.isBlank(dto.getName()))
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, NAME);

        if (dto.getIndOrden() == null)
            throw new ApiException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, IND_ORDEN);

        eliminarArticulosNoRef(dto);
        this.cerrarOrden(dto);
    }

    private void eliminarArticulosNoRef(IVOrdenesCCDTO dto) throws BusinessException, RuleException, ApiException {
        IVOrdenesCCDTO old = findById(dto);
        HashMap<Long, IVOrdenListaCCDTO> mapaItem = new HashMap<>();

        if (old.getArticulos() != null && !old.getArticulos().isEmpty()) {

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                mapaItem.put(item.getCodSeq(), item);
            }

            for (IVOrdenListaCCDTO item : old.getArticulos()) {
                if (!mapaItem.containsKey(item.getCodSeq())) {
                    ivOrdenListaCCBusiness.delete(item);
                }
            }
        }
    }

    @Override
    protected void afterModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        if (dto.getArticulos() != null) {

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {

                if (item.getArticulo() != null && item.getArticulo().getId() != null) {

                    item.setOrden(dto);
                    item.setCodOrden(dto.getId());

                    if (item.getCodSeq() != null) {
                        ivOrdenListaCCBusiness.modify(item);
                    } else {
                        ivOrdenListaCCBusiness.create(item);
                    }
                }
            }
        }
    }

    private void cerrarOrden(IVOrdenesCCDTO dto) {

        boolean procesados = false;

        if (dto.isAutoFinalizar() && dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            boolean cerrado = true;
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {
                    procesados = true;
                    if (item.getFecFin() == null) {
                        cerrado = false;
                        break;
                    }
                }
            }
            if (procesados && cerrado) {
                dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
                dto.setFecFin(new Date());
            }
        }
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }

    public void setIvAlmacenCCBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        this.ivAlmacenCCBusiness = ivAlmacenCCBusiness;
    }

    public void setIvProveedorCCBusiness(IIVProveedorCCBusiness ivProveedorCCBusiness) {
        this.ivProveedorCCBusiness = ivProveedorCCBusiness;
    }

    public void setIvOrdenListaCCBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        this.ivOrdenListaCCBusiness = ivOrdenListaCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }

    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }
}
