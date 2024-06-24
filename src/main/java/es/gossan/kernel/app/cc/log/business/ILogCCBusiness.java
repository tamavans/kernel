package es.gossan.kernel.app.cc.log.business;

import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.kernel.app.cc.log.mapper.LogCCMapper;
import es.gossan.kernel.core.IBasicBusiness;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ILogCCBusiness extends IBasicBusiness<LogCCDTO, LogCCMapper> {
    public enum OPERACION {
        CREAR,

        CREAR_TODOS,

        MODIFICAR,

        ELIMINAR,

        BUSCAR,

        BAJA_LOGICA,

        REHABILITAR,

        BAJA_ABONADO,

        ANULAR_BAJA_ABONADO,

        REHABILITAR_ABONADO,

        CAMBIAR_ABONADO_CLIENTE,

        ELIMINAR_CLIENTE_FELIX,

        ELIMINAR_PPG_FELIX,

        PAGO_SIN_ESPECIFICAR,

        PAGO_MANUAL,

        AJUSTE_INTERNO,

        PAGO_BANCARIO,

        PASO_COBRO,

        PAGO_TARJETA,

        CAMBIO_SISTEMA_PAGO_ELEMENTO,

        CAMBIO_SISTEMA_PAGO_GENERAL,

        REFINANCIAR,

        CAMBIO_SISTEMA_PAGO,

        DESAPLICAR,

        BLOQUEAR_CLIENTE,

        DESBLOQUEAR_CLIENTE,

        MODIFICAR_FACTURA,

        PREPAGO_TELEFONICO,

        PAGO_TRANSFERENCIA,

        PAGO_CHEQUE,

        CREAR_FACTURA,

        CREAR_ABONO,

        EDITAR_PLAN_TARIFARIO,

        PROCESO_SISTEMA,

        ALTA_SUSPENSION,

        MODIFICAR_SUSPENSION,

        ELIMINAR_SUSPENSION,

        ELIMINAR_SERVICIO,

        INGRESO_A_CUENTA,

        AMORTIZAR,

        CREAR_FACTURA_BASE_PROFORMA,

        DESACTIVAR_CLIENTE_FELIX,

        DESACTIVAR_ONT_FELIX,

        DESINSTALAR,

        PASO_COBRO_CREAR_ABONO,

        FACTURACION,

        FACTURACION_SIMULACION,

        ACTIVAR_CLIENTE_FELIX,

        ACTIVAR_ONT_FELIX,

        BORRAR_DOCUMENTO,

        MODIFICAR_ESTADO_DOCUMENTO,

        ALTA_SAGE,

        DESCUENTO_DIRECTO_CREAR,

        DESCUENTO_DIRECTO_MODIFICAR,

        DESCUENTO_DIRECTO_ELIMINAR,

        EXPORTAR,

        ENVIO_SMS,

        ENVIO_EMAIL,

        ENVIO_FACTURA_B2BROUTER
    }
}
