package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

public class FixDescriptionsDevolucion implements IDevolucionesBancarias {

    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IUtilsMessages utilsMessages;

    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        dto.setRefInterna(StringUtils.trim(dto.getRefInterna()));
        dto.setNumFactura(StringUtils.trim(dto.getNumFactura()));
    }

    @Override
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {

        ErroresRecepcionCSBDTO error = null;
        List<IntroCarteraCODTO> elist = null;
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        try {
            intro.setCodIntroCartera(Long.parseLong(dto.getRefInterna()));
            elist = introCarteraCOBusiness.find(intro);
        } catch (NumberFormatException ex) {
            elist = null;
        }

        // 1 Obtener el registro co intro cartera
        intro = null;
        if (elist != null && !elist.isEmpty()) {
            intro = elist.get(0);
        } else {
            if (!StringUtils.isBlank(dto.getNumFactura())) {
                intro = new IntroCarteraCODTO();
                intro.setCodIntroCartera(null);
                intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PAGO_BANCARIO.getValue());
                intro.setMaxFecIntro(Boolean.TRUE);
                intro.setFactura(new FacturaBIDTO());
                // FACTURA NUM: 001062 FECHA: 01/02/20 14
                intro.getFactura().setNumFactura(dto.getNumFactura());
                elist = introCarteraCOBusiness.find(intro);
                intro = null;
                if (elist != null && !elist.isEmpty()) {
                    intro = elist.get(0);
                }
            }
        }

        if (intro != null) {
            intro.setTxtObsDesaplicado(dto.getContexto().getFileName());
            introCarteraCOBusiness.fixTxtObsDesaplicado(intro);
        } else {
            error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_GET_N19_CSB_NO_ENCONTRADO));
        }

        return error;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
