package es.gossan.kernel.app.ra.llamadas.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.ra.llamadas.mapper.LlamadaRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LlamadaRABusiness extends AdapterBasicBusiness<LlamadaRADTO, LlamadaRAMapper> implements ILlamadaRABusiness {

    private static final int INTERNATIONAL_DATA = 10;
    private static final int NATIONAL_DATA = 8;

    private static final long serialVersionUID = 7798397620232475371L;

    private IParamGSBusiness paramGSBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void cambiarAbonadoCliente(LlamadaRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<LlamadaRADTO> llamadasDeAyerPorOperador(LlamadaRADTO dto) throws BusinessException {
        try {
            return getDao().llamadasDeAyerPorOperador(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<LlamadaRADTO> llamadasTotalesMesPorOperador(LlamadaRADTO dto) throws BusinessException {
        try {
            return getDao().llamadasTotalesMesPorOperador(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<LlamadaRADTO> numLlamadasPorCarrierMesCurso() throws BusinessException {
        try {
            int diasMesCurso = Constantes.Llamadas.DIAS_MES_CURSO;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_DIAS_MES_CURSO);
            if (param != null) {
                diasMesCurso = Integer.parseInt(param.getValor());
            }

            GregorianCalendar gc = new GregorianCalendar();
            gc.set(Calendar.DAY_OF_MONTH, 1);
            gc.set(Calendar.MILLISECOND, 0);
            gc.set(Calendar.SECOND, 0);
            gc.set(Calendar.MINUTE, 0);
            gc.set(Calendar.HOUR_OF_DAY, 0);

            LlamadaRADTO dto = new LlamadaRADTO();
            dto.setFecInillamada(gc.getTime());
            gc.setTime(new Date());
            gc.add(Calendar.DAY_OF_YEAR, diasMesCurso);
            dto.setFecHastallam(UtilsEnum.instance.limpiarFecha(new Date()));
            return getDao().numLlamadasPorCarrierMesCurso(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<LlamadaRADTO> minNumLlamadasPorCarrierMesAnterior() throws BusinessException {
        List<LlamadaRADTO> resultado = new ArrayList<>();
        try {

            GregorianCalendar gc = new GregorianCalendar();
            gc.add(Calendar.MONTH, -1);
            gc.set(Calendar.DAY_OF_MONTH, 1);
            gc.set(Calendar.MILLISECOND, 0);
            gc.set(Calendar.SECOND, 0);
            gc.set(Calendar.MINUTE, 0);
            gc.set(Calendar.HOUR_OF_DAY, 0);

            LlamadaRADTO dto = new LlamadaRADTO();
            List<LlamadaRADTO> list = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RA_CHECK_MIN_NUM_LLAMADA_PERIODO);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                PeriodosBIDTO periodoFiltrar = new PeriodosBIDTO();
                periodoFiltrar.setFecDesde(gc.getTime());
                List<Long> periodos = periodosBIBusiness.obtenerPeriodosFecha(periodoFiltrar);

                if (periodos != null && !periodos.isEmpty()) {
                    dto.setPeriodosFiltrar(periodos);
                    list = getDao().minNumLlamadasPorCarrier(dto);
                }
            } else {
                dto.setFecInillamada(gc.getTime());
                gc.add(Calendar.MONTH, 1);
                dto.setFecHastallam(gc.getTime());
                list = getDao().minNumLlamadasPorCarrier(dto);
            }

            /**
             * Dado el número de llamadas diario el algoritmo se quedará con el minimo despues de descartar valores que están por debajo del 20% media
             * dos veces, se calcula una primera media se descartan valores, se calcula la segunda media y se descartan valores, el mínimo será el
             * resultado de la selección de los subconjuntos generados.
             */
            if (list != null && !list.isEmpty()) {
                Map<Long, Double> minimo = new HashMap<>();// carriers suma
                Map<Long, Double> media = new HashMap<>();// carriers suma
                Map<Long, Integer> totales = new HashMap<>(); // carrires totales

                // 1 recuperamos valores
                for (LlamadaRADTO item : list) {
                    if (!minimo.containsKey(item.getCodCarrier())) {
                        totales.put(item.getCodCarrier(), 1);
                        minimo.put(item.getCodCarrier(), item.getId() != null ? item.getId().doubleValue() : 0);
                    } else {
                        totales.put(item.getCodCarrier(), totales.get(item.getCodCarrier()) + 1);
                        if (item.getId() != null)
                            minimo.put(item.getCodCarrier(), minimo.get(item.getCodCarrier()) + item.getId().doubleValue());
                    }
                }

                // 2 calculamos la media y nos quedamos con el 20%
                for (Entry<Long, Double> entry : minimo.entrySet()) {
                    media.put(entry.getKey(), entry.getValue() / totales.get(entry.getKey()) * 0.2d);
                }

                // 3 recuperamos valores sin contar a aquellos por debajo del 20%
                minimo = new HashMap<>();// carriers suma
                totales = new HashMap<>(); // carrires totales
                for (LlamadaRADTO item : list) {
                    if (item.getId() >= media.get(item.getCodCarrier())) {
                        if (!minimo.containsKey(item.getCodCarrier())) {
                            totales.put(item.getCodCarrier(), 1);
                            minimo.put(item.getCodCarrier(), item.getId() != null ? item.getId().doubleValue() : 0);
                        } else {
                            totales.put(item.getCodCarrier(), totales.get(item.getCodCarrier()) + 1);
                            if (item.getId() != null)
                                minimo.put(item.getCodCarrier(), minimo.get(item.getCodCarrier()) + item.getId().doubleValue());
                        }
                    }
                }

                // 4 calculo de la media y nos volvemos a quedar con el 20%
                for (Entry<Long, Double> entry : minimo.entrySet()) {
                    media.put(entry.getKey(), entry.getValue() / totales.get(entry.getKey()) * 0.2d);
                }

                // 5 recuperamos todos los valores que esten por encima de ese 20% y nos quedamos con el mínimo.
                Map<Long, Long> minimosFinales = new HashMap<>();
                for (LlamadaRADTO item : list) {
                    if (item.getId() >= media.get(item.getCodCarrier())) {
                        if (!minimosFinales.containsKey(item.getCodCarrier())) {
                            minimosFinales.put(item.getCodCarrier(), item.getId());
                        } else {
                            if (minimosFinales.get(item.getCodCarrier()) > item.getId())
                                minimosFinales.put(item.getCodCarrier(), item.getId());
                        }
                    }
                }

                LlamadaRADTO llamada = null;
                for (Entry<Long, Long> entry : minimosFinales.entrySet()) {
                    llamada = new LlamadaRADTO();
                    llamada.setCodCarrier(entry.getKey());
                    llamada.setId(entry.getValue());
                    resultado.add(llamada);
                }

            }
            return resultado;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<LlamadaRADTO> findOMV(LlamadaRADTO dto) throws RuleException, BusinessException {
        if (dto.getCodAbonado() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codAbonado"));
        }
        if (dto.getFecInillamada() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecInillamada"));
        }
        if (dto.getFecHastallam() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecHastallam"));
        }
        if (!dto.getFecHastallam().after(dto.getFecInillamada())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_VALIDAR_FECHA_DESDE));
        }

        PeriodosBIDTO rangoPeriodos = new PeriodosBIDTO();
        rangoPeriodos.setFecDesde(dto.getFecInillamada());
        rangoPeriodos.setFecHasta(dto.getFecHastallam());
        List<Long> periodos = periodosBIBusiness.obtenerPeriodosRangoFechas(rangoPeriodos);
        if (periodos != null) {
            dto.setPeriodosFiltrar(periodos);
        }

        List<LlamadaRADTO> agrupedList = new LinkedList<>();

        try {
            TreeMap<Date, LlamadaRADTO> acumData = new TreeMap<>();
            TreeMap<Date, LlamadaRADTO> acumInternationalData = new TreeMap<>();

            List<LlamadaRADTO> entityList = getDao().findOMV(dto);

            for (LlamadaRADTO llamada : entityList) {
                if (esTipoDato(llamada)) {
                    addGroupedData(agrupedList, llamada.getTipoLlamada().getId() == NATIONAL_DATA ? acumData : acumInternationalData, llamada);
                } else {
                    agrupedList.add(llamada);
                }
            }

        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return agrupedList;
    }

    private boolean esTipoDato(LlamadaRADTO llamada) {
        return llamada.getTipoLlamada() != null && llamada.getTipoLlamada().getId() != null
                && (llamada.getTipoLlamada().getId() == NATIONAL_DATA || llamada.getTipoLlamada().getId() == INTERNATIONAL_DATA);
    }

    private void addGroupedData(List<LlamadaRADTO> agrupedList, TreeMap<Date, LlamadaRADTO> acumData, LlamadaRADTO llamada) {
        Date diaLlamada = DateUtils.truncate(llamada.getFecInillamada(), Calendar.DATE);
        LlamadaRADTO acumuladoLlamada = acumData.get(diaLlamada);

        if (acumuladoLlamada == null) {
            acumData.put(diaLlamada, llamada);
            agrupedList.add(llamada);
        } else {
            acumuladoLlamada.setDurLlamada2(acumuladoLlamada.getDurLlamada2() + llamada.getDurLlamada2());
        }
    }

    @Override
    protected LlamadaRADTO beforeFind(LlamadaRADTO dto) throws RuleException, BusinessException, ApiException {
        dto = super.beforeFind(dto);

        if (dto.getFecInillamada() != null || dto.getFecHastallam() != null) {
            if (dto.getCodAbonado() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codAbonado"));
            }
            if (dto.getFecInillamada() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecInillamada"));
            }
            if (dto.getFecHastallam() == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecHastallam"));
            }
            if (!dto.getFecHastallam().after(dto.getFecInillamada())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CMA_VALIDAR_FECHA_DESDE));
            }

            PeriodosBIDTO rangoPeriodos = new PeriodosBIDTO();
            rangoPeriodos.setFecDesde(dto.getFecInillamada());
            rangoPeriodos.setFecHasta(dto.getFecHastallam());
            List<Long> periodos = periodosBIBusiness.obtenerPeriodosRangoFechas(rangoPeriodos);
            if (periodos != null) {
                dto.setPeriodosFiltrar(periodos);
            }
        }

        return dto;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }
}