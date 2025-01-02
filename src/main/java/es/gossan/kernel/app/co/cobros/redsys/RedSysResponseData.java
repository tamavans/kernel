package es.gossan.kernel.app.co.cobros.redsys;

import java.util.Map;
import java.util.Map.Entry;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class RedSysResponseData {

    private String order;
    private String response;
    private String signature;
    private String params;
    private String terminal;
    private String expiryDate;
    private String merchantIdentifier;
    private String transactionType;
    private String comercio;

    public static RedSysResponseData build() {
        return new RedSysResponseData();
    }

    public RedSysResponseData setSignature(String signature) {
        this.signature = signature;
        return this;
    }

    public RedSysResponseData setParams(String params) {
        this.params = params;
        try {
            String json = ApiMacSha256.instance.decodeMerchantParameters(params);
            Map<String, Object> map = new ObjectMapper().readValue(json, new TypeReference<Map<String, Object>>() {
            });

            order = response = null;
            for (Entry<String, Object> e : map.entrySet()) {
                if (e.getKey().equalsIgnoreCase("Ds_Order") || e.getKey().equalsIgnoreCase("DS_MERCHANT_ORDER")) {
                    order = (String) e.getValue();
                }
                if (e.getKey().equalsIgnoreCase("Ds_Response")) {
                    response = (String) e.getValue();
                }
                if (e.getKey().equalsIgnoreCase("Ds_Terminal")) {
                    terminal = (String) e.getValue();
                }
                if (e.getKey().equalsIgnoreCase("Ds_ExpiryDate")) {
                    expiryDate = (String) e.getValue();
                }
                if (e.getKey().equalsIgnoreCase("Ds_Merchant_Identifier")) {
                    merchantIdentifier = (String) e.getValue();
                }
                if (e.getKey().equalsIgnoreCase("Ds_TransactionType")) {
                    transactionType = (String) e.getValue();
                }
                if (e.getKey().equalsIgnoreCase("Ds_MerchantCode")) {
                    comercio = (String) e.getValue();
                }
            }
        } catch (Exception ex) {
            order = response = null;
        }
        return this;
    }

    public boolean isValid(String keyHash) {
        if (signature == null)
            return false;
        try {
            return signature.equals(ApiMacSha256.instance.createMerchantSignatureNotif(keyHash, order, params));
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean esOperacionAutorizada() {
        try {
            return Integer.parseInt(response) < 100;
        } catch (Exception ex) {
            return false;
        }
    }

    public String getOrder() {
        return order;
    }

    public String getTerminal() {
        return terminal;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getMerchantIdentifier() {
        return merchantIdentifier;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getComercio() {
        return comercio;
    }
}
