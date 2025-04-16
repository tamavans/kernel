package es.gossan.kernel.app.co.cobros.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.iban4j.IbanUtil;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCOCodN19Enum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.co.cobros.dto.CarteraUpdatePayInfoDTO;
import es.gossan.kernel.app.co.cobros.mapper.CarteraCOMapper;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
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
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CarteraCOBusiness extends AdapterBasicBusiness<CarteraCODTO, CarteraCOMapper> implements ICarteraCOBusiness {

    private static final long serialVersionUID = 8421190037635521664L;

    private static final String ID = "id";
    private static final String FACTURA = "factura";
    private static final String FACTURA_ID = "factura.id";
    private static final String COD_CLIENTE = "codCliente";
    private static final String FACTURA_NUM_FACTURA = "factura.numFactura";
    private static final String IMP_DEBE = "impDebe";

    private ILogCCBusiness logCCBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private IContextApp contextApp;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCodAbonado() == null) {
            dto.setCodAbonado(0l);
        }
    }

    @Override
    protected void beforeModify(CarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        Long codN19;
        try {
            codN19 = getDao().obtenerCodN19FormaPago(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (codN19 != null && codN19.longValue() > 0) {
            if (StringUtils.isBlank(dto.getTxtNumformatopago())) {
                String ccc;
                try {
                    ccc = getDao().obtenerCCCPorDefecto(dto);
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
                if (StringUtils.isBlank(ccc)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_VALIDAR_CCC));
                } else {
                    dto.setTxtNumformatopago(ccc.replace("-", ""));
                }
            } else {
                dto.setTxtNumformatopago(dto.getTxtNumformatopago().replace("-", ""));
            }
        }
    }

    @Override
    protected void beforeDelete(CarteraCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA_ID);
    }

    public void update(List<CarteraCODTO> dto) throws RuleException, BusinessException, ApiException {
        if (dto != null && !dto.isEmpty()) {
            for (CarteraCODTO cartera : dto) {
                modify(cartera);
            }
        }
    }

    @Override
    public List<CarteraCODTO> findCSBExtraordinario(CarteraCODTO dto) throws BusinessException {
        try {
            return getDao().findCSBExtraordinario(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public void updateCSBExtra(List<CarteraCODTO> list) throws BusinessException, ApiException {
        if (list != null && !list.isEmpty()) {
            for (CarteraCODTO dto : list) {
                if (dto.getId() == null)
                    throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, ID);

                try {
                    if (UtilsEnum.instance.compararFechas(dto.getFecGeneracion(), new Date()) > 0) {
                        dto.setFecGeneracion(UtilsEnum.instance.limpiarFecha(new Date()));
                    }
                    getDao().updateCSBExtra(dto);
                } catch (SQLException | GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
                }
            }
        }

    }

    @Override
    public Double deudaTotalCliente(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getCodCliente() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, COD_CLIENTE);

        try {
            return getDao().deudaTotalCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Double obtenerImporteClienteCartera(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getCodCliente() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, COD_CLIENTE);

        try {
            return getDao().obtenerImporteClienteCartera(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void updateDevolucion(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);
        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, ID);

        try {
            getDao().updateDevolucion(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void deleteByIntroCartera(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);
        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, ID);

        try {
            getDao().deleteByIntroCartera(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void updateCambioFactura(CarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        if (StringUtils.isBlank(dto.getFactura().getNumFactura()))
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA_NUM_FACTURA);

        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, be);
        }
    }

    @Override
    public void updateImporte(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);
        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, ID);

        try {
            getDao().updateImporte(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> obtenerDatosPago(CarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        try {
            CarteraCODTO intro = new CarteraCODTO() {

                private static final long serialVersionUID = 8224783722011384514L;

                @SuppressWarnings("unused")
                public List<DomainDTO> getListadoDominio() {
                    return contextApp.getUser().getDominios();
                }
            };

            copiarPropiedades(dto, intro);
            return getDao().obtenerDatosPago(intro);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void copiarPropiedades(CarteraCODTO dto, CarteraCODTO intro) throws BusinessException {
        try {
            BeanUtils.copyProperties(intro, dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long obtenerIdentificadorRefinanciacion() throws BusinessException {
        try {
            return getDao().obtenerIdentifRefinanciacion();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Long existeEnCarteraPorNumFactInterno(CarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        try {
            return getDao().existeEnCarteraPorNumFactInterno(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> obtenerAbonoCarteraPorIDFactura(CarteraCODTO dto) throws BusinessException, ApiException {

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA);

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, FACTURA_ID);

        try {
            return getDao().obtenerAbonoCarteraPorIDFactura(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> obtenerAbonoCarteraPorCliente(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getCodCliente() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, COD_CLIENTE);

        try {
            return getDao().obtenerAbonoCarteraPorCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> obtenerDarkSideCarteraPorCliente(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getCodCliente() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, COD_CLIENTE);

        try {
            return getDao().obtenerDarkSideCarteraPorCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> sepa(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        try {
            return getDao().sepa(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> cargoEnTarjeta(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        try {
            return getDao().cargoEnTarjeta(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> remesaStripe(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        try {
            return getDao().remesaStripe(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<CarteraCODTO> enviarFacturasElectronicas(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        try {
            return getDao().enviarFacturasElectronicas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void updateFechaGeneracionCartera(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);
        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, ID);

        try {
            getDao().updateFechaGeneracionCartera(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public void changeIBAN(CarteraUpdatePayInfoDTO dto) throws BusinessException {
        try {
            getDao().changeIBAN(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public void changeFormaPago(CarteraUpdatePayInfoDTO dto) throws BusinessException {
        try {
            getDao().changeFormaPago(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public void addCargo(CarteraCODTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);
        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, ID);
        if (dto.getImpDebe() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, IMP_DEBE);

        try {
            getDao().addCargo(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, e);
        }
    }

    @Override
    public void cambiarSistemaPago(CarteraCODTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, "id");

        if (dto.getFecGeneracion() == null)
            throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_FEC_GENERACION);

        if (dto.getIndFormapago() == null)
            throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_FORMAS_PAGO_NAME_SINGULAR);

        FormaPagoCODTO formapago = formasPagoCOBusiness.findById(new FormaPagoCODTO(dto.getIndFormapago()));

        switch (formapago.getIndTipo()) {
            case DEFECTO:
                if (formapago.getCodBancoN19() != null && formapago.getCodN19() != FormaPagoCOCodN19Enum.NO_ES_N19) { // Es bancaria
                    if (StringUtils.isBlank(dto.getTxtNumformatopago()))
                        throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002,
                                FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_TXT_NUM_FORMATO_PAGO_IBAN);

                    if (!IbanUtil.isValid(dto.getTxtNumformatopago()))
                        throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0012,
                                FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_TXT_NUM_FORMATO_PAGO_IBAN);

                    if (StringUtils.isBlank(dto.getTxtTitular()))
                        throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002,
                                FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_TXT_TITULAR);
                } else {
                    dto.setTxtNumformatopago(null);
                    dto.setTxtTitular(null);
                }
                break;
            case DOMICILIACION:
                if (StringUtils.isBlank(dto.getTxtNumformatopago()))
                    throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_TXT_NUM_FORMATO_PAGO_IBAN);

                if (!IbanUtil.isValid(dto.getTxtNumformatopago()))
                    throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0012,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_TXT_NUM_FORMATO_PAGO_IBAN);

                if (StringUtils.isBlank(dto.getTxtTitular()))
                    throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_TXT_TITULAR);
                break;
            case TARJETA:
                if (StringUtils.isBlank(dto.getTxtNumformatopago()))
                    throw new RuleException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002,
                            FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CARTERAS_FIELD_TXT_NUM_FORMATO_PAGO_IBAN);

                dto.setTxtTitular(null);
                break;
            default:
                dto.setTxtNumformatopago(null);
                dto.setTxtTitular(null);
        }

        CarteraCODTO dtoBD = findById(dto);

        dtoBD.setFecGeneracion(dto.getFecGeneracion());
        dtoBD.setIndFormapago(dto.getIndFormapago());
        dtoBD.setTxtNumformatopago(dto.getTxtNumformatopago());
        dtoBD.setTxtTitular(dto.getTxtTitular());

        modify(dtoBD);

        if (dto.getFactura() != null && dto.getFactura().getId() != null) {
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setFactura(dto.getFactura());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.obtenerCodIncidencias(intro);
            if (list != null && !list.isEmpty()) {
                for (IntroCarteraCODTO ele : list) {
                    incidenciasPasosSPBusiness.avanzarIncidencia(new IncidenciasPasosSPDTO(ele.getCodIncidencia()));
                }
            }
        }

        LogCCDTO log = new LogCCDTO();
        log.setClass(CarteraCOBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        log.setTxtOperacion(ILogCCBusiness.OPERACION.CAMBIO_SISTEMA_PAGO.name());
        log.setDescription("Cambio sistema pago elemento [nf: " + (dto.getFactura() != null ? dto.getFactura().getId() : "null") + "; fpago:"
                + dto.getIndFormapago() + "; ccc: " + dto.getTxtNumformatopago() + "] ");
        logCCBusiness.create(log);
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}
