package es.gossan.kernel.app.co.cobros.devoluciones.business;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;
import jakarta.annotation.PostConstruct;

public class CargoDirectoDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = LoggerFactory.getLogger(CargoDirectoDevolucionDecorator.class);

    private ICarteraCOBusiness carteraCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IUtilsMessages utilsMessages;

    private Double cargoPorDevolucion = null;

    @PostConstruct
    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_CARGO_DIRECTO_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        ErroresRecepcionCSBDTO error = null;
        if (dto.getCartera() != null && dto.getCartera().getId() != null) {
            if (cargoPorDevolucion == null) {
                error = new ErroresRecepcionCSBDTO();
                error.setNombre(dto.getNombre());
                error.setCodigo(dto.getRefInterna());
                error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_DIRECTO_ERR_CONFIG));

            } else {
                if (dto.getCartera() != null && dto.getCartera().getId() != null) {
                    CarteraCODTO c = carteraCOBusiness.findById(CarteraCODTO.builder().id(dto.getCartera().getId()).build());
                    c.setImpDebe(c.getImpDebe() + cargoPorDevolucion);
                    // ImpHaber mantenemos el valor que exista.
                    carteraCOBusiness.updateImporte(c);
                    IntroCarteraCODTO ic = introCarteraCOBusiness
                            .findById(IntroCarteraCODTO.builder().codIntroCartera(dto.getCartera().getId()).build());
                    ic.setImpDebe(ic.getImpDebe() + cargoPorDevolucion);
                    // ImpHaber mantenemos el valor que exista.
                    introCarteraCOBusiness.updateImporte(ic);
                }
            }
        }
        return error;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        try {
            ParamGSDTO pdto = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGO_DIRECTO_DEVOLUCION, paramFilters);
            if (pdto != null && !StringUtils.isBlank(pdto.getValor()))
                cargoPorDevolucion = Double.parseDouble(pdto.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
