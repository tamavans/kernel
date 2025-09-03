package es.gossan.kernel.app.cc.almacen.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVOrdenListaCCBusiness extends AdapterBasicBusiness<IVOrdenListaCCDTO, IVOrdenListaCCMapper> implements IIVOrdenListaCCBusiness {

    private static final long serialVersionUID = 3955340266769502083L;

    private static final String ARTICULO = "articulo";
    private static final String ARTICULO_ID = "articulo.id";
    private static final String COD_SEQ = "codSeq";
    private static final String COD_ORDEN = "codOrden";
    private static final String NUM_UNIDADES = "numUnidades";

    public enum ClassErrorEnum implements IClassErrorEnum {
        /**
         * Description: Este artículo controla su stock en base a un atributo asociado, por lo que el número de unidades no puede ser un valor decimal
         */
        ERROR_1001("1001",
                "Este artículo controla su stock en base a un atributo asociado, por lo que el número de unidades no puede ser un valor decimal"), //

        ;

        private final String code;
        private final String message;

        private ClassErrorEnum(String code, String description) {
            this.code = code;
            this.message = description;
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

    private IIVStocksCCBusiness ivStocksCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IVOrdenListaCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        dto.setCodSeq(checkIfOrderExistAndAssignCodSeq(dto.getCodOrden()));

        if (dto.getArticulo() == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ARTICULO);
        }

        if (dto.getArticulo().getId() == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ARTICULO_ID);
        }

        if (dto.getNumUnidades() == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NUM_UNIDADES);
        }

        if (dto.getNumUnidades().doubleValue() <= 0) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0005, NUM_UNIDADES);
        }

        if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() > 0
                && (dto.getNumUnidades().doubleValue() % 1d != 0)) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, ClassErrorEnum.ERROR_1001);
        }

        if (dto.getCodOrden() == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_ORDEN);
        }

        if (dto.getCodOrden().intValue() <= 0) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0005, COD_ORDEN);
        }

        if (dto.getEstado() == null || dto.getEstado().getId() == null) {
            dto.setEstado(new EstadosSPDTO(1l));
        }

        if (dto.getFecFin() != null) {
            dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            insertarStock(dto);
        }
    }

    private Long checkIfOrderExistAndAssignCodSeq(Long codOrden) throws BusinessException, RuleException, ApiException {
        Long codSeq = 1L;
        IVOrdenListaCCDTO filter = new IVOrdenListaCCDTO();
        filter.setCodOrden(codOrden);
        List<IVOrdenListaCCDTO> result = this.find(filter);
        if (!result.isEmpty()) {
            for (IVOrdenListaCCDTO item : result) {
                if (item.getCodSeq() > codSeq)
                    codSeq = item.getCodSeq();
            }
            codSeq++;
        }
        return codSeq;
    }

    @Override
    protected void beforeModify(IVOrdenListaCCDTO dto) throws RuleException, BusinessException, ApiException {
        IVOrdenListaCCDTO old = null;
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0001);
        }

        if (dto.getCodSeq() == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_SEQ);
        }

        if (dto.getCodSeq().intValue() <= 0) {
            throw new ApiException(ClassIdEnum.CLASS_IV_ORDEN_LISTA_CC_BUSINESS, GenericErrorEnum.ERROR_0005, COD_SEQ);
        }

        if (dto.getEstado() == null || dto.getEstado().getId() == null) {
            dto.setEstado(new EstadosSPDTO(1l));
        }

        if (dto.getFecFin() != null) {
            dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            old = findById(dto);
            if (old.getFecFin() == null) {
                insertarStock(dto);
            }
        }
    }

    @Override
    protected void beforeFindById(IVOrdenListaCCDTO dto) throws RuleException, BusinessException {
        // No queremos lanzar ningún error si no hay resultado.
    }

    private void insertarStock(IVOrdenListaCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades());
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }

        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades());

            // solo para movimiento con atributos.
            if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() >= 1 && dto.getAtributosSeleccionados() != null
                    && !dto.getAtributosSeleccionados().isEmpty()) {
                stock.setAtributos(new ArrayList<>());
                for (IVStocksAtributosCCDTO item : dto.getAtributosSeleccionados()) {
                    item.setNewCodAlmacen(stock.getAlmacen().getId());
                    stock.getAtributos().add(item);
                }
            }
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }
    }

    public void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }
}
