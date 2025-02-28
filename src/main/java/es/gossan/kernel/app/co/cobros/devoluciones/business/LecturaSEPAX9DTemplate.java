package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.kernel.app.co.cobros.devoluciones.business.LectorSEPAXML.LectorSEPAXMLBuilder;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

public class LecturaSEPAX9DTemplate implements ILecturaDevolucionesTemplate {

    private static final Logger logger = LoggerFactory.getLogger(LecturaSEPAX9DTemplate.class);

    private static final byte[] token = "<?xml".getBytes();

    private List<WrapperDTO<String, String>> tokensNFactura = null;
    private IUtilsMessages utilsMessages;

    private final byte[] lastBytes = new byte[token.length];

    public LecturaSEPAX9DTemplate(List<WrapperDTO<String, String>> tokensNFactura, IUtilsMessages utilsMessages) {
        this.tokensNFactura = tokensNFactura;
        this.utilsMessages = utilsMessages;
    }

    @Override
    public List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException {
        List<DevolucionDTO> devoluciones = new ArrayList<>();
        List<InputStream> xmlStreams = new ArrayList<>();

        try {
            ByteArrayOutputStream baos = null;
            int read = 0;
            while ((read = new ByteArrayInputStream(dto.getIs()).read()) != -1) {
                addLastBytes((byte) read);
                if (isLastByteEqualToken()) {
                    if (baos != null) {
                        xmlStreams.add(getStreamForBAOS(baos, token.length - 1));
                    }
                    baos = new ByteArrayOutputStream();
                    baos.write(token);
                } else {
                    if (baos != null)
                        baos.write(read);
                }
            }

            if (baos != null) {
                xmlStreams.add(getStreamForBAOS(baos, 0));
            }

            if (!xmlStreams.isEmpty()) {
                for (InputStream xmlFile : xmlStreams)
                    devoluciones.addAll(new LectorSEPAXMLBuilder()

                            .fechaDevolucion(dto.getFechaDevolucion())

                            .fileName(dto.getFileName())

                            .xmlStream(xmlFile)

                            .tokensNFactura(tokensNFactura)

                            .validateCodRemesa(Boolean.TRUE.equals(dto.getValidarCodigoRemesa()))

                            .validateRefereciaSEPA(Boolean.TRUE.equals(dto.getValidarReferenciaSEPA()))

                            .cuentaContable(dto.getCuentaContable())

                            .build()

                            .leerDevoluciones());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_LECTURA));
        }
        return devoluciones;
    }

    private void addLastBytes(byte b) {
        for (int i = 0, max = lastBytes.length - 1; i < max; i++) {
            lastBytes[i] = lastBytes[i + 1];
        }
        lastBytes[lastBytes.length - 1] = b;
    }

    private boolean isLastByteEqualToken() {
        return Arrays.equals(token, lastBytes);
    }

    private InputStream getStreamForBAOS(ByteArrayOutputStream baos, int overflow) {
        byte[] xmlByte = baos.toByteArray();
        return new ByteArrayInputStream(xmlByte, 0, xmlByte.length - overflow);
    }
}
