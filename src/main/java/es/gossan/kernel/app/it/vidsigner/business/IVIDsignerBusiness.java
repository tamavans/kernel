package es.gossan.kernel.app.it.vidsigner.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.it.vidsigner.client.model.DocumentInfoDTO;

public interface IVIDsignerBusiness extends Serializable {

    List<ItemDTO<String>> getDevicesList() throws BusinessException;

    void bioSign(StreamDTO streamContrato, String deviceName, Long codCliente) throws BusinessException, RuleException, ApiException;

    void bioSign(StreamDTO streamContrato, String deviceName, Long codCliente, Long codAbonado) throws BusinessException, RuleException, ApiException;

    void emailAndAmsSign(StreamDTO streamContrato, Long codCliente) throws BusinessException, RuleException, ApiException;

    void emailAndAmsSign(StreamDTO streamContrato, Long codCliente, Long codAbonado) throws BusinessException, RuleException, ApiException;

    void notification(DocumentInfoDTO documentInfo, String docGUI) throws BusinessException, RuleException, ApiException;

    boolean isActivo();

}
