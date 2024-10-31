package es.gossan.kernel.app.bi.facturacion.business;

import static es.gossan.common.dto.app.gs.param.FinalParamGSEnum.BONO_SOCIAL_CODIGO_PROCESO_PAGO;
import static es.gossan.common.dto.app.gs.param.FinalParamGSEnum.BONO_SOCIAL_DESCRIPCION;
import static es.gossan.common.dto.app.gs.param.FinalParamGSEnum.BONO_SOCIAL_IMPORTE;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.core.exceptions.BonoSocialException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BonoSocialException.class)
public class BonoSocialBIBusiness implements IBonoSocialBIBusiness {

    public static final long BONO_SOCIAL_ATRIBUTO_ID = 8500L;
    public static final long BONO_SOCIAL_DESDE_ATRIBUTO_ID = 8501L;
    public static final long BONO_SOCIAL_HASTA_ATRIBUTO_ID = 8502L;

    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    private static final Logger logger = LoggerFactory.getLogger(BonoSocialBIBusiness.class);

    @Override
    public BonoSocial getBonoSocial(Long clientId) throws BonoSocialException {
        if (tieneBonoSocial(clientId)) {
            return new BonoSocial(getImporteConfigurado(), getFechaConfigurada(clientId, BONO_SOCIAL_DESDE_ATRIBUTO_ID),
                    getFechaConfigurada(clientId, BONO_SOCIAL_HASTA_ATRIBUTO_ID), getCodigoProcesoPago(), getNumBono(clientId), getTextoLegal());
        }
        return null;
    }

    private boolean tieneBonoSocial(Long clientId) throws BonoSocialException {
        try {
            ClienteAtributoCCDTO clienteAtributoCCDTO = buildClientAttributeFilter(clientId, BONO_SOCIAL_ATRIBUTO_ID);
            List<ClienteAtributoCCDTO> storedAttributes = clienteAtributoCCBusiness.find(clienteAtributoCCDTO);
            for (ClienteAtributoCCDTO storedAttribute : storedAttributes) {
                if (isAtributoBonoSocialValido(storedAttribute)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            logger.info("tieneBonoSocial: clientId " + clientId, e);
            throw new BonoSocialException("Error determinando si el cliente tiene el bono social");
        }
    }

    private Double getImporteConfigurado() throws BonoSocialException {
        try {
            ParamGSDTO paramGSDTO = paramGSBusiness.obtenerParametro(BONO_SOCIAL_IMPORTE);
            return Double.valueOf(paramGSDTO.getValor().trim());
        } catch (Exception e) {
            logger.info("getImporte ", e);
            throw new BonoSocialException("Error obteniendo el importe del bono social");
        }
    }

    @Override
    public boolean tipoDocumentoPermitido(TipoDocumentoEnum tipoDocumento) throws BonoSocialException {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BONO_SOCIAL_TIPOS_DOCUMENTOS_PERMITIDOS);

            // Por defecto solo las cíclicas
            if (param == null || param.getValorMultiple() == null) {
                return tipoDocumento.equals(TipoDocumentoEnum.CICLICA);
            }

            for (String value : param.getValorMultiple()) {
                if (tipoDocumento.equals(TipoDocumentoEnum.inverse(Long.parseLong(value.trim())))) {
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            logger.info("tipoDocumentoSoportado ", e);
            throw new BonoSocialException("Error obteniendo los tipos de documentos soportados");
        }
    }

    private Date getFechaConfigurada(long clientId, long codAtributo) throws BonoSocialException {
        try {
            ClienteAtributoCCDTO clienteAtributoCCDTO = buildClientAttributeFilter(clientId, codAtributo);
            List<ClienteAtributoCCDTO> storedAttributes = clienteAtributoCCBusiness.find(clienteAtributoCCDTO);
            for (ClienteAtributoCCDTO storedAttribute : storedAttributes) {
                if (storedAttribute.getAtributo().getId() == codAtributo) {
                    if (isEmptyAttribute(storedAttribute)) {
                        return null;
                    }
                    return toDate(storedAttribute.getValue());
                }
            }
            throw new BonoSocialException("No se ha podido determinar la fecha del bono social para el cliente");
        } catch (Exception e) {
            logger.info("getFechaConfigurada: clientId " + clientId + " - codAtributo " + codAtributo, e);
            throw new BonoSocialException("Error determinando la fecha de aplicación del bono social");
        }
    }

    private CodigoProcesoPagoEnum getCodigoProcesoPago() throws BonoSocialException {
        try {
            ParamGSDTO paramGSDTO = paramGSBusiness.obtenerParametro(BONO_SOCIAL_CODIGO_PROCESO_PAGO);
            return CodigoProcesoPagoEnum.fromValue(Integer.valueOf(paramGSDTO.getValor().trim()));
        } catch (Exception e) {
            logger.info("getCodigoProcesoPago ", e);
            throw new BonoSocialException("Error obteniendo el código de proceso de pago del bono social");
        }
    }

    private static boolean isAtributoBonoSocialValido(ClienteAtributoCCDTO storedAttribute) {
        return storedAttribute.getAtributo().getId() == BONO_SOCIAL_ATRIBUTO_ID && storedAttribute.getValue() != null
                && !storedAttribute.getValue().trim().equals("");
    }

    @NotNull
    private static ClienteAtributoCCDTO buildClientAttributeFilter(long clientId, long codAtributo) {
        ClienteCCDTO client = new ClienteCCDTO();
        client.setId(clientId);
        AtributosDTO attribute = new AtributosDTO();
        attribute.setId(codAtributo);
        ClienteAtributoCCDTO clienteAtributoCCDTO = new ClienteAtributoCCDTO();
        clienteAtributoCCDTO.setCliente(client);
        clienteAtributoCCDTO.setAtributo(attribute);
        return clienteAtributoCCDTO;
    }

    private Date toDate(String dateAsString) throws BonoSocialException {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);
            return sdf.parse(dateAsString);
        } catch (Exception e) {
            logger.info("toDate " + dateAsString, e);
            throw new BonoSocialException("Error convirtiendo la fecha");
        }
    }

