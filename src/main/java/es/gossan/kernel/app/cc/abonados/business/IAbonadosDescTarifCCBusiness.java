package es.gossan.kernel.app.cc.abonados.business;

import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IAbonadosDescTarifCCBusiness extends IBasicBusiness<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper> {
    List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException;

    List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException;
}
