package es.gossan.kernel.app.it.google.api;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.utils.formatters.DireccionFormatter;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GoogleCalendarFacade implements IGoogleCalendarFacade {

    private static final long serialVersionUID = 3013177684705186874L;
    private static final Logger logger = LoggerFactory.getLogger(GoogleCalendarFacade.class);

    private IParamGSBusiness paramGSBusiness;
    private IUtilsMessages utilsMessages;

    private JsonFactory jsonFactory = GsonFactory.getDefaultInstance();

    private String applicationName = "GOSSAN-Gosbilling/2.0";
    private String serviceAccountEmail = null;
    private String urlKeyFile = null;
    private DecimalFormat df = new DecimalFormat("#0000000000");
    private DecimalFormat dftec = new DecimalFormat("#0000");

    public void init() {

        ParamGSDTO param = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOOGLE_API_SC_KEY);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlKeyFile = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOOGLE_API_SC_MAIL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                serviceAccountEmail = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOOGLE_API_SC_APP_NAME);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                applicationName = param.getValor();
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private Calendar prepare() {
        HttpTransport httpTransport;
        Calendar calservice = null;
        if (!StringUtils.isBlank(serviceAccountEmail) && !StringUtils.isBlank(applicationName) && !StringUtils.isBlank(urlKeyFile)) {
            try {
                httpTransport = GoogleNetHttpTransport.newTrustedTransport();

                // service account credential (uncomment setServiceAccountUser for domain-wide delegation)
                GoogleCredential credential = new GoogleCredential.Builder().setTransport(httpTransport).setJsonFactory(jsonFactory)
                        .setServiceAccountId(serviceAccountEmail).setServiceAccountScopes(Collections.singleton(CalendarScopes.CALENDAR))
                        .setServiceAccountPrivateKeyFromP12File(new File(urlKeyFile)).build();

                // set up global instance
                calservice = new Calendar.Builder(httpTransport, jsonFactory, credential).setApplicationName(applicationName).build();
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex));
            }
        }
        return calservice;
    }

    private void createEvent(Calendar service, String idCalendario, String sidEvent, IncidenciasPasosSPDTO dto) {
        try {
            if (service != null) {
                Event event = new Event();
                event.setId(sidEvent);
                rellenarEvento(dto, event);
                service.events().insert(idCalendario, event).execute();
            }
        } catch (IOException e) {
            logger.error(e.getMessage(), new BusinessException(e.getMessage() + " # idCal: " + String.valueOf(idCalendario), e));
        }
    }

    public void addEvent(IncidenciasPasosSPDTO dto) {
        Calendar service = prepare();
        if (service != null) {
            for (AsignacionesSPDTO item : dto.getAsignaciones()) {
                try {
                    if (!StringUtils.isEmpty(item.getCalendario())) {
                        Event event = getEvent(dto, service, item);
                        if (event != null) {
                            rellenarEvento(dto, event);
                            service.events().update(item.getCalendario(), getIDEvent(dto, item), event).execute();
                        } else {
                            createEvent(service, item.getCalendario(), getIDEvent(dto, item), dto);
                        }
                    }
                } catch (IOException e) {
                    logger.error(e.getMessage(), new BusinessException(BusinessErrorCode.ERROR_INTERNO, e));
                }
            }
        }

    }

    private Event getEvent(IncidenciasPasosSPDTO dto, Calendar service, AsignacionesSPDTO item) {
        Event event = null;
        try {
            event = service.events().get(item.getCalendario(), getIDEvent(dto, item)).execute();
        } catch (Exception e) {
            logger.debug(e.getMessage(), e);
        }
        return event;
    }

    private void rellenarEvento(IncidenciasPasosSPDTO dto, Event event) {

        event.setSummary("I" + dto.getIncidencia().getId() + " CC: " + dto.getIncidencia().getCliente().getId());
        if (dto.getIncidencia().getAbonado() != null && !StringUtils.isEmpty(dto.getIncidencia().getAbonado().getTxtTerminal())) {
            event.setSummary(event.getSummary() + " AB: " + dto.getIncidencia().getAbonado().getTxtTerminal());
        }

        if (dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getDireccion() != null) {
            event.setLocation(DireccionFormatter.generarDireccion(dto.getIncidencia().getAbonado().getDireccion(),
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE)));
        }

        StringBuilder sbuild = new StringBuilder();

        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_NUM)).append(": ")
                .append(df.format(dto.getIncidencia().getId())).append("\n");
        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_CLIENTE)).append(": ")
                .append(df.format(dto.getIncidencia().getCliente().getId())).append("\n");

        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ABONADO)).append(": ");
        if (dto.getIncidencia().getAbonado() != null && !StringUtils.isBlank(dto.getIncidencia().getAbonado().getTxtTerminal())) {
            sbuild.append(dto.getIncidencia().getAbonado().getTxtTerminal()).append("\n");
        } else {
            sbuild.append(" - ").append("\n");
        }

        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ESTADO)).append(": ");
        if (dto.getEstado() != null && !StringUtils.isBlank(dto.getEstado().getName())) {
            sbuild.append(dto.getEstado().getName()).append("\n");
        } else {
            sbuild.append(" - ").append("\n");
        }

        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_TRABAJO)).append(": ");
        if (dto.getTrabajo() != null && !StringUtils.isBlank(dto.getTrabajo().getName())) {
            sbuild.append(dto.getTrabajo().getName()).append("\n");
        } else {
            sbuild.append(" - ").append("\n");
        }

        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_PRIORIDAD)).append(": ");
        if (dto.getPrioridad() != null && !StringUtils.isBlank(dto.getPrioridad().getName())) {
            sbuild.append(dto.getPrioridad().getName()).append("\n");
        } else {
            sbuild.append(" - ").append("\n");
        }

        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_RAZON)).append(": ");
        if (dto.getTipo() != null && !StringUtils.isBlank(dto.getTipo().getName())) {
            sbuild.append(dto.getTipo().getName()).append("\n");
        } else {
            sbuild.append(" - ").append("\n");
        }

        sbuild.append(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_DESCRIPCION)).append(": ");
        if (!StringUtils.isBlank(dto.getTxtDescripcion())) {
            sbuild.append(dto.getTxtDescripcion()).append("\n");
        } else {
            sbuild.append(" - ").append("\n");
        }

        event.setDescription(sbuild.toString());

        Date startDate = dto.getFecCita();

        if (!StringUtils.isBlank(dto.getHoraCita())) {
            String hhmm = StringUtils.replace(dto.getHoraCita(), ":", "");
            if (hhmm.length() >= 4) {
                try {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(startDate);
                    gc.set(java.util.Calendar.HOUR_OF_DAY, Integer.parseInt(StringUtils.substring(hhmm, 0, 2)));
                    gc.set(java.util.Calendar.MINUTE, Integer.parseInt(StringUtils.substring(hhmm, 2, 4)));
                    startDate = gc.getTime();
                } catch (Exception ex) {
                    logger.warn(ex.getMessage(), ex);
                }
            }
        }

        Date endDate = new Date(startDate.getTime() + 3600000);

        event.setStart(new EventDateTime().setDateTime(new DateTime(startDate, TimeZone.getDefault())));
        event.setEnd(new EventDateTime().setDateTime(new DateTime(endDate, TimeZone.getDefault())));
    }

    public void removeEvent(IncidenciasPasosSPDTO dto) {
        Calendar service = prepare();
        if (service != null) {
            for (AsignacionesSPDTO item : dto.getAsignaciones()) {
                if (!StringUtils.isBlank(item.getCalendario())) {
                    try {
                        service.events().delete(item.getCalendario(), getIDEvent(dto, item)).execute();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), new BusinessException(BusinessErrorCode.ERROR_INTERNO, e));
                    }
                }
            }
        }
    }

    private String getIDEvent(IncidenciasPasosSPDTO dto, AsignacionesSPDTO tecnico) {
        return df.format(dto.getIncidencia().getId()) + "t" + dftec.format(tecnico.getId());
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
