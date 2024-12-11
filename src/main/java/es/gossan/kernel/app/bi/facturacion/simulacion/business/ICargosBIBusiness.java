package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.CargosBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ICargosBIBusiness extends IBasicBusiness<CargosBIDTO, CargosBIMapper> {

    void createAll(List<CargosBIDTO> newCargos) throws BusinessException, RuleException, ApiException;

    /**
     * Elimina los cargos causado por la baja del abonado.
     */
    void rehabilitarAbonadoCargos(CargosBIDTO dto) throws BusinessException;

    void cambiarAbonadoCliente(CargosBIDTO dto) throws BusinessException;
}
