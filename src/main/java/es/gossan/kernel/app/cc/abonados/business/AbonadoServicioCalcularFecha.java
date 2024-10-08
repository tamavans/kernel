package es.gossan.kernel.app.cc.abonados.business;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.utils.DateUtils;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.SUPPORTS)
public class AbonadoServicioCalcularFecha {

    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    public enum TipoDuaracion {
        MES(1), DIAS(0);

        private int value;

        private TipoDuaracion(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    public Optional<Date> obtenerFecha(Date initDate, PaqueteServicioMKDTO identificadorServicio) throws BusinessException, ApiException {

        List<PaqueteServicioMKDTO> listaServicio;
        try {
            listaServicio = paqueteServicioMKBusiness
                    .find(new PaqueteServicioMKDTO(identificadorServicio.getPaquete().getId(), identificadorServicio.getServicio().getId()));
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (listaServicio != null && !listaServicio.isEmpty()) {
            PaqueteServicioMKDTO servicioTipo = listaServicio.get(0);
            if (servicioTipo.getNumDurUnidades() != null && servicioTipo.getNumDurTipo() != null) {
                if (TipoDuaracion.MES.getValue() == servicioTipo.getNumDurTipo()) {
                    return Optional.of(DateUtils.toDate(DateUtils.toLocalDate(initDate).plusMonths(servicioTipo.getNumDurUnidades())));
                } else {
                    return Optional.of(DateUtils.toDate(DateUtils.toLocalDate(initDate).plusDays(servicioTipo.getNumDurUnidades())));
                }
            }
        }

        return Optional.empty();
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }
}
