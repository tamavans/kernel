package es.gossan.kernel.app.cc.almacen.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksAtributosCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.error.management.IClassErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVStocksAtributosCCBusiness extends AdapterBasicBusiness<IVStocksAtributosCCDTO, IVStocksAtributosCCMapper>
        implements IIVStocksAtributosCCBusiness {

    private static final long serialVersionUID = 8131969425316323442L;

    private static final String STOCK = "stock";
    private static final String STOCK_ARTICULO = "stock.articulo";
    private static final String STOCK_ARTICULO_ID = "stock.articulo.id";
    private static final String STOCK_ALMACEN = "stock.almacen";
    private static final String STOCK_ALMACEN_ID = "stock.almacen.id";
    private static final String NEW_COD_ALMACEN = "newCodAlmacen";
    private static final String NEW_COD_SEQ = "newCodSeq";
    private static final String COD_SEQ = "codSeq";
    private static final String COD_ABONADO = "codAbonado";
    private static final String COD_ATRIBUTO = "codAtributo";
    private static final String ORDEN_VACIA_SOLO_PARA_ELEMENTOS_ELIMINADOS = "Orden vacía sólo para elementos eliminados";

    public enum ClassErrorEnum implements IClassErrorEnum {
        /**
         * Description: Ya existe un campo txtAtributo con valor '{0}' en un registro de la tabla
         */
        ERROR_1001("1001", "Ya existe un campo txtAtributo con valor '{0}' en un registro de la tabla"), //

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

    private transient IVOrdenesCCMapper ivOrdenesCCDAO;
    private transient IVOrdenListaCCMapper ivOrdenListaCCDAO;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeFindById(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);
        }
    }

    @Override
    protected void beforeCreate(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN);

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN_ID);

        if (dto.getCodSeq() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_SEQ);

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0005, COD_SEQ);

        if (dto.getCodAtributo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_ATRIBUTO);

        if (dto.getTxtAtributo() != null) {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setTxtAtributo(dto.getTxtAtributo());
            List<IVStocksAtributosCCDTO> result = this.find(filtro);
            if (!result.isEmpty()) {
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, ClassErrorEnum.ERROR_1001, dto.getTxtAtributo());
            }
        }
    }

    @Override
    protected void beforeModify(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN);

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN_ID);

        if (dto.getCodSeq() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_SEQ);

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0005, COD_SEQ);

        if (dto.getCodAtributo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_ATRIBUTO);
    }

    @Override
    protected void beforeDelete(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN);

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN_ID);

        if (dto.getCodSeq() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_SEQ);

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0005, COD_SEQ);

    }

    @Override
    protected void afterDelete(IVStocksAtributosCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN);

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN_ID);
        try {
            updateOrCreateTrashOrder(dto.getStock().getArticulo().getId(), dto.getStock().getAlmacen().getId());
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void updateOrCreateTrashOrder(Long codArticulo, Long codAlmacen) throws GossanMapperException, SQLException {
        IVOrdenesCCDTO criteria = new IVOrdenesCCDTO();
        IVOrdenesCCDTO element = null;
        List<IVOrdenesCCDTO> referencias = null;
        List<IVOrdenListaCCDTO> oList = null;
        IVOrdenListaCCDTO articulo = null;
        long pos = 0;

        criteria.setCodOrigen(codAlmacen);
        criteria.setIndOrden(TipoOrdenesEnum.ALMACEN_BASURA.getValue());

        referencias = ivOrdenesCCDAO.find(criteria);
        if (referencias != null && !referencias.isEmpty()) {

            element = referencias.get(0);
            IVOrdenListaCCDTO filtro = new IVOrdenListaCCDTO();

            filtro.setCodOrden(element.getId());
            filtro.setOrden(element);
            oList = ivOrdenListaCCDAO.find(filtro);

            if (oList != null && !oList.isEmpty()) {
                pos = oList.size();
                for (IVOrdenListaCCDTO ele : oList) {
                    if (ele.getArticulo().getId().equals(codArticulo)) {
                        articulo = ele;
                        break;
                    }
                }

                if (articulo != null) {
                    articulo.setCodSeq(articulo.getCodSeq());
                    articulo.setNumUnidades(articulo.getNumUnidades() + 1L);
                    ivOrdenListaCCDAO.update(articulo);
                } else {
                    articulo = crearArticuloOrden(codArticulo, element, pos + 1);
                    ivOrdenListaCCDAO.save(articulo);
                }
            }

        } else {
            // no existe la orden basura donde anotamos los elementos eliminados.
            element = new IVOrdenesCCDTO();
            element.setCodOrigen(codAlmacen);
            element.setDescription(ORDEN_VACIA_SOLO_PARA_ELEMENTOS_ELIMINADOS);
            element.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            element.setFecOrden(new Date());
            element.setFecFin(new Date());
            element.setIndOrden(TipoOrdenesEnum.ALMACEN_BASURA.getValue());
            element.setName(ORDEN_VACIA_SOLO_PARA_ELEMENTOS_ELIMINADOS);
            ivOrdenesCCDAO.save(element);

            articulo = crearArticuloOrden(codArticulo, element, 1l);
            ivOrdenListaCCDAO.save(articulo);
        }
    }

    private IVOrdenListaCCDTO crearArticuloOrden(Long codArticulo, IVOrdenesCCDTO element, long pos) {
        IVOrdenListaCCDTO articulo;
        articulo = new IVOrdenListaCCDTO();
        articulo.setArticulo(new IVArticulosCCDTO());
        articulo.getArticulo().setId(codArticulo);
        articulo.setCodOrden(element.getId());
        articulo.setCodSeq(pos);
        articulo.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
        articulo.setFacturado(false);
        articulo.setNumUnidades((double) 1);
        articulo.setFecFin(new Date());
        articulo.setOrden(element);
        return articulo;
    }

    @Override
    public void modifyAll(List<IVStocksAtributosCCDTO> entities) throws BusinessException, RuleException, GossanMapperException, SQLException {
        long numUnid = 0; // numero de unidades borradas
        IVStocksAtributosCCDTO delItem = null;
        try {
            if (entities != null && !entities.isEmpty()) {
                for (IVStocksAtributosCCDTO dto : entities) {
                    if (validarStockAtrib(dto)) {
                        if (!dto.isFlagDel()) {
                            dto.setTxtAtributo(StringUtils.trim(dto.getTxtAtributo()));
                            doModify(dto);
                        } else {
                            // Solo contamos la de referencia
                            if (dto.getCodAtributo().longValue() == 1l) {
                                numUnid++;
                            }
                            doDelete(dto);
                            delItem = dto; // me da igual quedarme con el último por que todos tienen la misma referencia al almacen y articulo.
                        }
                    } else {
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, new Exception("No cumple la validación de Stock Atributos"));
                    }
                }

                // comprobamos si se han borrado lineas
                if (numUnid != 0) {
                    borrarEquipos(numUnid, delItem);
                }
            }
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void borrarEquipos(long numUnid, IVStocksAtributosCCDTO delItem) throws GossanMapperException, SQLException {
        IVOrdenesCCDTO criteria = new IVOrdenesCCDTO();
        IVOrdenesCCDTO element = null;
        List<IVOrdenesCCDTO> referencias = null;
        List<IVOrdenListaCCDTO> oList = null;
        IVOrdenListaCCDTO articulo = null;
        long pos = 0;

        criteria.setCodOrigen(delItem.getStock().getAlmacen().getId());
        criteria.setIndOrden(TipoOrdenesEnum.ALMACEN_BASURA.getValue());

        referencias = ivOrdenesCCDAO.find(criteria);
        if (referencias != null && !referencias.isEmpty()) {

            element = referencias.get(0);
            IVOrdenListaCCDTO filtro = new IVOrdenListaCCDTO();

            filtro.setCodOrden(element.getId());
            filtro.setOrden(element);
            oList = ivOrdenListaCCDAO.find(filtro);

            if (oList != null && !oList.isEmpty()) {
                pos = oList.size();
                for (IVOrdenListaCCDTO ele : oList) {
                    if (ele.getArticulo().getId().equals(delItem.getStock().getArticulo().getId())) {
                        articulo = ele;
                        break;
                    }
                }

                if (articulo != null) {
                    articulo.setCodSeq(articulo.getCodSeq());
                    articulo.setNumUnidades(articulo.getNumUnidades() + numUnid);
                    ivOrdenListaCCDAO.update(articulo);
                } else {
                    articulo = crearArticuloOrden(numUnid, delItem, element, pos + 1);
                    ivOrdenListaCCDAO.save(articulo);
                }
            }

        } else {
            // no existe la orden basura donde anotamos los elementos eliminados.
            element = new IVOrdenesCCDTO();
            element.setCodOrigen(delItem.getStock().getAlmacen().getId());
            element.setDescription(ORDEN_VACIA_SOLO_PARA_ELEMENTOS_ELIMINADOS);
            element.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            element.setFecOrden(new Date());
            element.setFecFin(new Date());
            element.setIndOrden(TipoOrdenesEnum.ALMACEN_BASURA.getValue());
            element.setName(ORDEN_VACIA_SOLO_PARA_ELEMENTOS_ELIMINADOS);
            ivOrdenesCCDAO.save(element);

            articulo = crearArticuloOrden(numUnid, delItem, element, 1l);
            ivOrdenListaCCDAO.save(articulo);
        }
    }

    private IVOrdenListaCCDTO crearArticuloOrden(double numUnid, IVStocksAtributosCCDTO delItem, IVOrdenesCCDTO element, long pos) {
        IVOrdenListaCCDTO articulo;
        articulo = new IVOrdenListaCCDTO();
        articulo.setArticulo(delItem.getStock().getArticulo());
        articulo.setCodOrden(element.getId());
        articulo.setCodSeq(pos);
        articulo.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
        articulo.setFacturado(false);
        articulo.setNumUnidades(numUnid);
        articulo.setFecFin(new Date());
        articulo.setOrden(element);
        return articulo;
    }

    private boolean validarStockAtrib(IVStocksAtributosCCDTO item) {
        return item != null && item.getStock() != null && item.getStock().getArticulo() != null && item.getStock().getArticulo().getId() != null
                && item.getStock().getAlmacen() != null && item.getStock().getAlmacen().getId() != null && item.getCodSeq() != null
                && item.getCodAtributo() != null;
    }

    @Override
    public List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        List<IVStocksAtributosCCDTO> listado = null;

        try {
            listado = getDao().findByArticulo(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return listado;
    }

    @Override
    public void actualizarAlmacen2Almacen(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getNewCodAlmacen() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NEW_COD_ALMACEN);

        if (dto.getNewCodSeq() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, NEW_COD_SEQ);

        if (dto.getCodSeq() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_SEQ);

        if (dto.getCodSeq().intValue() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0005, COD_SEQ);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN);

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN_ID);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        try {
            getDao().updateAlmacenAlmacen(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getAlmacen() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN);

        if (dto.getStock().getAlmacen().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN_ID);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        try {
            return getDao().findWithAbonado(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getStock() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

        if (dto.getStock().getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

        if (dto.getStock().getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

        try {
            dto.setStock(new IVStocksCCDTO(null, dto.getStock().getArticulo().getId()));
            return getDao().obtenerTelefonos(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<IVStocksAtributosCCDTO> updateCodAbonado(IVStocksAtributosCCDTO filtro, Long codAbonado) throws BusinessException, ApiException {

        if (codAbonado == null)
            throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_ABONADO);

        try {
            List<IVStocksAtributosCCDTO> result = this.find(filtro);

            if (!result.isEmpty()) {
                for (IVStocksAtributosCCDTO atributo : result) {
                    atributo.setCodAbonado(codAbonado);
                    this.modify(atributo);
                }

            }

            return this.find(filtro);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public IVStocksAtributosCCDTO updateTxtAtributo(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException, RuleException {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0001);

            if (dto.getStock() == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK);

            if (dto.getStock().getAlmacen() == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN);

            if (dto.getStock().getAlmacen().getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ALMACEN_ID);

            if (dto.getStock().getArticulo() == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO);

            if (dto.getStock().getArticulo().getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, STOCK_ARTICULO_ID);

            if (dto.getCodSeq() == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_SEQ);

            if (dto.getCodAtributo() == null)
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0002, COD_ATRIBUTO);

            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(dto.getStock().getAlmacen().getId(), dto.getStock().getArticulo().getId()));
            filtro.setCodSeq(dto.getCodSeq());
            filtro.setCodAtributo(dto.getCodAtributo());

            List<IVStocksAtributosCCDTO> result = this.find(filtro);

            if (result.isEmpty())
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, GenericErrorEnum.ERROR_0004, IVStocksAtributosCCDTO.class.getSimpleName(),
                        filtro.toString());

            if (result.size() > 1)
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        "Se ha encontrado más de un registro para el siguiente filtro" + filtro.toString());

            IVStocksAtributosCCDTO dtoBD = result.get(0);
            dtoBD.setTxtAtributo(dto.getTxtAtributo());

            if (!this.find(dtoBD).isEmpty())
                throw new ApiException(ClassIdEnum.CLASS_IV_STOCKS_ATRIBUTOS_CC_BUSINESS, ClassErrorEnum.ERROR_1001, dto.getTxtAtributo());

            return this.modify(dtoBD);
        } catch (BusinessException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public IVOrdenesCCMapper getIvOrdenesCCDAO() {
        return ivOrdenesCCDAO;
    }

    public void setIvOrdenesCCDAO(IVOrdenesCCMapper ivOrdenesCCDAO) {
        this.ivOrdenesCCDAO = ivOrdenesCCDAO;
    }

    public IVOrdenListaCCMapper getIvOrdenListaCCDAO() {
        return ivOrdenListaCCDAO;
    }

    public void setIvOrdenListaCCDAO(IVOrdenListaCCMapper ivOrdenListaCCDAO) {
        this.ivOrdenListaCCDAO = ivOrdenListaCCDAO;
    }
}
