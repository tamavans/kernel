package es.gossan.kernel.app.sp.data.business;

import java.util.Comparator;

import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;

public enum ComparatorNotificaciones implements Comparator<NotificacionesSPDTO> {
    instance;

    @Override
    public int compare(NotificacionesSPDTO o1, NotificacionesSPDTO o2) {
        if (o1 == null && o2 != null) {
            return 1;
        }

        if (o1 != null && o2 == null) {
            return -1;
        }

        if (o1 == null && o2 == null) {
            return 0;
        }

        int hashCodeN1 = sumNotificacion(o1);
        int hashCodeN2 = sumNotificacion(o2);
        if (hashCodeN1 > hashCodeN2)
            return -1;
        else {
            if (hashCodeN1 < hashCodeN2)
                return 1;
            else
                return 0;
        }
    }

    private int sumNotificacion(NotificacionesSPDTO n) {
        int sum = 0;
        if (n.getTrabajo() != null && n.getTrabajo().getId() != null) {
            sum = 3;
        }
        if (n.getTipo() != null && n.getTipo().getId() != null) {
            sum += 2;
        }
        if (n.getEstado() != null && n.getEstado().getId() != null) {
            sum += 1;
        }
        return sum;
    }
}
