package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.AbonadosServicioBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IAbonadosServicioBIBusiness extends IBasicBusiness<AbonadosServicioBIDTO, AbonadosServicioBIMapper> {

    List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws BusinessException;

    void altaSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void modificarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws BusinessException;

    void rehaiblitarProrrateo(AbonadosServicioBIDTO dto) throws BusinessException;

    void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws BusinessException;

    AbonadosServicioBIDTO findCCMatch(AbonadosServicioBIDTO dto) throws BusinessException;

    void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws BusinessException;

    void cerrarSuspension(AbonadosServicioBIDTO dto) throws BusinessException;

    Boolean existeServicioYNoBaja(AbonadosServicioBIDTO dto) throws BusinessException;
}
