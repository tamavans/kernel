package es.gossan.kernel.app.bi.facturacion.exportar.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.aeat.AEATSIIResponse;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.core.WrapperDTO;

public interface IAEATSIIBusiness {

    List<WrapperDTO<String, String>> obtenerPeriodos();

    List<WrapperDTO<String, String>> obtenerTiposComunicacion();

    List<SIILogManualPRDTO> generarXMLSii(Integer ejercicio, String periodo, String numFactura, Long numSerie, String fileName)
            throws BusinessException, RuleException, ApiException;

    List<String> procesarRespuestaXMLSii(String nombreFichero, byte[] responseByte) throws BusinessException, ApiException;

    AEATSIIResponse send(SIILogManualPRDTO file, String passwdCert) throws BusinessException, RuleException, ApiException;
}
