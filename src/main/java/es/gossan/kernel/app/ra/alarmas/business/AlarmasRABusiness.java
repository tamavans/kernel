package es.gossan.kernel.app.ra.alarmas.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.ra.alarmas.AlarmaBoolEjecutadoEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.ra.alarmas.mapper.AlarmasRAMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AlarmasRABusiness extends AdapterBasicBusiness<AlarmasRADTO, AlarmasRAMapper> implements IAlarmasRABusiness {

    private static final long serialVersionUID = -8501609669898697542L;

    private transient IContextApp contextApp;
    private IPeriodosBIBusiness periodosBIBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AlarmasRADTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validateCreateAlarm(dto);

        defaultSetupAlarm(dto);

        setupCreateAlarm(dto);
    }

    private void validateCreateAlarm(AlarmasRADTO dto) throws RuleException {

        if (dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_CLIENTE));
        }

        if (StringUtils.isBlank(dto.getTxtDirmail())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_DIRMAIL));
        }

        if (StringUtils.isBlank(dto.getTxtSubject())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_SUBJECT));
        }

    }

    private void defaultSetupAlarm(AlarmasRADTO dto) {
        if (dto.getBoolEjecutadoEnum() == null) {
            dto.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR_ALARMA_CLIENTE);
        }

        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }

        if (dto.getNumIntentosSnmp() == null) {
            dto.setNumIntentosSnmp(0l);
        }

        if (dto.getCodTipAlarma() == null) {
            dto.setCodTipAlarma(-1l);
        }

        if (dto.getImpAlarma() == null) {
            dto.setImpAlarma(0d);
        }

        dto.setTxtUsuario(contextApp.getUser().getUsername());
    }

    private void setupCreateAlarm(AlarmasRADTO dto) throws BusinessException {

        dto.setFecEjecucion(null);

        // si prepago.
        if (dto.getFormaPago() != null && dto.getFormaPago().intValue() == 1) {
            // obtiene el periodo de la alamar cod_cliente, cod_ciclo y fechas.
            PeriodosBIDTO periodo = new PeriodosBIDTO();
            periodo.setCodCliente(dto.getCliente().getId());
            periodo = periodosBIBusiness.obtenerPeriodoAlarma(periodo);
            dto.setPeriodo(periodo);
        } else {
            dto.setPeriodo(null);
        }
    }

    @Override
    protected void beforeModify(AlarmasRADTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validateModifyAlarm(dto);

        defaultSetupAlarm(dto);
    }

    private void validateModifyAlarm(AlarmasRADTO dto) throws RuleException, BusinessException, ApiException {
        validateCreateAlarm(dto);

        AlarmasRADTO original = findById(AlarmasRADTO.builder().id(dto.getId()).build());

        if (original.getFecEjecucion() != null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_NO_EDITABLE));
        }

        if (original.getBoolEjecutadoEnum() == AlarmaBoolEjecutadoEnum.SIN_PROCESAR_ALARMA_CLIENTE && original.getFecAviso() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_FEC_ALARMA));
        }

    }

    @Override
    public List<AlarmasRADTO> obtenerAlarmasSMS(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            return getDao().obtenerAlarmasSMS(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AlarmasRADTO> obtenerAvisosPendientes() throws BusinessException {
        try {
            return getDao().obtenerAvisosPendientes();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void updateProcesoEnvioAlarmaCliente(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            getDao().updateProcesoEnvioAlarmaCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void updateProcesoEnvioAlarma(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            getDao().updateProcesoEnvioAlarma(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<AlarmasRADTO> obtenerAlamarmas4ProcesoEnvio(AlarmasRADTO dto) throws BusinessException {
        if (dto != null && dto.getAlarmasSeleccionadas() != null && !dto.getAlarmasSeleccionadas().isEmpty()) {
            for (AlarmasRADTO item : dto.getAlarmasSeleccionadas()) {
                if (item.getId() == null) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
                }
            }
        }
        try {
            return getDao().obtenerAlamarmas4ProcesoEnvio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void borrarBaja(AlarmasRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodProvision() == null || dto.getCodAbonado() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            dto.setBoolCorteSoftsitch(1);
            getDao().deleteBaja(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }
}