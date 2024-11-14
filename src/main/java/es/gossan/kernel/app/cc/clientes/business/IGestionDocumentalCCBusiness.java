package es.gossan.kernel.app.cc.clientes.business;

import java.util.List;

import es.gossan.kernel.app.cc.clientes.mapper.GestionDocumentalCCMapper;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalMailDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IGestionDocumentalCCBusiness extends IBasicBusiness<GestionDocumentalCCDTO, GestionDocumentalCCMapper> {

    List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws BusinessException;

    void cambioCliente(GestionDocumentalCCDTO dto) throws BusinessException;

    void modificarEstado(GestionDocumentalCCDTO dto) throws BusinessException, ApiException;

    StreamDTO getFile(GestionDocumentalCCDTO dto);

    void sendFile(GestionDocumentalMailDTO mailRequest) throws RuleException, BusinessException, ApiException;

    List<GestionDocumentalCCDTO> obtenerDocumentosMigracion(GestionDocumentalCCDTO dto) throws BusinessException;

    boolean existsFile(GestionDocumentalCCDTO dto) throws BusinessException;

    byte[] getBytesFile(GestionDocumentalCCDTO dto);

    void cambiarAbonadoCliente(GestionDocumentalCCDTO gestionDoc) throws BusinessException;
}