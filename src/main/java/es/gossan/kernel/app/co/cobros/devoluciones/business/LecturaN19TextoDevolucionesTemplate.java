package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.co.cobros.ContextoDevolucionDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@Deprecated
public class LecturaN19TextoDevolucionesTemplate implements ILecturaDevolucionesTemplate {

    private static final Logger logger = LoggerFactory.getLogger(LecturaSEPATemplate.class);
    private static final String LINEA_ACREEDOR_90 = "5190";
    private static final String LINEA_ACREEDOR_95 = "5195";
    private static final String LINEA_DEUDOR_90 = "5690";
    private static final String LINEA_DEUDOR_95 = "5695";

    @Override
    public List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException {
        String linea = null;
        List<DevolucionDTO> list = null;
        DevolucionDTO devolucion = null;

        BufferedReader in = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(dto.getIs()), Charset.forName("ASCII")));

        try {
            Date fechaDevolucion = dto.getFechaDevolucion();
            String concepto = null;
            list = new ArrayList<>();
            while ((linea = in.readLine()) != null) {
                if (!StringUtils.isBlank(linea)) {
                    if ((StringUtils.startsWith(linea, LINEA_ACREEDOR_90) || StringUtils.startsWith(linea, LINEA_ACREEDOR_95))
                            && fechaDevolucion == null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                        String sFecha = StringUtils.substring(linea, 16, 22);
                        logger.debug("sFecha: " + sFecha);
                        try {
                            if (!StringUtils.isBlank(sFecha)) {
                                fechaDevolucion = sdf.parse(sFecha);
                            }
                        } catch (ParseException e) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                        }
                    } else if (StringUtils.startsWith(linea, LINEA_DEUDOR_90) || StringUtils.startsWith(linea, LINEA_DEUDOR_95)) {
                        concepto = StringUtils.substring(linea, 114, 154);
                        devolucion = new DevolucionDTO(
                                // Nombre o razon social -- 40
                                StringUtils.trim(StringUtils.substring(linea, 28, 68)),
                                // Codigo de referencia interna -- 10
                                StringUtils.substring(linea, 104, 114),
                                // Concepto -- 40
                                StringUtils.substring(concepto, 13, StringUtils.indexOf(concepto, "FECHA")),
                                // motivo de la devolucion -- 1
                                StringUtils.substring(linea, 154, 155), new ContextoDevolucionDTO(dto.getFileName(), Boolean.FALSE, Boolean.FALSE),
                                fechaDevolucion, dto.getCuentaContable());
                        list.add(devolucion);
                    }
                }
            }
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        } finally {
            if (in != null)
                try {
                    in.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
        }
        return list;
    }
}