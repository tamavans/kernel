package es.gossan.kernel.app.it.sage.business;

import java.util.List;
import java.util.Set;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.sage.dto.ImpagoDTO;

public interface ISageBusiness {

    /**
     * Realiza el alta de un cliente en SAGE.
     * 
     * @return El código del cliente en SAGE.
     */
    String alta(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException;

    void actualizar(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException;

    /**
     * Obtiene el código de cliente en SAGE consultando los atributos del cliente en Gossan.
     */
    String getIdCliente(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException;

    /**
     * Obtiene el número de contrato en SAGE consultando los atributos del cliente en Gossan.
     */
    String getNumeroContrato(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException;

    List<ImpagoDTO> obtenerImpagos() throws BusinessException;

    Set<String> obtenerImpagosNew() throws BusinessException;

    void actualizarImpagos(ImpagoDTO dto) throws BusinessException;

    int getStatusFactures(String factura) throws BusinessException;

    int pagarFactura(String factura) throws BusinessException;
}
