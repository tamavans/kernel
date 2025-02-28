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
public class LecturaSEPATextoTemplate implements ILecturaDevolucionesTemplate {

    private static final Logger logger = LoggerFactory.getLogger(LecturaSEPATextoTemplate.class);

    private static final String LINEA_ACREEDOR_RECHAZO = "12";
    private static final String LINEA_DEUDOR_RECHAZO = "13";

    private static final String LINEA_ACREEDOR_DEVOLUCION = "22";
    private static final String LINEA_DEUDOR_DEVOLUCION = "23";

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
                    if ((StringUtils.startsWith(linea, LINEA_ACREEDOR_DEVOLUCION) || StringUtils.startsWith(linea, LINEA_ACREEDOR_RECHAZO))
                            && fechaDevolucion == null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                        String sFecha = StringUtils.substring(linea, 45, 53);
                        logger.debug("sFecha: " + sFecha);
                        try {
                            if (!StringUtils.isBlank(sFecha)) {
                                fechaDevolucion = sdf.parse(sFecha);
                            }
                        } catch (ParseException e) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                        }
                    } else if (StringUtils.startsWith(linea, LINEA_DEUDOR_RECHAZO) || StringUtils.startsWith(linea, LINEA_DEUDOR_DEVOLUCION)) {
                        concepto = StringUtils.trim(StringUtils.substring(linea, 441, 581));
                        devolucion = new DevolucionDTO(
                                // Nombre o razon social -- 40
                                StringUtils.trim(StringUtils.substring(linea, 118, 188)),
                                // Codigo de referencia interna -- 10
                                StringUtils.trim(StringUtils.substring(linea, 10, 45)),
                                // Concepto -- 40
                                StringUtils.substring(concepto, 13, StringUtils.indexOf(concepto, "FECHA")),
                                // motivo de la devolucion -- 1
                                StringUtils.trim(StringUtils.substring(linea, 581, 585)),
                                new ContextoDevolucionDTO(dto.getFileName(), Boolean.FALSE, Boolean.FALSE), fechaDevolucion, dto.getCuentaContable());
                        devolucion.setIban(StringUtils.trim(StringUtils.substring(linea, 403, 427)));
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
