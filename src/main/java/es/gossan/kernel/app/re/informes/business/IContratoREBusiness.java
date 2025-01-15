package es.gossan.kernel.app.re.informes.business;

import java.io.Serializable;

import es.gossan.common.dto.app.re.informes.ContratoREDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IContratoREBusiness extends Serializable {

    void init();

    StreamDTO imprimeContrato(ContratoREDTO dto) throws RuleException, BusinessException, ApiException;

    public StreamDTO firmarContratoDisco(byte[] content, String contentType, String fileName, ContratoREDTO contrato)
            throws BusinessException, RuleException, ApiException;
}
