package es.gossan.kernel.app.cc.abonados.business;

import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoArticuloCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IAbonadoArticuloCCBusiness extends IBasicBusiness<AbonadoArticuloCCDTO, AbonadoArticuloCCMapper> {

    void actualizarProcesoEnvio(AbonadoArticuloCCDTO abonado) throws BusinessException, ApiException;

    List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws BusinessException, ApiException;

    List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws BusinessException, ApiException;
}
