package es.gossan.kernel.app.re.informes.business;

import java.awt.Image;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.FieldTypeParser;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.kernel.core.utils.IUtilsMessages;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.JRXlsExporter;
import net.sf.jasperreports.engine.export.JRXlsExporterParameter;

public class JasperReportsParser implements IReportingParser {

    private static final Logger logger = LoggerFactory.getLogger(JasperReportsParser.class);
    private static final String JASPER_MESSAGE = "es.gosbilling.jasper.";
    private InputStream istream;
    private IUtilsMessages utilsMessages;
    private SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);

    public JasperReportsParser(InputStream is, IUtilsMessages utilsMessages) {
        this.istream = is;
        this.utilsMessages = utilsMessages;
    }

    @Override
    public List<FieldItemDTO> parserData() throws ReportingException {
        List<FieldItemDTO> datos = null;
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        Document doc = null;
        FieldItemDTO item = null;

        try {
            if (istream.markSupported()) {
                istream.reset();
            }
            doc = dbf.newDocumentBuilder().parse(istream);

            datos = new ArrayList<>();

            NodeList elementos = doc.getDocumentElement().getElementsByTagName("parameter");
            Node node = null;
            Node label = null;
            DecimalFormat decimalFormat = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);

            if (elementos != null && elementos.getLength() > 0) {
                for (int i = 0, max = elementos.getLength(); i < max; i++) {
                    item = new FieldItemDTO();
                    node = elementos.item(i);

                    Class<?> jrxmlClass = Class.forName(node.getAttributes().getNamedItem("class").getNodeValue());

                    item.setClase(jrxmlClass);
                    item.setId(node.getAttributes().getNamedItem("name").getNodeValue());
                    item.setName(item.getId());

                    // Si el parámetro es el correspondiente a los dominios saltamos al siguiente parámetro
                    if (StringUtils.equalsIgnoreCase(ReportingBusiness.PARAMETRO_DOMINIO, item.getName())) {
                        continue;
                    }

                    label = node.getAttributes().getNamedItem("label");
                    if (label != null && !StringUtils.isBlank(label.getNodeValue())) {
                        item.setLabel(label.getNodeValue());
                    } else {
                        try {
                            item.setLabel(utilsMessages.getMessage(JASPER_MESSAGE + item.getId().toLowerCase()));
                        } catch (Exception ex) {
                            logger.debug(ex.getMessage(), ex);
                            item.setLabel(item.getId());
                        }
                    }

                    item.setSubreport(StringUtils.startsWith(item.getName(), "SUB_REPORT"));

                    // Recorro los hijos, aquí están las entradas:
                    // - parameterDescription
                    // - defaultValueExpression
                    if (node.getChildNodes() != null) {
                        for (int index = 0; index < node.getChildNodes().getLength(); index++) {
                            if (node.getChildNodes().item(index).getNodeName().equalsIgnoreCase("defaultValueExpression")) {
                                if (node.getChildNodes().item(index).getChildNodes().item(0) != null) {
                                    item.setValue(StringUtils.trim(
                                            StringUtils.replace(node.getChildNodes().item(index).getChildNodes().item(0).getNodeValue(), "\"", "")));
                                }
                            } else if (node.getChildNodes().item(index).getNodeName().equalsIgnoreCase("parameterDescription")
                                    && node.getChildNodes().item(index).getChildNodes().item(0) != null) {
                                try {
                                    ObjectMapper mapper = new ObjectMapper();
                                    JasperReportsParameterDescription parameterDescription = mapper.readValue(
                                            StringUtils.trim(node.getChildNodes().item(index).getChildNodes().item(0).getNodeValue()),
                                            JasperReportsParameterDescription.class);

                                    // Nombre del parámetro
                                    if (parameterDescription.getLabel() != null) {
                                        item.setLabel(parameterDescription.getLabel());
                                    }

                                    // Si es obligatorio o no
                                    if (parameterDescription.getRequired() != null) {
                                        item.setRequired(parameterDescription.getRequired());
                                    }

                                    // Tipo del parámetro
                                    if (parameterDescription.getType() != null && parameterDescription.getType().equalsIgnoreCase("COMBO")) {
                                        item.setMode(FieldTypeParser.COMBO.ordinal());

                                        if (parameterDescription.getValueInitial() != null) {
                                            List<ItemDTO<Object>> listItemCombo = null;
                                            listItemCombo = new ArrayList<>();

                                            for (int indexItem = 0; indexItem < parameterDescription.getValueInitial().length; indexItem++) {
                                                listItemCombo.add(new ItemDTO<>(parameterDescription.getValueInitial()[indexItem].getValue(),
                                                        parameterDescription.getValueInitial()[indexItem].getLabel()));
                                            }

                                            item.setList(listItemCombo);
                                        }
                                    }

                                } catch (com.fasterxml.jackson.databind.JsonMappingException ex) {

                                } catch (com.fasterxml.jackson.core.JsonParseException ex) {
                                    //
                                    // parameterDescription no contiene un JSON
                                    //
                                    // En los subreport desde el principio se establecido el nombre del .jrxml en la propiedad
                                    // "parameterDescription". Antes no se diferencia si era "defaultValueExpression" o "parameterDescription" por
                                    // lo que la primera que encontrara se consideraba el value.
                                    if (item.isSubreport()) {
                                        item.setValue(StringUtils.trim(StringUtils
                                                .replace(node.getChildNodes().item(index).getChildNodes().item(0).getNodeValue(), "\"", "")));
                                    }
                                }
                            }

                        }
                    }

                    if (item.getMode() == 0) {
                        // Dado el tipo de clase establecemos el modo
                        if (jrxmlClass == String.class) {

                            item.setMode(FieldTypeParser.TEXTO.ordinal());

                        } else if (jrxmlClass == BigDecimal.class || jrxmlClass == Double.class || jrxmlClass == Float.class) {

                            item.setMode(FieldTypeParser.DECIMAL.ordinal());

                            if (!StringUtils.isBlank(item.getValue())) {
                                item.setValue(decimalFormat.format(new BigDecimal(item.getValue().replace(" ", "").replace("newBigDecimal(", "")
                                        .replace(")", "").replace("d", "").replace("f", ""))));
                            }

                        } else if (jrxmlClass == Long.class || jrxmlClass == Integer.class) {

                            item.setMode(FieldTypeParser.ENTERO.ordinal());

                            if (!StringUtils.isBlank(item.getValue())) {
                                item.setValue(item.getValue().replace(" ", "").replace("l", ""));
                            }

                        } else if (jrxmlClass == Boolean.class) {

                            item.setMode(FieldTypeParser.BOOL.ordinal());

                            if (!StringUtils.isBlank(item.getValue())) {
                                if ("true".equalsIgnoreCase(item.getValue())) {
                                    item.setValue("1");
                                } else {
                                    item.setValue("0");
                                }
                            }

                        } else if (jrxmlClass == Date.class) {

                            item.setMode(FieldTypeParser.FECHA.ordinal());

                            try {
                                if (!StringUtils.isBlank(item.getValue())) {
                                    if (StringUtils.equalsIgnoreCase("newDate()", item.getValue().replace(" ", ""))) {
                                        item.setDvalue(new Date());
                                    } else {
                                        item.setDvalue(sdf.parse(item.getValue()));
                                    }
                                }
                            } catch (Exception ex) {
                                item.setDvalue(null);
                            }

                        } else if (jrxmlClass == InputStream.class) {
                            item.setMode(-1); // para que no se renderice ne pantalla
                        }

                        // Casos para los que vamos a utilizar un COMBO
                        if (StringUtils.indexOfIgnoreCase(item.getName(), "CODPERIODO") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_PERIODO") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_FORMAPAGO") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_GRP_IMPRESION") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_CAT_CLIENTE") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_CAJA") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_LOCALIDAD") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_PROVINCIA") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_TECNOLOGIA") > -1
                                || StringUtils.indexOfIgnoreCase(item.getName(), "COD_PLAN_TARIFARIO") > -1) {
                            item.setMode(FieldTypeParser.COMBO.ordinal());
                        }
                    }

                    datos.add(item);
                }
            }
        } catch (Exception ex) {
            throw new ReportingException(ex.getMessage(), ex);
        }

        return datos;
    }

    @Override
    public byte[] generar(Connection conn, TipoReportingEnum tipo, List<FieldItemDTO> params) throws ReportingException {
        byte[] isOut = null;
        Map<String, Object> parametros = new HashMap<>();

        try {
            if (istream.markSupported()) {
                istream.reset();
            }
        } catch (Exception e) {
            throw new ReportingException(e.getMessage(), e);
        }

        try {
            if (params != null && !params.isEmpty()) {

                for (FieldItemDTO item : params) {

                    if (item.getClase() == Date.class) {

                        if (!StringUtils.isBlank(item.getValue())) {
                            parametros.put(item.getName(), item.getDvalue());
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else if (item.getClase() == Integer.class) {

                        if (!StringUtils.isBlank(item.getValue())) {
                            parametros.put(item.getName(), Integer.parseInt(item.getValue()));
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else if (item.getClase() == Long.class) {

                        if (!StringUtils.isBlank(item.getValue())) {
                            parametros.put(item.getName(), Long.parseLong(item.getValue()));
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else if (item.getClase() == BigDecimal.class) {

                        if (!StringUtils.isBlank(item.getValue())) {
                            parametros.put(item.getName(), new BigDecimal(item.getValue().replace(",", ".")));
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else if (item.getClase() == Double.class) {

                        if (!StringUtils.isBlank(item.getValue())) {
                            parametros.put(item.getName(), Double.parseDouble(item.getValue().replace(",", ".")));
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else if (item.getClase() == Float.class) {

                        if (!StringUtils.isBlank(item.getValue())) {
                            parametros.put(item.getName(), Float.parseFloat(item.getValue().replace(",", ".")));
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else if (item.getClase() == Boolean.class) {

                        if (!StringUtils.isBlank(item.getValue())) {
                            parametros.put(item.getName(),
                                    "1".equalsIgnoreCase(item.getValue()) || "s".equalsIgnoreCase(item.getValue())
                                            || "si".equalsIgnoreCase(item.getValue()) || "y".equalsIgnoreCase(item.getValue())
                                            || "yes".equalsIgnoreCase(item.getValue()) || "true".equalsIgnoreCase(item.getValue())
                                            || "t".equalsIgnoreCase(item.getValue()));
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else if (item.getClase() == Image.class) {

                        if (item.getIs() != null) {
                            try {
                                parametros.put(item.getName(), ImageIO.read(item.getIs()));
                            } catch (IOException e) {
                                parametros.put(item.getName(), null);
                                logger.error(e.getMessage());
                            }
                        } else {
                            parametros.put(item.getName(), null);
                        }

                    } else {

                        if (item.isSubreport()) {

                            logger.info("## " + item.getName() + ": " + item.getValue() + " objeto: " + (item.getIs() != null ? "bytes[]" : "null"));

                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            JasperCompileManager.compileReportToStream(item.getIs(), baos);

                            parametros.put(item.getName(), new ByteArrayInputStream(baos.toByteArray()));
                            item.setIs(null);

                        } else {
                            if (item.getClase() == InputStream.class) {
                                parametros.put(item.getName(), item.getIs());
                            } else {
                                if (!StringUtils.isBlank(item.getValue())) {
                                    parametros.put(item.getName(), item.getValue());
                                } else {
                                    parametros.put(item.getName(), null);
                                }
                            }

                        }
                    }
                }
            }

            JasperReport report = JasperCompileManager.compileReport(istream);
            JasperPrint print = JasperFillManager.fillReport(report, parametros, conn);

            System.gc();

            // Exporta el informe a PDF
            isOut = null;
            ByteArrayOutputStream baos = null;
            switch (tipo) {
                case PDF:
                    isOut = JasperExportManager.exportReportToPdf(print);
                    break;
                case EXCEL:
                    JRXlsExporter exporterXLS = new JRXlsExporter();
                    baos = new ByteArrayOutputStream();
                    exporterXLS.setParameter(JRXlsExporterParameter.JASPER_PRINT, print);
                    exporterXLS.setParameter(JRXlsExporterParameter.OUTPUT_STREAM, baos);
                    exporterXLS.setParameter(JRXlsExporterParameter.IS_ONE_PAGE_PER_SHEET, Boolean.FALSE);
                    exporterXLS.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND, Boolean.FALSE);
                    exporterXLS.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS, Boolean.TRUE);
                    exporterXLS.exportReport();
                    if (baos != null) {
                        isOut = baos.toByteArray();
                    }
                    break;

                case CSV:
                    JRCsvExporter exporterCSV = new JRCsvExporter();
                    baos = new ByteArrayOutputStream();
                    exporterCSV.setParameter(JRXlsExporterParameter.JASPER_PRINT, print);
                    exporterCSV.setParameter(JRXlsExporterParameter.OUTPUT_STREAM, baos);
                    exporterCSV.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_COLUMNS, true);
                    exporterCSV.setParameter(JRXlsExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS, true);
                    exporterCSV.setParameter(JRXlsExporterParameter.IS_WHITE_PAGE_BACKGROUND, true);
                    exporterCSV.exportReport();

                    if (baos != null) {
                        isOut = baos.toByteArray();
                    }
                    break;
                default:
                    throw new ReportingException("Tipo no valdio", new Exception("Tipo no especificado"));
            }

        } catch (JRException e) {
            throw new ReportingException(e.getMessage(), e);
        }
        return isOut;
    }

    @Override
    public List<FieldItemDTO> parserControl() throws ReportingException {
        return Collections.emptyList();
    }

    @Override
    public String parserQuery() throws ReportingException {
        return null;
    }

    private static class JasperReportsParameterDescriptionInitialValue {

        private Integer value = null;
        private String label = null;

        public final Integer getValue() {
            return value;
        }

        public final String getLabel() {
            return label;
        }

        public final void setValue(Integer value) {
            this.value = value;
        }

        public final void setLabel(String label) {
            this.label = label;
        }
    }

    private static class JasperReportsParameterDescription {

        private String label = null;
        private Boolean required = true;
        private String type = null;
        private JasperReportsParameterDescriptionInitialValue[] valueInitial = null;

        public final String getLabel() {
            return label;
        }

        public final Boolean getRequired() {
            return required;
        }

        public final String getType() {
            return type;
        }

        public final JasperReportsParameterDescriptionInitialValue[] getValueInitial() {
            return valueInitial;
        }

        public final void setLabel(String label) {
            this.label = label;
        }

        public final void setRequired(Boolean required) {
            this.required = required;
        }

        public final void setType(String type) {
            this.type = type;
        }

        public final void setValueInitial(JasperReportsParameterDescriptionInitialValue[] valueInitial) {
            this.valueInitial = valueInitial;
        }
    }
}
