package es.gossan.kernel.app.it.gosresources;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.enumerados.facturas.impresion.OrigenPeticionEnum;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.helpers.http.GosConnectionException;
import es.gossan.helpers.http.GosRuleConnectionException;
import es.gossan.helpers.http.HTTPUtils;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.security.GosSecurity;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class GosResourcesConn {

    private static final Logger logger = LoggerFactory.getLogger(GosResourcesConn.class);

    private IParamGSBusiness paramGSBusiness;
    private GosSecurity gosSecurity;

    private String url;

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);

            if (param != null) {
                url = param.getValor();
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    public boolean pasoAContabilidad(String mail, Long codCliente, Long codClienteDesde, Long codClienteHasta, Long periodo, String nameFichero,
            Long numFactInterno, boolean esFacturacion, boolean esSimulacion) throws BusinessException {
        try {
            if (url == null) {
                logger.error("Falta parametro {}", FinalParamGSEnum.SERVICIOS_EXTERNOS.getKey());
                return false;
            }

            String params = "";

            if (esFacturacion) {
                params += "&GetAccounting=true";
            } else {
                params += "&GetCOAccounting=true";
            }

            if (!StringUtils.isBlank(mail)) {
                params += "&MAIL=" + URLEncoder.encode(mail, "UTF-8");
            }

            if (codCliente != null) {
                params += "&CODCLIENTE=" + codCliente;
            }
            if (codClienteDesde != null) {
                params += "&CODCLIENTEDESDE=" + codClienteDesde;
            }
            if (codClienteHasta != null) {
                params += "&CODCLIENTEHASTA=" + codClienteHasta;
            }
            if (periodo != null) {
                params += "&PERIODO=" + periodo;
            }
            if (nameFichero != null) {
                params += "&NAMEFICHERO=" + URLEncoder.encode(nameFichero, "UTF-8");
            }
            if (numFactInterno != null) {
                params += "&NUMFACTINTERNO=" + numFactInterno;
            }

            // Si el operador no tiene permiso para hacer paso contable real y si el simulado, se fuerza el modo simulacion
            if (gosSecurity.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM)
                    && !gosSecurity.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)) {
                esSimulacion = true;
            }

            if (esSimulacion) {
                params += "&SIMULACION=1";
            }

            HTTPUtils.client.validateResponse(HTTPUtils.client.send(Method.POST, null, url + params, null, null));

            return true;
        } catch (GosConnectionException | GosRuleConnectionException e) {
            logger.error(e.getMessage(), e);
            return false;
        } catch (UnsupportedEncodingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * Hace una llamada a gosresources para realizar el paso contable de la factura.
     * 
     * @param factura
     *            Factura a pasar a contabilidad.<br>
     *            Si es nula no se realiza el paso contable.<br>
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>tipDocum</li>
     *            <li>numFactura</li>
     *            <li>id</li>
     *            </ul>
     * @return Verdadero si se ejecuta con éxito, Falso en caso contrario.
     */
    public boolean pasoAContabilidad(FacturaBIDTO factura) {
        try {
            if (factura != null //
                    && (factura.getTipDocum() == TipoDocumentoEnum.ABONO.getId() //
                            || factura.getTipDocum() == TipoDocumentoEnum.INSTANTANEA.getId() //
                            || factura.getTipDocum() == TipoDocumentoEnum.CICLICA.getId())) {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_DIR_CONTABLE_ACCOUNTING);
                if (param != null && !StringUtils.isBlank(param.getValor()) && !StringUtils.isBlank(factura.getNumFactura())) {
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
                    Date date = new Date(System.currentTimeMillis());

                    return pasoAContabilidad(null, null, null, null, null, factura.getNumFactura() + "_" + formatter.format(date), factura.getId(),
                            true, false);
                }
            }

            return true;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return false;
        }
    }

    /**
     * Refresca la caché de GsParam.
     */
    public void refresh() throws GosConnectionException, GosRuleConnectionException {
        ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, null, url + "&updatec=true", null, null);

        HTTPUtils.client.validateResponse(response);
    }

    public byte[] printBill(OrigenPeticionEnum origenPeticion, long codFactura) {
        try {
            String params = "";

            params += "&origenPeticion=" + origenPeticion.getValor();

            params += "&GetBill=" + codFactura;

            ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, null, url + params, null, null);

            HTTPUtils.client.validateResponse(response);

            HttpEntity entity = response.getEntity();

            return entity != null ? entity.getContent().readAllBytes() : null;
        } catch (Exception e) {
            return new byte[0];
        }
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setGosSecurity(GosSecurity gosSecurity) {
        this.gosSecurity = gosSecurity;
    }
}
