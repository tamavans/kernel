package es.gossan.kernel.app.cc.clientes.business;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;

public interface IGestionDocumentalStrategy {

    byte[] readFile(GestionDocumentalCCDTO dto) throws BusinessException;

    void persistFile(GestionDocumentalCCDTO dto) throws BusinessException;

    void deleteFile(GestionDocumentalCCDTO dto) throws BusinessException;

    boolean exists(GestionDocumentalCCDTO dto) throws BusinessException;
}
