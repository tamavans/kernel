package es.gossan.kernel.sepa.adapters;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import jakarta.xml.bind.annotation.adapters.XmlAdapter;

public class DoubleSEPAAdapter extends XmlAdapter<String, Double> {

    private static final String FORMATTER = "#0.00";

    private DecimalFormat df = null;

    public DoubleSEPAAdapter() {
        DecimalFormatSymbols dfs = new DecimalFormatSymbols();
        dfs.setDecimalSeparator('.');
        dfs.setGroupingSeparator('\0');
        df = new DecimalFormat(FORMATTER, dfs);
    }

    @Override
    public Double unmarshal(String v) throws Exception {
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se a implementado esta funcionalidad");
    }

    @Override
    public String marshal(Double v) throws Exception {
        if (v == null)
            return "";
        return df.format(v);
    }

}
