package es.gossan.kernel.app.cc.log.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.kernel.app.cc.log.mapper.LogCCMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class LogCCBusiness extends AdapterBasicBusiness<LogCCDTO, LogCCMapper> implements ILogCCBusiness {

    private static final long serialVersionUID = 6109629746744852803L;
    public static final String TOKEN = " # ";

    @Autowired
    private IContextApp contextApp;

    @Override
    @Autowired(required = true)
    public void setDao(LogCCMapper logCCDAO) {
        super.setDao(logCCDAO);
    }

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(LogCCDTO dto) throws RuleException, BusinessException {
        GosUserDTO user = contextApp.getUser();
        dto.setFecOperacion(new Date());
        if (user != null) {
            dto.setTxtUsuario(user.getUsername());
        } else {
            dto.setTxtUsuario("SISTEMA");
        }

        if (StringUtils.isBlank(dto.getTxtOperacion()) || StringUtils.isBlank(dto.getClase()) || StringUtils.isBlank(dto.getDescription())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "CC_LOG: Faltan datos los campos TxtOperacion, Class  y Description son datos obligatorios");
        }
        dto.setTxtOperacion(dto.getTxtOperacion() + TOKEN + "[ " + dto.getClase() + " ]: " + TOKEN + dto.getDescription());
        dto.setTxtOperacion(StringUtils.substring(dto.getTxtOperacion(), 0, 1900));
        dto.setTxtDetalle(StringUtils.substring(dto.getTxtDetalle(), 0, 3000));
    }

    public static final LogCCDTO getClienteASLogCCBusiness(ClienteCCDTO dto) {
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription(String.format("Cliente [id: %d sec: %d] ", dto.getId(), dto.getCodSec()));
        return log;
    }

    /**
     * @param dto
     *            <ul>
     *            <li>id</li>
     *            <li>[cliente]</li>
     *            <li>[codSec]</li>
     *            </ul>
     * @return
     */
    public static final LogCCDTO getAbonadoASLogCCBusiness(AbonadosCCDTO dto) {
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(String.valueOf(dto.getId()));

        if (dto.getCliente() != null) {
            log.setCodCliente(String.valueOf(dto.getCliente().getId()));
        } else {
            log.setCodCliente("null");
        }

        log.setDescription(String.format("Abonado [id: %d sec: %d] ", dto.getId(), dto.getCodSec()));
        return log;
    }

    public static final LogCCDTO getIncidenciasPasosASLogCCBusiness(IncidenciasPasosSPDTO incidenciasPasos) {
        LogCCDTO log = new LogCCDTO();

        if (incidenciasPasos.getIncidencia().getAbonado() != null //
                && incidenciasPasos.getIncidencia().getAbonado().getId() != null) {
            log.setCodAbonado(String.valueOf(incidenciasPasos.getIncidencia().getAbonado().getId()));
        }

        if (incidenciasPasos.getIncidencia() != null //
                && incidenciasPasos.getIncidencia().getCliente() != null//
                && incidenciasPasos.getIncidencia().getCliente().getId() != null) {
            log.setCodCliente(String.valueOf(incidenciasPasos.getIncidencia().getCliente().getId()));
        } else {
            log.setCodCliente("null");
        }

        log.setDescription(String.format("Incidencia [id: %d sec: %d] ", incidenciasPasos.getIncidencia().getId(), incidenciasPasos.getCodSeq()));
        log.setTxtDetalle(incidenciasPasos.toString());
        return log;
    }
}
