package es.gossan.kernel.app.bi.facturacion.business;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.GenPeriodoDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TiposCicloEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.mapper.PeriodosBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PeriodosBIBusiness extends AdapterBasicBusiness<PeriodosBIDTO, PeriodosBIMapper> implements IPeriodosBIBusiness {

    private static final long serialVersionUID = -7872514684271916932L;

    private static final String CICLO = "ciclo";

    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public Long findPeriodoCliente(PeriodosBIDTO dto) throws BusinessException {
        Long codPeriodo = null;
        try {
            codPeriodo = this.getDao().findPeriodoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return codPeriodo;
    }

    @Override
    public PeriodosBIDTO obtenerPrimerPeriodoNoFacturado(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            Long id = getDao().obtenerPrimerPeriodoNoFacturado(dto);
            return new PeriodosBIDTO(id);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Date obtenerFechaMaximaPeriodo(PeriodosBIDTO dto) throws BusinessException {
        Date date = null;
        if (dto == null || dto.getCodCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Falta parámetros");
        }
        try {
            date = getDao().obtenerFechaMaximaPeriodo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return date;
    }

    private Long generarCodPeriodo(Long codCiclo, Date fecha) {
        // codigo de ciclo, seguido del mes 01-12, años
        String id = String.valueOf(codCiclo);
        SimpleDateFormat sdf = new SimpleDateFormat("MMyy");
        id += sdf.format(fecha);
        return Long.parseLong(id);
    }

    @Override
    public void generarPeriodos(GenPeriodoDTO dto) throws BusinessException, RuleException {
        if (dto == null || dto.getCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        PeriodosBIDTO periodo = null;
        GregorianCalendar gc = new GregorianCalendar();
        TiposCicloEnum tipoCiclo = TiposCicloEnum.inverse(dto.getCiclo().getPeriodicidad());

        int operador = 0;
        int cantidad = 1;
        switch (tipoCiclo) {
            case SEMANAL:
                operador = Calendar.DAY_OF_YEAR;
                cantidad = 7;
                break;
            case QUINCENAL:
                operador = Calendar.DAY_OF_YEAR;
                cantidad = 15;
                break;
            case MENSUAL:
                operador = Calendar.MONTH;
                cantidad = 1;
                break;
            case BIMESTRAL:
                operador = Calendar.MONTH;
                cantidad = 2;
                break;
            case TRIMESTRAL:
                operador = Calendar.MONTH;
                cantidad = 3;
                break;
            case SEMESTRAL:
                operador = Calendar.MONTH;
                cantidad = 6;
                break;
            case ANUAL:
                operador = Calendar.YEAR;
                cantidad = 1;
                break;
        }

        Date fechaDesde = UtilsEnum.instance.limpiarFecha(dto.getFechaDesde());
        Date fechaDesdeFacturacion = UtilsEnum.instance.limpiarFecha(dto.getFechaDesdeFacturacion());
        Date fechaDesdeMovil = UtilsEnum.instance.limpiarFecha(dto.getFechaDesdeMovil());
        Date fechaDesdeTrafico = UtilsEnum.instance.limpiarFecha(dto.getFechaDesdeTrafico());

        if (dto.isLimite()) { // por fecha

            while (UtilsEnum.instance.compararFechas(fechaDesde, dto.getFechaHasta()) < 0) {
                periodo = new PeriodosBIDTO();
                periodo.setCodCiclo(dto.getCiclo().getId());
                periodo.setId(this.generarCodPeriodo(dto.getCiclo().getId(), fechaDesde));
                periodo.setIndMostrar(1);

                gc.setTime(fechaDesdeFacturacion);
                gc.set(Calendar.HOUR_OF_DAY, 0);
                gc.set(Calendar.MINUTE, 0);
                gc.set(Calendar.SECOND, 0);
                gc.add(Calendar.DAY_OF_YEAR, dto.getDiasVencimiento());
                periodo.setFecVencimiento(gc.getTime());

                // Fecha periodo
                periodo.setFecDesde(fechaDesde);

                gc.setTime(fechaDesde);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHasta(gc.getTime());

                // Fecha facturación
                periodo.setFecDesdeFact(fechaDesdeFacturacion);

                gc.setTime(fechaDesdeFacturacion);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaFact(gc.getTime());

                // Fecha móvil
                periodo.setFecDesdeMovil(fechaDesdeMovil);

                gc.setTime(fechaDesdeMovil);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaMovil(gc.getTime());

                // Fecha tráfico
                periodo.setFecDesdeTrafico(fechaDesdeTrafico);

                gc.setTime(fechaDesdeTrafico);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaTrafico(gc.getTime());

                try {
                    super.doCreate(periodo);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }

                gc.setTime(periodo.getFecHasta());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesde = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaFact());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesdeFacturacion = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaMovil());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesdeMovil = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaTrafico());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesdeTrafico = UtilsEnum.instance.limpiarFecha(gc.getTime());
            }
        } else { // por intervalos

            for (int i = 0, max = dto.getIntervalos().intValue(); i < max; i++) {
                periodo = new PeriodosBIDTO();
                periodo.setCodCiclo(dto.getCiclo().getId());
                periodo.setId(this.generarCodPeriodo(dto.getCiclo().getId(), fechaDesde));
                periodo.setIndMostrar(1);

                gc.setTime(fechaDesdeFacturacion);
                gc.set(Calendar.HOUR_OF_DAY, 0);
                gc.set(Calendar.MINUTE, 0);
                gc.set(Calendar.SECOND, 0);
                gc.add(Calendar.DAY_OF_YEAR, dto.getDiasVencimiento());
                periodo.setFecVencimiento(gc.getTime());

                // Fecha periodo
                periodo.setFecDesde(fechaDesde);

                gc.setTime(fechaDesde);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHasta(gc.getTime());

                // Fecha facturación
                periodo.setFecDesdeFact(fechaDesdeFacturacion);

                gc.setTime(fechaDesdeFacturacion);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaFact(gc.getTime());

                // Fecha móvil
                periodo.setFecDesdeMovil(fechaDesdeMovil);

                gc.setTime(fechaDesdeMovil);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaMovil(gc.getTime());

                // Fecha tráfico
                periodo.setFecDesdeTrafico(fechaDesdeTrafico);

                gc.setTime(fechaDesdeTrafico);
                gc.add(operador, cantidad);
                gc.set(Calendar.HOUR_OF_DAY, 23);
                gc.set(Calendar.MINUTE, 59);
                gc.set(Calendar.SECOND, 59);

                if (operador != Calendar.DAY_OF_YEAR) {
                    // evita generar periodos del 1/1/2000 al 1/2/2000; en su lugar sería 1/1/2000 al 31/01/2000
                    gc.add(Calendar.DAY_OF_YEAR, -1);
                }

                periodo.setFecHastaTrafico(gc.getTime());

                try {
                    super.doCreate(periodo);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }

                gc.setTime(periodo.getFecHasta());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesde = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaFact());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesdeFacturacion = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaMovil());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesdeMovil = UtilsEnum.instance.limpiarFecha(gc.getTime());

                gc.setTime(periodo.getFecHastaTrafico());
                gc.add(Calendar.DAY_OF_YEAR, 1);
                fechaDesdeTrafico = UtilsEnum.instance.limpiarFecha(gc.getTime());
            }
        }
    }

    @Override
    public PeriodosBIDTO obtenerPeriodoAlarma(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerPeriodoAlarma(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<PeriodosBIDTO> obtenerPeriodosEnRAPorClientes(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerPeriodosEnRAPorClientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<PeriodosBIDTO> obtenerPeriodosPendienteCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerPeriodosPendienteCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public PeriodosBIDTO obtenerSiguientePeriodoCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerSiguientePeriodoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public PeriodosBIDTO obtenerSiguientePeriodoAFacturarCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerSiguientePeriodoAFacturarCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<PeriodosBIDTO> obtenerPeriodosClienteFecDesde(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCiclo() == null || dto.getCodCliente() == null || dto.getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parmetros: cliente, ciclo, fecdesde");
        }
        try {
            return getDao().obtenerPeriodosClienteFecDesde(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<PeriodosBIDTO> obtenerPeriodoActualCiclo(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, CICLO));
        }
        try {
            return getDao().obtenerPeriodoActualCiclo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<PeriodosBIDTO> obtenerPeriodoActual(PeriodosBIDTO dto) throws BusinessException {
        try {
            return getDao().obtenerPeriodoActual(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<PeriodosBIDTO> obtenerPeriodoFechaCliente(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, CICLO));
        }
        try {
            return getDao().obtenerPeriodoFechaCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<Long> obtenerPeriodosFecha(PeriodosBIDTO dto) throws BusinessException {
        if (dto != null && dto.getFecDesde() != null) {
            try {
                return getDao().obtenerPeriodosFecha(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<Long> obtenerPeriodosRangoFechas(PeriodosBIDTO dto) throws BusinessException {
        if (dto != null && dto.getFecDesde() != null && dto.getFecHasta() != null) {
            try {
                return getDao().obtenerPeriodosRangoFechas(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<PeriodosBIDTO> obtenerPeriodoMes(PeriodosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecDesde() == null || dto.getCodCiclo() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(Constantes.BusinessExceptionCause.FALTA_PARAMETRO_X, CICLO));
        }
        try {
            return getDao().obtenerPeriodoMes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Date fechaLimiteMostrarPeriodosCombo() throws BusinessException {
        ParamGSDTO param;
        Integer diasLimite;
        GregorianCalendar gc = new GregorianCalendar();

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NUMERO_DIAS_LIMITE_MOSTRAR_PERIODOS_COMBO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            diasLimite = Integer.parseInt(param.getValor());
        } else {
            diasLimite = 365;
        }

        gc.add(Calendar.DAY_OF_YEAR, diasLimite);

        return UtilsEnum.instance.limpiarFecha(gc.getTime());
    }

    /**
     * Devuelve el texto a mostrar para un periodo.
     */
    public static final String formato(PeriodosBIDTO dto, IUtilsMessages utilsMessages) {
        SimpleDateFormat sdf = new SimpleDateFormat(utilsMessages.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
        return utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_CORE_GENERIC_CICLO_PERIODO, String.valueOf(dto.getCodCiclo()),
                sdf.format(dto.getFecDesde()), sdf.format(dto.getFecHasta()));
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}