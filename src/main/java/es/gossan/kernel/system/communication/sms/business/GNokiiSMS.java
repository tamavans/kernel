package es.gossan.kernel.system.communication.sms.business;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class GNokiiSMS implements IProveedorSMS {

    private static final Logger logger = LoggerFactory.getLogger(GNokiiSMS.class);
    private static final String INSERT_SMS = "INSERT INTO outbox (number, text) VALUES (?, ?)";

    private String queryString = "";

    public GNokiiSMS(String queryString) {
        this.queryString = queryString;
    }

    @Override
    public List<String> consultaCreditos() throws BusinessException {
        return Arrays.asList("");
    }

    @Override
    public void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException {
        if (!StringUtils.isBlank(queryString)) {
            Connection con = null;
            PreparedStatement pst = null;
            try {
                Class.forName("com.mysql.jdbc.Driver");
                con = DriverManager.getConnection(queryString);
                if (con != null) {
                    pst = con.prepareStatement(INSERT_SMS);
                    pst.setString(1, destinatario);
                    pst.setString(2, mensaje);
                    if (pst.executeUpdate() <= 0) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No insert!");
                    } else {
                        logger.info("##### Envio (" + destinatario + "): >> ok");
                    }
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Conexión nula!!!!");
                }
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            } finally {
                try {
                    if (pst != null && !pst.isClosed()) {
                        pst.close();
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                } finally {
                    try {
                        if (con != null && !con.isClosed()) {
                            con.close();
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }
    }
}