    private static boolean isEmptyAttribute(ClienteAtributoCCDTO storedAttribute) {
        return storedAttribute.getValue() == null || storedAttribute.getValue().trim().equals("");
    }

    @Override
    public boolean isActive() throws BonoSocialException {
        try {
            ParamGSDTO paramBonoSocialImporte = paramGSBusiness.obtenerParametro(BONO_SOCIAL_IMPORTE);
            ParamGSDTO paramBonoSocialCodigoProcesoPago = paramGSBusiness.obtenerParametro(BONO_SOCIAL_CODIGO_PROCESO_PAGO);

            return paramBonoSocialImporte != null && Double.valueOf(paramBonoSocialImporte.getValor().trim()) > 0
                    && paramBonoSocialCodigoProcesoPago != null && Integer.valueOf(paramBonoSocialCodigoProcesoPago.getValor().trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        } catch (Exception e) {
            throw new BonoSocialException("Error al determinar si el bono social está activo", e);
        }
    }

    private String getNumBono(long clientId) throws BonoSocialException {
        try {
            ClienteAtributoCCDTO clienteAtributoCCDTO = buildClientAttributeFilter(clientId, BONO_SOCIAL_ATRIBUTO_ID);
            List<ClienteAtributoCCDTO> storedAttributes = clienteAtributoCCBusiness.find(clienteAtributoCCDTO);
            for (ClienteAtributoCCDTO storedAttribute : storedAttributes) {
                if (storedAttribute.getAtributo().getId() == BONO_SOCIAL_ATRIBUTO_ID) {
                    if (isEmptyAttribute(storedAttribute)) {
                        return null;
                    }
                    return storedAttribute.getValue();
                }
            }
            throw new BonoSocialException("No se ha podido determinar el número del bono social para el cliente " + clientId);
        } catch (Exception e) {
            throw new BonoSocialException("Error al determinar el número del bono social para el cliente " + clientId, e);
        }
    }

    private String getTextoLegal() throws BonoSocialException {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(BONO_SOCIAL_DESCRIPCION);

            if (param != null) {
                return param.getValor();
            }

            return "";
        } catch (Exception e) {
            throw new BonoSocialException("Error al determinar el texto legar del bono social", e);
        }
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
