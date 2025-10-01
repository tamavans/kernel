package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionCriteriaBIDTO;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.IBasicBusiness;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaSimulacionBIBusiness extends IBasicBusiness<FacturaSimulacionBIDTO, FacturaSimulacionCriteriaBIDTO> {

    Long facturasProcesadas(FacturaSimulacionCriteriaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws BusinessException;

    int borrarTodasSimulaciones() throws BusinessException;

    void crearFactura(FacturaSimulacionBIDTO dto) throws BusinessException, RuleException;

    void deleteCiclo(FacturaSimulacionCriteriaBIDTO dto) throws BusinessException;

    FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionCriteriaBIDTO dto) throws BusinessException;
}