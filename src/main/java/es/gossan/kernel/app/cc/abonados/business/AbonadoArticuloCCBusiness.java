package es.gossan.kernel.app.cc.abonados.business;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.utils.formatters.ArticulosFormatter;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.ICargosBIBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoArticuloCCMapper;
import es.gossan.kernel.app.cc.almacen.business.IIVArticulosCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IIVOrdenListaCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IIVOrdenesCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IIVStocksAtributosCCBusiness;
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
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoArticuloCCBusiness extends AdapterBasicBusiness<AbonadoArticuloCCDTO, AbonadoArticuloCCMapper>
        implements IAbonadoArticuloCCBusiness {

    private static final long serialVersionUID = -7356091892572615402L;

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: No se permite modificar un articulo identificador.
         */
        ERROR_1001("1001", "No se permite modificar un articulo identificador."), //
        /**
         * Description: Un abonado solo puede tener asociado un artículo identificador.
         */
        ERROR_1002("1002", "Un abonado solo puede tener asociado un artículo identificador."), //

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

        @Override
        public String getLanguageTag() {
            return null;
        }
    }

    private static final String ERROR_ID = "id";
    private static final String ERROR_COD_ALMACEN = "codAlmacen";
    private static final String ERROR_NUM_UNIDADES = "numUnidades";
    private static final String ERROR_TIPO = "tipo";
    private static final String ERROR_DESTINO = "destino";
    private static final String ERROR_ORIGEN = "origen";
    private static final String ERROR_ORDEN = "orden";
    private static final String ERROR_ARTICULOS_A_FILTRAR = "articulosAFiltrar";
    private static final String ERROR_COD_ULTIMA_ALARMA = "codUltimaAlarma";
    private static final String ERROR_UNIDADES = "unidades";
    private static final String ERROR_REF_ARTICULO = "refArticulo";
    private static final String ERROR_CLIENTE = "cliente";
    private static final String ERROR_CLIENTE_ID = "cliente.id";
    private static final String ERROR_ARTICULO_CONCEPTO = "articulo.concepto";
    private static final String ERROR_ABONADO = "abonado";
    private static final String ERROR_ABONADO_ID = "abonado.id";
    private static final String ERROR_ABONADO_CLIENTE = "abonado.cliente";
    private static final String ERROR_ABONADO_CLIENTE_ID = "abonado.cliente.id";
    private static final String ERROR_ARTICULO = "articulo";
    private static final String ERROR_ARTICULO_ID = "articulo.id";
    private static final String ERROR_ARTICULO_NUM_ATRIBUTOS = "articulo.numAtributos";
    private static final String ERROR_EQUIPO = "equipo";
    private static final String ERROR_EQUIPO_STOCK = "equipo.stock";
    private static final String ERROR_EQUIPO_STOCK_ALMACEN = "equipo.stock.almacen";
    private static final String ERROR_EQUIPO_STOCK_ALMACEN_ID = "equipo.stock.almacen.id";

    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IIVOrdenesCCBusiness ivOrdenesCCBusiness;
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public AbonadoArticuloCCDTO modify(AbonadoArticuloCCDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

            if (dto.getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ID);

            return super.modify(dto, getDao().getById(dto));
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeModify(AbonadoArticuloCCDTO dto, AbonadoArticuloCCDTO dtoBD) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, dtoBD);

        inicializar(dto, true);

        validarCreateModify(dto, true);

        dto.setArticulo(dtoBD.getArticulo());

        // Si originalmente fue definido un almacén no permitidos modificar las unidades ni el almacén
        if (dtoBD.getCodAlmacen() != null) {
            dto.setNumUnidades(dtoBD.getNumUnidades());
            dto.setCodAlmacen(dtoBD.getCodAlmacen());
        }

        if (dto.getArticulo().getNumAtributos() != 0) {
            dto.setRefArticulo(dtoBD.getRefArticulo());
        }
    }

    @Override
    protected AbonadoArticuloCCDTO doModify(AbonadoArticuloCCDTO dto, AbonadoArticuloCCDTO dtoBD) throws BusinessInternalException {
        // Solo permitimos la modificación si no está desinstalado o se ha rehabilitado
        if (dtoBD.getFecDesinst() == null || dto.getFecDesinst() == null) {
            return super.doModify(dto);
        } else {
            return dto;
        }
    }

    @Override
    protected void afterModify(AbonadoArticuloCCDTO dto, AbonadoArticuloCCDTO dtoBD) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto, dtoBD);

        // Solo devolvemos los articulos al almacen si no ha sido desinstalado previamente
        if (dtoBD.getFecDesinst() == null && dto.getFecDesinst() != null)
            devolverArticuloAlAlmacen(dto);
        // Si el artículo se desinstala volvemos a tomarlo del almacén
        else if (dtoBD.getFecDesinst() != null && dto.getFecDesinst() == null)
            tomarArticuloDelAlmacen(dto);
    }

    @Override
    protected void beforeCreate(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            super.beforeCreate(dto);

            inicializar(dto, false);

            validarCreateModify(dto, false);

            dto.setId(getDao().existeAbonadoArticulo(dto) + 1);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterCreate(AbonadoArticuloCCDTO dto, AbonadoArticuloCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        // Tomamos el artículo del almacen si procede
        if (dto.getFecDesinst() == null)
            tomarArticuloDelAlmacen(dto);
    }

    @Override
    protected void beforeDelete(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException, ApiException {
        try {
            super.beforeDelete(dto);

            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

            if (dto.getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ID);

            if (dto.getId() <= 0)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ID, "0");

            if (dto.getArticulo() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO);

            if (dto.getArticulo().getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO_ID);

            if (dto.getArticulo().getId() <= 0)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ARTICULO_ID, "0");

            if (dto.getAbonado() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO);

            if (dto.getAbonado().getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_ID);

            if (dto.getAbonado().getId() <= 0)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ABONADO_ID, "0");

            // ¡¡¡El cliente tiene que venir informado en el abonado, no podemos obtener el abonado, ya que se producirían ciclos!!!
            if (dto.getAbonado().getCliente() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_CLIENTE);

            if (dto.getAbonado().getCliente().getId() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_CLIENTE_ID);

            if (dto.getAbonado().getCliente().getId() <= 0)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_CLIENTE_ID, "0");

            AbonadoArticuloCCDTO dtoBD = getDao().getById(dto);

            // Solo tenemos que realizar la devolución si el artículo no ha sido desinstalado previamente
            if (dtoBD.getFecDesinst() == null) {

                // Seteamos el abonado del dto original, la consulta no devuelve toda la información.
                dtoBD.setAbonado(dto.getAbonado());

                // Dependiendo del tipo de artículo se realizan unas validaciones u otras
                dtoBD.setArticulo(ivArticulosCCBusiness.findById(dtoBD.getArticulo()));

                if (dtoBD.getArticulo().getNumAtributos() != 0) {

                    if (StringUtils.isBlank(dtoBD.getRefArticulo()))
                        throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_REF_ARTICULO);

                    dtoBD.setEquipo(recuperarEquipoDelAlmacen(dtoBD));

                    if (dtoBD.getEquipo() == null)
                        throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_EQUIPO);

                    if (dtoBD.getEquipo().getStock() == null)
                        throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_EQUIPO_STOCK);

                    if (dtoBD.getEquipo().getStock().getAlmacen() == null)
                        throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_EQUIPO_STOCK_ALMACEN);

                    if (dtoBD.getEquipo().getStock().getAlmacen().getId() == null)
                        throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_EQUIPO_STOCK_ALMACEN_ID);

                    if (dtoBD.getEquipo().getStock().getAlmacen().getId() <= 0)
                        throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_EQUIPO_STOCK_ALMACEN_ID, "0");

                    // En versiones antiguas de gosbilling para artículos con numAtributos != 0 no se almacenaba codAlmacen ni numUnidades.
                    dtoBD.setCodAlmacen(dtoBD.getEquipo().getStock().getAlmacen().getId());
                    dtoBD.setNumUnidades(1d);
                }

                devolverArticuloAlAlmacen(dtoBD);
            }
        } catch (GossanMapperException | SQLException | RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void actualizarProcesoEnvio(AbonadoArticuloCCDTO dto) throws BusinessException, ApiException {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

            if (dto.getCodUltimaAlarma() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_COD_ULTIMA_ALARMA);

            getDao().actualizarProcesoEnvio(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws BusinessException, ApiException {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

            if (dto.getArticulosAFiltrar() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULOS_A_FILTRAR);

            if (dto.getAbonado() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO);

            if (dto.getAbonado().getCliente() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_CLIENTE);

            if (dto.getAbonado().getCliente().getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_CLIENTE_ID);

            if (dto.getAbonado().getCliente().getId() <= 0)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ABONADO_CLIENTE_ID, "0");

            return getDao().obtenerArticulosInstalados(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Devuelve todas las referencias de los artículos asociados al cliente a través de sus abonados.
     */
    @Override
    public List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws BusinessException, ApiException {
        try {
            if (dto == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

            if (dto.getArticulosAFiltrar() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULOS_A_FILTRAR);

            if (dto.getAbonado() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO);

            if (dto.getAbonado().getCliente() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_CLIENTE);

            if (dto.getAbonado().getCliente().getId() == null)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_CLIENTE_ID);

            if (dto.getAbonado().getCliente().getId() <= 0)
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ABONADO_CLIENTE_ID, "0");

            return getDao().obtenerMacClientes(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void inicializar(AbonadoArticuloCCDTO dto, boolean modify) {
        dto.setIndSnmpCiclico(0);
        dto.setNumReintentosSnmp(0l);
        dto.setNumSegundosCiclo(0l);
        dto.setRefArticulo(StringUtils.trim(dto.getRefArticulo()));
        dto.setNumSerie(StringUtils.trim(dto.getNumSerie()));

        if (!modify)
            dto.setId(null);
    }

    private void validarCreateModify(AbonadoArticuloCCDTO dto, boolean modify) throws BusinessException, ApiException {
        if (modify && dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ID);

        if (modify && dto.getId() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ID, "0");

        if (dto.getArticulo() == null)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO);

        if (dto.getArticulo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO_ID);

        if (dto.getArticulo().getId() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ARTICULO_ID, "0");

        if (dto.getAbonado() == null)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO);

        if (dto.getAbonado().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_ID);

        if (dto.getAbonado().getId() <= 0)
            throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ABONADO_ID, "0");

        // ¡¡¡El cliente tiene que venir informado en el abonado, no podemos obtener el abonado, ya que se producirían ciclos!!!
        if (dto.getAbonado().getCliente() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_CLIENTE);

        if (dto.getAbonado().getCliente().getId() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_CLIENTE_ID);

        if (dto.getAbonado().getCliente().getId() <= 0)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_CLIENTE_ID, "0");

        try {
            // Dependiendo del tipo de artículo se realizan unas validaciones u otras
            dto.setArticulo(ivArticulosCCBusiness.findById(dto.getArticulo()));
        } catch (RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (dto.getArticulo().getNumAtributos() == 0) {

            // La unidades solo son obligatorias si se indica un almacén
            if (dto.getCodAlmacen() != null) {
                if (dto.getNumUnidades() == null)
                    throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_NUM_UNIDADES);

                if (dto.getNumUnidades() <= 0)
                    throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_NUM_UNIDADES, "0");
            }

        } else {

            // Validación solo un artículo identificador por abonado.
            if (dto.getArticulo().getIdentificadorAbonado() == 1) {
                if (modify) {
                    // Un artículo identificador no puede ser modificado
                    throw new BusinessException(ClassIdEnum.CLASS_0020, ClassErrorEnum.ERROR_1001);
                } else {
                    // Verificamos que el abonado no tenga asignado otro artículo identificador.
                    List<IVArticulosCCDTO> listArticulosIdentificadores;

                    try {
                        listArticulosIdentificadores = ivArticulosCCBusiness.find(new IVArticulosCCDTO().setIdentificadorAbonadoObject(1));
                    } catch (RuleException | ApiException e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                    }

                    if (listArticulosIdentificadores != null && !listArticulosIdentificadores.isEmpty()) {
                        for (IVArticulosCCDTO articuloLoop : listArticulosIdentificadores) {
                            List<AbonadoArticuloCCDTO> listAbonadoArticulo;

                            AbonadoArticuloCCDTO abonadoArticuloFilter = new AbonadoArticuloCCDTO();
                            abonadoArticuloFilter.setAbonado(dto.getAbonado());
                            abonadoArticuloFilter.setArticulo(articuloLoop);

                            try {
                                listAbonadoArticulo = find(dto);
                            } catch (RuleException | ApiException e) {
                                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                            }

                            if (!listAbonadoArticulo.isEmpty()) {
                                throw new ApiException(ClassIdEnum.CLASS_0020, ClassErrorEnum.ERROR_1002);
                            }
                        }
                    }
                }
            }

            if (StringUtils.isBlank(dto.getRefArticulo()))
                throw new ApiException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_REF_ARTICULO);

            // Busco el equipo para determinar si existe en el almacén
            dto.setEquipo(recuperarEquipoDelAlmacen(dto));

            // El equipo puede ser nulo, por ejemplo, si se ha eliminado del almacén
            if (dto.getEquipo() != null) {
                if (dto.getEquipo().getStock() == null)
                    throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_EQUIPO_STOCK);

                if (dto.getEquipo().getStock().getAlmacen() == null)
                    throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_EQUIPO_STOCK_ALMACEN);

                if (dto.getEquipo().getStock().getAlmacen().getId() == null)
                    throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_EQUIPO_STOCK_ALMACEN_ID);

                if (dto.getEquipo().getStock().getAlmacen().getId() <= 0)
                    throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_EQUIPO_STOCK_ALMACEN_ID, "0");

                dto.setCodAlmacen(dto.getEquipo().getStock().getAlmacen().getId());
            } else {
                dto.setCodAlmacen(null);
            }

            dto.setNumUnidades(1d);
        }
    }

    private void tomarArticuloDelAlmacen(AbonadoArticuloCCDTO dto) throws BusinessException, RuleException {
        if (dto == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

        if (dto.getArticulo() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO);

        if (dto.getArticulo().getNumAtributos() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO_NUM_ATRIBUTOS);

        if (dto.getArticulo().getNumAtributos() < 0)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ARTICULO_NUM_ATRIBUTOS, "-1");

        if (dto.getAbonado() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO);

        if (dto.getAbonado().getCliente() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_CLIENTE);

        crearCargoExtra(dto);

        // El artículo se contabiliza mediante equipos
        if (dto.getArticulo().getNumAtributos() != 0) {

            if (dto.getEquipo() == null)
                throw new RuleException(utilsMessages.getMessage(
                        FinalKeyPropertiesEnum.BUSINESS_ABONADO_ARTICULO_MESSAGE_REFERENCIA_NO_EXISTE_EN_EL_ALMACEN, dto.getRefArticulo()));

            // Si el equipo ya tiene asignado un abonado no es posible asignarlo nuevamente
            if (dto.getEquipo().getCodAbonado() != null)
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_ARTICULO_MESSAGE_REFERENCIA_ASIGNADA_A_OTRO_ABONADO,
                                ArticulosFormatter.asString(dto.getArticulo()), dto.getRefArticulo()));

            // Creamos la orden
            IVOrdenesCCDTO orden = recuperarOrdenAlmacenCliente(dto.getCodAlmacen(), dto.getAbonado().getCliente().getId());

            addArticuloAOrden(orden, dto.getArticulo(), dto.getNumUnidades());

            persistirOrden(orden);

            // Le asignamos al equipo el abonado
            dto.getEquipo().setCodAbonado(dto.getAbonado().getId());

            try {
                ivStocksAtributosCCBusiness.modify(dto.getEquipo());
            } catch (RuleException | ApiException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        } else {// El artículo se contabiliza por unidades

            if (dto.getCodAlmacen() != null) {

                // Creamos la orden
                IVOrdenesCCDTO orden = recuperarOrdenAlmacenCliente(dto.getCodAlmacen(), dto.getAbonado().getCliente().getId());

                addArticuloAOrden(orden, dto.getArticulo(), dto.getNumUnidades());

                persistirOrden(orden);
            }
        }
    }

    private IVOrdenesCCDTO recuperarOrdenAlmacenCliente(long codAlmacen, long codCliente) throws BusinessException {
        try {
            if (codAlmacen <= 0)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0011, ERROR_COD_ALMACEN, "0");

            if (codCliente <= 0)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0011, ERROR_CLIENTE, "0");

            // Buscamos una orden que podamos reutilizar
            IVOrdenesCCDTO orden = new IVOrdenesCCDTO();
            orden.setCodOrigen(codAlmacen);
            orden.setCodDestino(codCliente);
            orden.setIndOrden(TipoOrdenesEnum.ALMACEN_CLIENTE.getValue());
            orden.setEstado(new EstadosSPDTO(EstadosSPEnum.INICIAL.getValue()));

            List<IVOrdenesCCDTO> listOrden;

            listOrden = ivOrdenesCCBusiness.find(orden);

            if (listOrden != null && !listOrden.isEmpty()) {
                orden = listOrden.get(0);

                // Buscamos y asociamos los artículos que ya tenga la orden
                IVOrdenListaCCDTO ordenListaFilter = new IVOrdenListaCCDTO();
                ordenListaFilter.setCodOrden(orden.getId());

                orden.setArticulos(ivOrdenListaCCBusiness.find(ordenListaFilter));
            } else
                orden = crearOrden(codAlmacen, codCliente, TipoOrdenesEnum.ALMACEN_CLIENTE);

            orden.setAutoFinalizar(false);

            return orden;
        } catch (RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private IVOrdenesCCDTO recuperarOrdenClienteAlmacen(long codAlmacen, long codCliente) throws BusinessException {
        try {
            if (codAlmacen <= 0)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0011, ERROR_COD_ALMACEN, "0");

            if (codCliente <= 0)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0011, ERROR_CLIENTE, "0");

            // Buscamos una orden que podamos reutilizar
            IVOrdenesCCDTO orden = new IVOrdenesCCDTO();
            orden.setCodOrigen(codCliente);
            orden.setCodDestino(codAlmacen);
            orden.setIndOrden(TipoOrdenesEnum.CLIENTE_ALMACEN.getValue());
            orden.setEstado(new EstadosSPDTO(EstadosSPEnum.INICIAL.getValue()));

            List<IVOrdenesCCDTO> listOrden;

            listOrden = ivOrdenesCCBusiness.find(orden);

            if (listOrden != null && !listOrden.isEmpty()) {
                orden = listOrden.get(0);

                // Buscamos y asociamos los artículos que ya tenga la orden
                IVOrdenListaCCDTO ordenListaFilter = new IVOrdenListaCCDTO();
                ordenListaFilter.setCodOrden(orden.getId());

                orden.setArticulos(ivOrdenListaCCBusiness.find(ordenListaFilter));
            } else
                orden = crearOrden(codCliente, codAlmacen, TipoOrdenesEnum.CLIENTE_ALMACEN);

            orden.setAutoFinalizar(false);

            return orden;
        } catch (RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

    private void addArticuloAOrden(IVOrdenesCCDTO orden, IVArticulosCCDTO articulo, double unidades) throws BusinessException {
        if (orden == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0010, ERROR_ORDEN);

        if (articulo == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0010, ERROR_ARTICULO);

        if (unidades <= 0)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_UNIDADES, 0);

        IVOrdenListaCCDTO ordenLista = crearOrdenLista(orden, articulo);
        ordenLista.setNumUnidades(unidades);
        orden.getArticulos().add(ordenLista);
    }

    private IVOrdenListaCCDTO crearOrdenLista(IVOrdenesCCDTO orden, IVArticulosCCDTO articulo) throws BusinessException {
        if (orden == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0010, ERROR_ORDEN);

        if (articulo == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0010, ERROR_ARTICULO);

        IVOrdenListaCCDTO ordenLista;
        ordenLista = new IVOrdenListaCCDTO();
        ordenLista.setArticulo(articulo);
        ordenLista.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
        ordenLista.setFacturado(true);
        ordenLista.setFecFin(new Date());
        ordenLista.setIndFacturado(1);
        ordenLista.setOrden(orden);
        ordenLista.setNumUnidades(1d);
        return ordenLista;
    }

    private void crearCargoExtra(AbonadoArticuloCCDTO dto) throws BusinessException, RuleException {
        if (dto == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_CARGO_EXTRA_AB_ARTICULO);

        if (param != null //
                && "1".equalsIgnoreCase(StringUtils.trim(param.getValor())) //
                && dto.getArticulo() != null //
                && dto.getArticulo().getIndGenCargoExtra() != null //
                && dto.getArticulo().getIndGenCargoExtra().intValue() == 1 //
                && dto.getArticulo().getImpVenta() != null) {

            if (dto.getAbonado() == null || dto.getAbonado().getId() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO);

            if (dto.getAbonado().getCliente() == null || dto.getAbonado().getCliente().getId() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_CLIENTE);

            if (dto.getNumUnidades() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_NUM_UNIDADES);

            if (dto.getArticulo().getConcepto() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO_CONCEPTO);

            PeriodosBIDTO periodo = new PeriodosBIDTO();
            periodo.setCodCliente(dto.getAbonado().getCliente().getId());
            periodo = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(periodo);

            if (periodo == null)
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_ARTICULO_MESSAGE_NO_SE_PUEDE_CREAR_CARGO_EXTRA));

            CargosBIDTO cargos = new CargosBIDTO();
            cargos.setPeriodo(periodo);
            cargos.setCodCliente(dto.getAbonado().getCliente().getId());
            cargos.setNumCargo(1l);
            cargos.setCodAbonado(dto.getAbonado().getId());
            cargos.setImpCargo(dto.getArticulo().getImpVenta());
            cargos.setIndDebe(1);
            cargos.setCodModulo(1l);
            cargos.setFecCargos(new Date());
            cargos.setConcepto(dto.getArticulo().getConcepto());
            cargos.setNumUnidades(dto.getNumUnidades());
            cargos.setNumFactinterno(0l); // Si facturado numero interno de la factura, sino pues un 0
            cargos.setIndFacturable(1);

            try {
                cargosBIBusiness.create(cargos);
            } catch (RuleException | ApiException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }

            dto.setCargosExtra(cargos);
        }
    }

    private IVOrdenesCCDTO crearOrden(Long origen, Long destino, TipoOrdenesEnum tipo) throws BusinessException {
        if (origen == null || origen <= 0)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0010, ERROR_ORIGEN);

        if (destino == null || destino <= 0)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0010, ERROR_DESTINO);

        if (tipo == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0010, ERROR_TIPO);

        IVOrdenesCCDTO orden = new IVOrdenesCCDTO();
        SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.EXTEND_DATE_FORMAT);

        orden.setArticulos(new ArrayList<>());
        orden.setCodOrigen(origen);
        orden.setCodDestino(destino);
        orden.setEstado(new EstadosSPDTO(EstadosSPEnum.INICIAL.getValue()));
        orden.setFecOrden(new Date());
        orden.setIndOrden(tipo.getValue());
        orden.setName(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_APP_GENERADO_AUTOMATICAMENTE) + ": " + sdf.format(new Date()));

        return orden;
    }

    private IVStocksAtributosCCDTO recuperarEquipoDelAlmacen(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

        if (dto.getArticulo() == null || dto.getArticulo().getId() == null || dto.getArticulo().getId() <= 0)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO);

        if (dto.getRefArticulo() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_REF_ARTICULO);

        IVStocksAtributosCCDTO stockAtributo = new IVStocksAtributosCCDTO();

        stockAtributo.setCodAtributo(1l);
        stockAtributo.setStock(new IVStocksCCDTO(null, dto.getArticulo().getId()));
        stockAtributo.setTxtAtributo(dto.getRefArticulo());

        List<IVStocksAtributosCCDTO> listado;

        try {
            listado = ivStocksAtributosCCBusiness.find(stockAtributo);
        } catch (RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (listado != null && !listado.isEmpty()) {
            stockAtributo = listado.get(0);
        } else {
            return null;
        }

        return stockAtributo;
    }

    private void devolverArticuloAlAlmacen(AbonadoArticuloCCDTO dto) throws BusinessException, RuleException {
        if (dto == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

        if (dto.getArticulo() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO);

        if (dto.getArticulo().getNumAtributos() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ARTICULO_NUM_ATRIBUTOS);

        if (dto.getArticulo().getNumAtributos() < 0)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0008, ERROR_ARTICULO_NUM_ATRIBUTOS, "-1");

        if (dto.getAbonado() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO);

        if (dto.getAbonado().getCliente() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0002, ERROR_ABONADO_CLIENTE);

        eliminarCargoExtra(dto);

        // El artículo se contabiliza mediante equipos
        if (dto.getArticulo().getNumAtributos() != 0) {

            if (dto.getEquipo() == null)
                throw new RuleException(utilsMessages.getMessage(
                        FinalKeyPropertiesEnum.BUSINESS_ABONADO_ARTICULO_MESSAGE_REFERENCIA_NO_EXISTE_EN_EL_ALMACEN, dto.getRefArticulo()));

            // Si el equipo pertenece al mismo abonado que estamos modificado podemos hacer la devolución
            if (dto.getEquipo().getCodAbonado().equals(dto.getAbonado().getId())) {

                // Creamos la orden
                IVOrdenesCCDTO orden = recuperarOrdenClienteAlmacen(dto.getCodAlmacen(), dto.getAbonado().getCliente().getId());

                addArticuloAOrden(orden, dto.getArticulo(), dto.getNumUnidades());

                persistirOrden(orden);

                // Actualizamos el equipo y le asignamos el abonado
                dto.getEquipo().setCodAbonado(null);

                try {
                    ivStocksAtributosCCBusiness.modify(dto.getEquipo());
                } catch (RuleException | ApiException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            }
        } else { // El artículo se contabiliza por unidades

            if (dto.getCodAlmacen() != null) {

                // Creamos la orden
                IVOrdenesCCDTO orden = recuperarOrdenClienteAlmacen(dto.getCodAlmacen(), dto.getAbonado().getCliente().getId());

                addArticuloAOrden(orden, dto.getArticulo(), dto.getNumUnidades());

                persistirOrden(orden);
            }
        }
    }

    private void eliminarCargoExtra(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(ClassIdEnum.CLASS_0020, GenericErrorEnum.ERROR_0001);

        if (dto.getCargosExtra() != null //
                && dto.getCargosExtra().getId() != null //
                && dto.getCargosExtra().getId().longValue() > 0 //
                && (dto.getCargosExtra().getNumFactinterno() == null || dto.getCargosExtra().getNumFactinterno().intValue() <= 0)) {

            try {
                cargosBIBusiness.delete(dto.getCargosExtra());
            } catch (RuleException | ApiException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }

            dto.setCargosExtra(new CargosBIDTO());
        }

    }

    private void persistirOrden(IVOrdenesCCDTO orden) throws BusinessException {
        try {
            if (orden.getId() == null)
                ivOrdenesCCBusiness.create(orden);
            else
                ivOrdenesCCBusiness.modify(orden);
        } catch (RuleException | ApiException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }

    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setIvOrdenesCCBusiness(IIVOrdenesCCBusiness ivOrdenesCCBusiness) {
        this.ivOrdenesCCBusiness = ivOrdenesCCBusiness;
    }

    public void setIvOrdenListaCCBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        this.ivOrdenListaCCBusiness = ivOrdenListaCCBusiness;
    }
}
