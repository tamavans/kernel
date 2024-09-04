package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import java.util.List;

import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaSimulacionBIBusiness extends IBasicBusiness<FacturaSimulacionBIDTO, FacturaSimulacionBIMapper> {

    Long facturasProcesadas(FacturaSimulacionBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws BusinessException;

    int borrarTodasSimulaciones() throws BusinessException;

    void crearFactura(FacturaSimulacionBIDTO dto) throws BusinessException, RuleException;

    void deleteCiclo(FacturaSimulacionBIDTO dto) throws BusinessException;

    FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionBIDTO dto) throws BusinessException;
}