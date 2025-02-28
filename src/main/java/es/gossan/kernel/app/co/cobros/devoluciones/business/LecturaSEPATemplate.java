package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.io.ByteArrayInputStream;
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

public class LecturaSEPATemplate implements ILecturaDevolucionesTemplate {

    private static final Logger logger = LoggerFactory.getLogger(LecturaSEPATemplate.class);

    private List<WrapperDTO<String, String>> tokensNFactura = null;
    private IUtilsMessages utilsMessages;

    public LecturaSEPATemplate(List<WrapperDTO<String, String>> tokensNFactura, IUtilsMessages utilsMessages) {
        this.tokensNFactura = tokensNFactura;
        this.utilsMessages = utilsMessages;
    }

    @Override
    public List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException {
        try {
            return new LectorSEPAXMLBuilder()

                    .fechaDevolucion(dto.getFechaDevolucion())

                    .fileName(dto.getFileName())

                    .validateCodRemesa(Boolean.TRUE.equals(dto.getValidarCodigoRemesa()))

                    .validateRefereciaSEPA(Boolean.TRUE.equals(dto.getValidarReferenciaSEPA()))

                    .xmlStream(new ByteArrayInputStream(dto.getIs()))

                    .tokensNFactura(tokensNFactura)

                    .cuentaContable(dto.getCuentaContable())

                    .build()

                    .leerDevoluciones();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_LECTURA));
        }
    }
}
