package es.gossan.kernel.app.re.informes.business;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.utils.IUtilsMessages;

public enum ReportingParserFacade {
    instance;

    private static final String JASPER_ROOT = "jasperReport";

    public IReportingParser getParser(final InputStream is, IUtilsMessages utilsMessages) throws BusinessException {
        if (isJasper(is)) {
            return new JasperReportsParser(is, utilsMessages);
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El informe no es un JasperReport.");
        }
    }

    public IReportingParser getParser(final File file, IUtilsMessages utilsMessages) throws BusinessException {
        try (InputStream is = new FileInputStream(file)) {
            if (isJasper(is)) {
                return new JasperReportsParser(is, utilsMessages);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El informe no es un JasperReport.");
            }
        } catch (IOException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private boolean isJasper(final InputStream is) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            // XML parsers should not be vulnerable to XXE attacks
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder db = dbf.newDocumentBuilder();
            if (is.markSupported()) {
                is.reset();
            }
            Document doc = db.parse(is);
            return StringUtils.equalsIgnoreCase(doc.getDocumentElement().getNodeName(), JASPER_ROOT);
        } catch (Exception e) {
            return false;
        }
    }
}
