package es.gossan.kernel.app.bi.process.business;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.kernel.app.bi.process.dto.DatoSocket;
import es.gossan.kernel.app.bi.process.dto.ProcessDTO;
import es.gossan.kernel.app.bi.process.dto.STRegCargos;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProcessBusiness implements IProcessBusiness {

    public static final String PARAMETRO_VACIO = "-1";

    private IParamGSBusiness paramGSBusiness;
    private IUtilsMessages utilsMessages;

    private static final Logger logger = LoggerFactory.getLogger(ProcessBusiness.class);

    private String server = "";
    private int puerto = -1;

    public void init() {
        ParamGSDTO param = null;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_PORT);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                puerto = Integer.parseInt(param.getValor());
            } else {
                puerto = 9095;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_SERVER);

            if (param != null && !StringUtils.isBlank(param.getValor())) {
                server = param.getValor();
            } else {
                server = "127.0.0.1";
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public long enviarFacturas(ProcessDTO processDTO) throws BusinessException, ApiException, RuleException {
        long value = -1l;

        if (!validarEnvioDatosProcessDTO(processDTO))
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error de validación de parametros de entrada del proceso de facturacion");

        logger.info("Preparando conexion [{},{}]", server, puerto);

        try (Socket socket = new Socket(server, puerto)) {
            /*
             * Se hace que el cierre espere a la recogida de todos los datos desde el otro lado
             */
            socket.setSoLinger(true, 10);
            logger.info("[conectado]");

            try (DataOutputStream bufferSalida = new DataOutputStream(socket.getOutputStream())) {

                // Escribimos los datos de la factura
                writeDatoSocket(bufferSalida, processDTO.getCodCliente(), "codCliente");
                writeDatoSocket(bufferSalida, processDTO.getCodClienteP(), "codClienteP");
                writeDatoSocket(bufferSalida, processDTO.getCodPeriodo(), "codPeriodo");
                writeDatoSocket(bufferSalida, processDTO.getCodCiclo(), "codCiclo");
                writeDatoSocket(bufferSalida, processDTO.getFecDesde(), "fecDesde");
                writeDatoSocket(bufferSalida, processDTO.getFecHasta(), "fecHasta");
                writeDatoSocket(bufferSalida, processDTO.getIndAlta(), "indAlta");
                writeDatoSocket(bufferSalida, processDTO.getIndActuacion(), "indActuacion");
                writeDatoSocket(bufferSalida, processDTO.getIndFormaPago(), "indFormaPago");
                writeDatoSocket(bufferSalida, processDTO.getTxtNumFormatoPago(), "txtNumFormatoPago");
                writeDatoSocket(bufferSalida, processDTO.getTxtIndFiscal(), "txtIndFiscal");
                writeDatoSocket(bufferSalida, processDTO.getTxtNombre(), "txtNombre");
                writeDatoSocket(bufferSalida, processDTO.getTxtApellido(), "txtApellido");
                writeDatoSocket(bufferSalida, processDTO.getTxtLastApellido(), "txtLastApellido");
                writeDatoSocket(bufferSalida, processDTO.getTxtCalle(), "txtCalle");
                writeDatoSocket(bufferSalida, processDTO.getCodPostal(), "codPostal");
                writeDatoSocket(bufferSalida, processDTO.getCodProvincia(), "codProvincia");
                writeDatoSocket(bufferSalida, processDTO.getCodLocalidad(), "codLocalidad");
                writeDatoSocket(bufferSalida, processDTO.getCodPais(), "codPais");
                writeDatoSocket(bufferSalida, processDTO.getCodCatImpositiva(), "codCatImpositiva");
                writeDatoSocket(bufferSalida, processDTO.getIndImpresion(), "indImpresion");
                writeDatoSocket(bufferSalida, processDTO.getFacturable(), "facturable");
                writeDatoSocket(bufferSalida, processDTO.getNumDiasVenc(), "numDiasVenc");
                writeDatoSocket(bufferSalida, processDTO.getCodAgrupacion(), "codAgrupacion");
                writeDatoSocket(bufferSalida, processDTO.getCodCatCliente(), "codCatCliente");
                writeDatoSocket(bufferSalida, processDTO.getCodGrpImpresion(), "codGrpImpresion");
                writeDatoSocket(bufferSalida, processDTO.getCodTipCliente(), "codTipCliente");
                writeDatoSocket(bufferSalida, processDTO.getTipDocum().getId(), "tipDocum");
                writeDatoSocket(bufferSalida, processDTO.getNumEjecucion(), "numEjecucion");
                writeDatoSocket(bufferSalida, processDTO.getFecEmision(), "fecEmision");
                writeDatoSocket(bufferSalida, processDTO.getFecVencimiento(), "fecVendimiento");
                writeDatoSocket(bufferSalida, processDTO.getNumFactInternoAbonar(), "numFactInternoAbonar");
                writeDatoSocket(bufferSalida, processDTO.getSimulacion(), "simulacion");
                writeDatoSocket(bufferSalida, processDTO.getNumFactura(), "numFactura");
                writeDatoSocket(bufferSalida, processDTO.getUsername(), "username");
                writeDatoSocket(bufferSalida, processDTO.getCodNumSerie(), "codNumSerie");

                String sCadenaRegCargos = PARAMETRO_VACIO;

                if (processDTO.getCargos() != null && !processDTO.getCargos().isEmpty()) {

                    StringBuilder sbuild = new StringBuilder();

                    sbuild.append("" + processDTO.getCargos().size());

                    for (STRegCargos cargo : processDTO.getCargos()) {
                        sbuild.append(cargo.toString());
                    }

                    sCadenaRegCargos = sbuild.toString();
                }

                logger.info(sCadenaRegCargos);

                new DatoSocket(sCadenaRegCargos).writeObject(bufferSalida);

                new DatoSocket(StringUtils.EMPTY).writeObject(bufferSalida);

                bufferSalida.flush();

                logger.info("Volcado de datos finalizado");

                InputStream is = socket.getInputStream();
                if (is != null) {
                    try (DataInputStream bufferEntrada = new DataInputStream(is)) {
                        DatoSocket dato = new DatoSocket("");
                        dato.readObject(bufferEntrada);
                        logger.info("Cliente Java: Recibido {}", dato.getD());

                        if (dato.getD().compareTo("KOF") == 0) {
                            value = -1;
                        } else {
                            value = Long.parseLong(dato.getD().trim());
                        }
                    }
                } else {
                    logger.error("PROC cachem - Input nulo!");
                    value = -1;
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.PROCESOS_SISTEMA_FACTURACION_ERROR_EJECUCION));
        }

        if (value <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.PROCESOS_SISTEMA_FACTURACION_ERROR_EJECUCION));
        }

        return value;
    }

    /**
     * Escribe en un buffer de salida el dato indicado. Adicionalmente escribe en el logger el valor de datos junto con el nombre asociado.
     * 
     * @param out
     *            Buffer de salida.
     * @param dato
     *            Datos a escribir en el buffer de salida.
     * @param name
     *            Nombre asociado al dato.
     */
    private void writeDatoSocket(DataOutputStream out, Object dato, String name) throws IOException {
        String param;

        if (dato instanceof String string) {
            param = StringUtils.isNotBlank(string) //
                    ? string //
                    : PARAMETRO_VACIO;
        } else if (dato instanceof Date date) {
            param = new SimpleDateFormat(GosFormatter.Date.INVOICE).format(date);
        } else if (dato instanceof Boolean booleano) {
            param = booleano.equals(true) ? "1" : "0";
        } else {
            param = dato != null //
                    ? dato.toString() //
                    : PARAMETRO_VACIO;
        }

        logger.info("{}={}", name, param);

        (new DatoSocket(param)).writeObject(out);
    }

    /**
     * Valido que los paramtros obligatorios estén informados.
     */
    private boolean validarEnvioDatosProcessDTO(ProcessDTO processDTO) {
        return (processDTO != null //
                && !StringUtils.isBlank(server) //
                && puerto <= 65535 //
                && puerto > 0);
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
