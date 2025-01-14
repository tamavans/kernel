package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.AbonadosBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAbonadosBIBusiness extends IBasicBusiness<AbonadosBIDTO, AbonadosBIMapper> {

    void modificarFacturaInmediata(AbonadosBIDTO dto) throws BusinessException, RuleException;

    void cambiarAbonadoCliente(AbonadosBIDTO dto) throws BusinessException;

    void baja(AbonadosBIDTO dto) throws BusinessException;

    void rehabilitar(AbonadosBIDTO dto) throws BusinessException;

    void anularBaja(AbonadosBIDTO dto) throws BusinessException;

    void desinstalar(AbonadosBIDTO dto) throws BusinessException, RuleException;
}
