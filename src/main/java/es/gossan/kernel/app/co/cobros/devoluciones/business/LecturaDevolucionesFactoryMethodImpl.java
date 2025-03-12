package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.kernel.app.co.cobros.business.IFormasPagoCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

public class LecturaDevolucionesFactoryMethodImpl implements ILecturaDevolucionesFactoryMethod {

    private static final Logger logger = LoggerFactory.getLogger(LecturaDevolucionesFactoryMethodImpl.class);

    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private IUtilsMessages utilsMessages;

    @Override
    public ILecturaDevolucionesTemplate crearLector(TipoFicheroDevolucion tipo) throws BusinessException, ApiException {
        ILecturaDevolucionesTemplate lector = null;

        if (tipo == null)
            tipo = TipoFicheroDevolucion.SEPA_XML;

        switch (tipo) {
            case SEPA_XML:
                lector = crearLecturaSEPAXML();
                break;
            case SEPA_X9D:
                lector = crearLecturaSEPAX9D();
            case SEPA_TXT:
                lector = new LecturaSEPATextoTemplate();
                break;
            case N19:
                lector = new LecturaN19TextoDevolucionesTemplate();
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Fichero desconocido");
        }
        return lector;
    }

    private ILecturaDevolucionesTemplate crearLecturaSEPAXML() throws BusinessException, ApiException {
        List<WrapperDTO<String, String>> tokensNFactura = recuperarNFacturaTemplates();
        return new LecturaSEPATemplate(tokensNFactura, utilsMessages);
    }

    private ILecturaDevolucionesTemplate crearLecturaSEPAX9D() throws BusinessException, ApiException {
        List<WrapperDTO<String, String>> tokensNFactura = recuperarNFacturaTemplates();
        return new LecturaSEPAX9DTemplate(tokensNFactura, utilsMessages);
    }

    private List<WrapperDTO<String, String>> recuperarNFacturaTemplates() throws BusinessException, ApiException {
        List<WrapperDTO<String, String>> tokensNFactura = new ArrayList<>();
        FormaPagoCODTO filtro = new FormaPagoCODTO();
        filtro.setFiltroN19(Boolean.TRUE);
        List<FormaPagoCODTO> listFPago = null;
        try {
            listFPago = formasPagoCOBusiness.find(filtro);
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
        }

        if (listFPago != null && !listFPago.isEmpty()) {
            String[] aux;
            for (FormaPagoCODTO e : listFPago) {
                if (!StringUtils.isBlank(e.getTxtDescripcionDefecto())) {
                    aux = e.getTxtDescripcionDefecto().split("%NUMFACTURA%");
                    if (aux.length > 1) {
                        tokensNFactura.add(new WrapperDTO<String, String>(aux[0], StringUtils.substringBetween(aux[1], "", "%")));
                    }
                }
            }
        }
        listFPago = null;
        return tokensNFactura;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
