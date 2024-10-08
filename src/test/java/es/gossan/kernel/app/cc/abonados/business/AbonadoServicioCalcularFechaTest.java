package es.gossan.kernel.app.cc.abonados.business;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.temporal.ChronoField;
import java.util.Collections;
import java.util.Date;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.utils.DateUtils;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

@RunWith(MockitoJUnitRunner.class)
public class AbonadoServicioCalcularFechaTest {

    @InjectMocks
    private AbonadoServicioCalcularFecha abonadoServicioCalcularFecha;
    @Mock
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @Test
    public void calcularFechaPorDias() throws BusinessException, RuleException, ApiException {

        final int unit = 10;

        final PaqueteServicioMKDTO entityService = new PaqueteServicioMKDTO();
        entityService.setNumDurTipo(AbonadoServicioCalcularFecha.TipoDuaracion.DIAS.getValue());
        entityService.setNumDurUnidades(unit);

        final PaqueteServicioMKDTO servicio = new PaqueteServicioMKDTO(1l, 1l);

        LocalDateTime expectedDay = LocalDateTime.now().plusDays(unit);

        when(paqueteServicioMKBusiness.find(argThat(ps -> ps.getServicio().getId().equals(servicio.getServicio().getId())
                && ps.getPaquete().getId().equals(servicio.getPaquete().getId())))).thenReturn(Collections.singletonList(entityService));

        Optional<Date> date = abonadoServicioCalcularFecha.obtenerFecha(new Date(), servicio);

        assertTrue(date.isPresent());

        LocalDateTime generateDate = DateUtils.toLocalDateTime(date.get());

        Assertions.assertThat(generateDate.get(ChronoField.HOUR_OF_DAY)).isZero();
        Assertions.assertThat(generateDate.get(ChronoField.MICRO_OF_SECOND)).isZero();
        Assertions.assertThat(generateDate.get(ChronoField.SECOND_OF_MINUTE)).isZero();
        Assertions.assertThat(generateDate.get(ChronoField.MINUTE_OF_HOUR)).isZero();

        Assertions.assertThat(generateDate.get(ChronoField.DAY_OF_MONTH)).isEqualTo(expectedDay.get(ChronoField.DAY_OF_MONTH));
        Assertions.assertThat(generateDate.get(ChronoField.MONTH_OF_YEAR)).isEqualTo(expectedDay.get(ChronoField.MONTH_OF_YEAR));
        Assertions.assertThat(generateDate.get(ChronoField.YEAR)).isEqualTo(expectedDay.get(ChronoField.YEAR));

    }

    @Test
    public void calcularFechaPorMes() throws BusinessException, RuleException, ApiException {

        final int unit = 10;

        PaqueteServicioMKDTO entityService = new PaqueteServicioMKDTO();
        entityService.setNumDurTipo(AbonadoServicioCalcularFecha.TipoDuaracion.MES.getValue());
        entityService.setNumDurUnidades(unit);

        final PaqueteServicioMKDTO servicio = new PaqueteServicioMKDTO(1l, 1l);

        LocalDateTime expectedDay = LocalDateTime.now().plusMonths(unit);

        when(paqueteServicioMKBusiness.find(argThat(ps -> ps.getServicio().getId().equals(servicio.getServicio().getId())
                && ps.getPaquete().getId().equals(servicio.getPaquete().getId())))).thenReturn(Collections.singletonList(entityService));

        Optional<Date> date = abonadoServicioCalcularFecha.obtenerFecha(new Date(), servicio);

        assertTrue(date.isPresent());

        LocalDateTime generateDate = DateUtils.toLocalDateTime(date.get());

        Assertions.assertThat(generateDate.get(ChronoField.HOUR_OF_DAY)).isZero();
        Assertions.assertThat(generateDate.get(ChronoField.MICRO_OF_SECOND)).isZero();
        Assertions.assertThat(generateDate.get(ChronoField.SECOND_OF_MINUTE)).isZero();
        Assertions.assertThat(generateDate.get(ChronoField.MINUTE_OF_HOUR)).isZero();

        Assertions.assertThat(generateDate.get(ChronoField.DAY_OF_MONTH)).isEqualTo(expectedDay.get(ChronoField.DAY_OF_MONTH));
        Assertions.assertThat(generateDate.get(ChronoField.MONTH_OF_YEAR)).isEqualTo(expectedDay.get(ChronoField.MONTH_OF_YEAR));
        Assertions.assertThat(generateDate.get(ChronoField.YEAR)).isEqualTo(expectedDay.get(ChronoField.YEAR));

    }
}
