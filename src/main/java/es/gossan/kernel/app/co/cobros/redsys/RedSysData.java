package es.gossan.kernel.app.co.cobros.redsys;

import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class RedSysData {

    public static final String TYPE = "REDSYS";
    public static final String ALGORITMO = "HMAC_SHA256_V1";
    public static final String FORMATO = "#0.00";
    public static final String FORMATO_EXPIRYDATE = "yyyy-MM-dd-HH.mm.ss.SSS";

    String order = null;
    String urlPOST = null;
    String codigoComercio = null;
    String moneda = null;
    String terminal = null;
    String keyHash = null;
    String importe = null;
    String urlOK = null;
    String urlKO = null;
    String transactionType = null;
    String customerMobile = null;
    String customerMail = null;
    String productDescription = null;
    String expirydate = null;
    String identifier = null;
    String paymethods = null;

    public static RedSysData build() {
        return new RedSysData();
    }

    public final String getExpirydate() {
        return expirydate;
    }

    public final RedSysData setExpirydate(String expirydate) {
        this.expirydate = expirydate;
        return this;
    }

    public final RedSysData setTransactionType(String transactionType) {
        this.transactionType = transactionType;
        return this;
    }

    public final RedSysData setCustomerMobile(String customerMobile) {
        this.customerMobile = customerMobile;
        return this;
    }

    public final String getCustomerMobile() {
        return this.customerMobile;
    }

    public final RedSysData setCustomerMail(String customerMail) {
        this.customerMail = customerMail;
        return this;
    }

    public final String getCustomerMail() {
        return this.customerMail;
    }

    public final String getProductDescription() {
        return productDescription;
    }

    public final RedSysData setProductDescription(String productDescription) {
        this.productDescription = productDescription;
        return this;
    }

    public RedSysData setOrder(String order) {
        this.order = order;
        return this;
    }

    public RedSysData setUrlPOST(String urlPOST) {
        this.urlPOST = urlPOST;
        return this;
    }

    public RedSysData setCodigoComercio(String codigoComercio) {
        this.codigoComercio = codigoComercio;
        return this;
    }

    public RedSysData setMoneda(String moneda) {
        this.moneda = moneda;
        return this;
    }

    public RedSysData setTerminal(String terminal) {
        this.terminal = terminal;
        return this;
    }

    public RedSysData setKeyHash(String keyHash) {
        this.keyHash = keyHash;
        return this;
    }

    public RedSysData setImporte(String importe) {
        this.importe = importe;
        return this;
    }

    public RedSysData setUrlOK(String urlOK) {
        this.urlOK = urlOK;
        return this;
    }

    public RedSysData setUrlKO(String urlKO) {
        this.urlKO = urlKO;
        return this;
    }

    public RedSysData setIdentifier(String identifier) {
        this.identifier = identifier;
        return this;
    }

    public RedSysData setPaymethods(String paymethods) {
        this.paymethods = paymethods;
        return this;
    }

    public String get() {
        StringBuilder json = new StringBuilder();
        json.append("{");

        if (importe != null) {
            json.append("\"DS_MERCHANT_AMOUNT\":\"").append(importe).append("\", ");
        }

        if (moneda != null) {
            json.append("\"DS_MERCHANT_CURRENCY\":\"").append(moneda).append("\", ");
        }

        if (urlPOST != null) {
            json.append("\"DS_MERCHANT_MERCHANTURL\":\"").append(urlPOST).append("\", ");
        }

        if (identifier != null) {
            json.append("\"DS_MERCHANT_IDENTIFIER\":\"").append(identifier).append("\", ");
        }

        if (productDescription != null) {
            json.append("\"DS_MERCHANT_PRODUCTDESCRIPTION\":\"").append(UtilsEnum.instance.utf8ToIso88591(productDescription)).append("\", ");
        }

        if (customerMobile != null) {
            json.append("\"DS_MERCHANT_CUSTOMER_MOBILE\":\"").append(customerMobile).append("\", ");
        }

        if (customerMail != null) {
            json.append("\"DS_MERCHANT_CUSTOMER_MAIL\":\"").append(customerMail).append("\", ");
        }

        if (urlOK != null) {
            json.append("\"DS_MERCHANT_URLOK\":\"").append(urlOK).append("\", ");
        }

        if (urlKO != null) {
            json.append("\"DS_MERCHANT_URLKO\":\"").append(urlKO).append("\", ");
        }

        if (expirydate != null) {
            json.append("\"DS_MERCHANT_P2F_EXPIRYDATE\":\"").append(expirydate).append("\", ");
        }

        if (paymethods != null) {
            json.append("\"DS_MERCHANT_PAYMETHODS\":\"").append(paymethods).append("\", ");
        }

        json.append("\"DS_MERCHANT_TERMINAL\":\"").append(terminal).append("\", ");
        json.append("\"DS_MERCHANT_ORDER\":\"").append(order).append("\", ");
        json.append("\"DS_MERCHANT_MERCHANTCODE\":\"").append(codigoComercio).append("\", ");
        json.append("\"DS_MERCHANT_TRANSACTIONTYPE\":\"").append(transactionType).append("\"");

        json.append("}");

        return Base64.getEncoder().encodeToString(json.toString().getBytes());
    }

    public String signature() throws BusinessException {
        return signature(get());
    }

    public String signature(String jsonBase64) throws BusinessException {
        try {
            return ApiMacSha256.instance.createMerchantSignature(keyHash, order, jsonBase64);
        } catch (UnsupportedEncodingException | InvalidKeyException | NoSuchAlgorithmException | IllegalStateException | NoSuchPaddingException
                | InvalidAlgorithmParameterException | IllegalBlockSizeException | BadPaddingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}
