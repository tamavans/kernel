package es.gossan.kernel.app.co.cobros.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.kernel.app.co.cobros.mapper.IntroCarteraCOMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.security.dto.GosUserDTO;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IntroCarteraCOBusiness extends AdapterBasicBusiness<IntroCarteraCODTO, IntroCarteraCOMapper> implements IIntroCarteraCOBusiness {

    private static final long serialVersionUID = -2998582327430272502L;
    private static final Logger logger = LoggerFactory.getLogger(IntroCarteraCOBusiness.class);

    private static final String COD_INTRO_CARTERA = "codIntroCartera";
    private static final String COD_INCIDENCIA = "codIncidencia";
    private static final String IMP_IMPORTE = "impImporte";
    private static final String IND_REFINANCIACION = "indRefinanciacion";
    private static final String FACTURA = "factura";
    private static final String FACTURA_ID = "factura.id";
    private static final String FACTURA_NUM_FACTURA = "factura.numFactura";

    private transient IContextApp contextApp;

    @Override
    public void init() {
        // No hacemos hada
    }

    @Override
    protected void beforeCreate(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCodAbonado() == null) {
            dto.setCodAbonado(0l);
        }
        if (StringUtils.isBlank(dto.getUsuario())) {
            GosUserDTO gu = contextApp.getUser();
            if (gu != null)
                dto.setUsuario(gu.getUsername());
            else
                dto.setUsuario("SISTEMA");
        }
        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }
        if (dto.getIndDesaplicado() == null) {
            dto.setIndDesaplicado(0l);
        }
        if (dto.getIndRefinanciacion() == null) {
            dto.setIndRefinanciacion(0l);
        }
    }

    @Override
    protected void beforeFindById(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);
    }

    @Override
    protected void beforeDelete(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        // Para eliminar tenemos que filtrar por codIntroCartera o factura o ambos.
        if (dto.getCodIntroCartera() == null && dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);
        else if (dto.getFactura() != null && dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);
    }

    @Override
    protected void beforeModify(IntroCarteraCODTO dto) throws RuleException, BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);
    }

    @Override
    public List<IntroCarteraCODTO> obtenerCodIncidencias(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        try {
            return getDao().obtenerCodIncidencias(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public List<IntroCarteraCODTO> obtenerDatosPago(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        List<IntroCarteraCODTO> list = null;

        try {
            IntroCarteraCODTO intro = new IntroCarteraCODTO() {
                private static final long serialVersionUID = -2701584279550937147L;

                @SuppressWarnings("unused")
                public List<DomainDTO> getListadoDominio() {
                    return contextApp.getUser().getDominios();
                }
            };

            copiarPropiedades(dto, intro);
            list = getDao().obtenerDatosPago(intro);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }

        return list;
    }

    private void copiarPropiedades(IntroCarteraCODTO dto, IntroCarteraCODTO intro) {
        try {
            BeanUtils.copyProperties(intro, dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        List<IntroCarteraCODTO> list = null;

        try {
            list = getDao().obtenerDatosDesaplicarPago(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }

        return list;
    }

    @Override
    public void updateIncidencia(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().updateIncidencia(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public void actualizarCaja(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().actualizarCaja(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public Long obtenerIndDesaplicado(IntroCarteraCODTO dto) throws BusinessException, ApiException {
        Long cod = null;

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            cod = getDao().obtenerIndDesaplicado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
        return cod;
    }

    @Override
    public void updateIntroCarteraDesplicar(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().updateIntroCarteraDesplicar(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public List<Double> obtenerImporteIncidencia(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIncidencia() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INCIDENCIA);

        try {
            return getDao().obtenerImporteIncidencia(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    public void updateCambioFactura(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        if (StringUtils.isBlank(dto.getFactura().getNumFactura()))
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, FACTURA_NUM_FACTURA);

        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    public void updateRefinanciacion(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        if (dto.getIndRefinanciacion() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, IND_REFINANCIACION);

        try {
            getDao().updateRefinanciacion(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    public void addCargo(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        if (dto.getImpImporte() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, IMP_IMPORTE);

        try {
            getDao().addCargo(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    // actualiza el campo observaciones
    @Override
    public void fixTxtObsDesaplicado(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            getDao().fixTxtObsDesaplicado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public Long totalMovimientos() throws BusinessException {
        try {
            return getDao().totalMovimientos();
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public List<IntroCarteraCODTO> findPagoRemesa(IntroCarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0001);

        if (dto.getCodIntroCartera() == null)
            throw new ApiException(ClassIdEnum.CLASS_0015, GenericErrorEnum.ERROR_0002, COD_INTRO_CARTERA);

        try {
            return getDao().findPagoRemesa(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}