package es.gossan.kernel.app.bi.facturacion.business;

import java.util.Date;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.GenPeriodoDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.PeriodosBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPeriodosBIBusiness extends IBasicBusiness<PeriodosBIDTO, PeriodosBIMapper> {

    Long findPeriodoCliente(PeriodosBIDTO dto) throws BusinessException;

    /**
     * Buscamos el primer periodo no facturado, para que se le facture inmediatamente
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    PeriodosBIDTO obtenerPrimerPeriodoNoFacturado(PeriodosBIDTO dto) throws BusinessException;

    /**
     * obtener la fecha máxima del periodo dado el codigo del ciclo.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    Date obtenerFechaMaximaPeriodo(PeriodosBIDTO dto) throws BusinessException;

    void generarPeriodos(GenPeriodoDTO dto) throws BusinessException, RuleException;

    /**
     * Obtener periodo para la operacoin de alta periodo
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    PeriodosBIDTO obtenerPeriodoAlarma(PeriodosBIDTO dto) throws BusinessException;

    /**
     * Listado de periodos en ra. ver dao.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<PeriodosBIDTO> obtenerPeriodosEnRAPorClientes(PeriodosBIDTO dto) throws BusinessException;

    List<PeriodosBIDTO> obtenerPeriodosPendienteCliente(PeriodosBIDTO dto) throws BusinessException;

    PeriodosBIDTO obtenerSiguientePeriodoCliente(PeriodosBIDTO dto) throws BusinessException;

    PeriodosBIDTO obtenerSiguientePeriodoAFacturarCliente(PeriodosBIDTO dto) throws BusinessException;

    List<PeriodosBIDTO> obtenerPeriodoFechaCliente(PeriodosBIDTO dto) throws BusinessException;

    List<PeriodosBIDTO> obtenerPeriodosClienteFecDesde(PeriodosBIDTO dto) throws BusinessException;

    List<PeriodosBIDTO> obtenerPeriodoActualCiclo(PeriodosBIDTO dto) throws BusinessException;

    List<PeriodosBIDTO> obtenerPeriodoActual(PeriodosBIDTO dto) throws BusinessException;

    List<Long> obtenerPeriodosFecha(PeriodosBIDTO dto) throws BusinessException;

    List<Long> obtenerPeriodosRangoFechas(PeriodosBIDTO dto) throws BusinessException;

    List<PeriodosBIDTO> obtenerPeriodoMes(PeriodosBIDTO dto) throws BusinessException;

    Date fechaLimiteMostrarPeriodosCombo() throws BusinessException;
}