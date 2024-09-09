package es.gossan.kernel.app.co.cajas;

import java.util.Hashtable;
import java.util.Map;

/**
 * Controla el bloqueo de una caja, una caja está bloqueada si está en el mapa y el tiempo de bloqueo no ha superado el tiemout.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum ControladorCajasEnum {
    instance;

    // tiempo en milisegundos mili - seg - min
    private final long TIME_OUT = 1000 * 60 * 10;

    private Map<String, Long> cajasBloqueadas;

    private ControladorCajasEnum() {
        cajasBloqueadas = new Hashtable<>();
    }

    public synchronized boolean bloquearCaja(String keyCodCaja) {
        if (keyCodCaja != null) {
            Long time = cajasBloqueadas.get(keyCodCaja);
            if (time == null || time + TIME_OUT - System.currentTimeMillis() < 0) {
                cajasBloqueadas.put(keyCodCaja, System.currentTimeMillis());
                return true;
            }
        }
        return false;
    }

    public void liberarCaja(String keyCodCaja) {
        if (keyCodCaja != null) {
            cajasBloqueadas.remove(keyCodCaja);
        }
    }

    public boolean estaBloqueada(String keyCodCaja) {
        if (keyCodCaja != null) {
            Long time = cajasBloqueadas.get(keyCodCaja);
            if (time == null || time + TIME_OUT - System.currentTimeMillis() < 0) {
                return false;
            }
        } else {
            return false;
        }
        return true;
    }
}