package es.gossan.kernel.system.lucene.business;

import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.ACTION;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.ADDRESS;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.APPOINTMENT_BEGIN;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.APPOINTMENT_DATE;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.APPOINTMENT_DURATION;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.APPOINTMENT_END;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.APPOINTMENT_TIME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.ASSIGNMENT_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.ASSIGNMENT_LIST_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.ATTR;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.CP;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.CUSTOMER_DOMAIN;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.CUSTOMER_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.CUSTOMER_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.DATE_CREATE;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.DATE_UPDATE;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.DESCRIPTION;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.INVOICE_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.INVOICE_NUMBER;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.JOB_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.JOB_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.LOCATION;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.PRIORITY_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.PRIORITY_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.PROVINCE;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.RESULT_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.RESULT_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.STATUS_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.STATUS_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.SUBSCRIBER_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.SUBSCRIBER_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.TYPE_ID;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.TYPE_NAME;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.USER_CREATE;
import static es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument.USER_UPDATE;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.SortedDocValuesField;
import org.apache.lucene.document.SortedNumericDocValuesField;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.IndexableField;
import org.apache.lucene.util.BytesRef;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.ResultadoFinalSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument;
import es.gossan.common.utils.formatters.DireccionFormatter;

public enum LuceneParserIncidence {
    get;

    private static Logger logger = LoggerFactory.getLogger(LuceneParserIncidence.class);

    private static final String TOKEN_FUZZY = "~";
    private static final String TOKEN_NOT = " NOT ";
    private static final String TOKEN_OR = " OR ";
    private static final String TOKEN_AND = " AND ";

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");

    public Document documentFromIncidence(IncidenciasPasosSPDTO incidencia) {
        Document document = new Document();

        document.add(new SortedNumericDocValuesField(ID.name(), incidencia.getIncidencia().getId()));
        document.add(new StringField(ID.name(), incidencia.getIncidencia().getId().toString(), Field.Store.YES));

        document.add(new SortedDocValuesField(DATE_UPDATE.name(), new BytesRef(dateFormat.format(incidencia.getFecIntroduccion()))));
        document.add(new StringField(DATE_UPDATE.name(), dateFormat.format(incidencia.getFecIntroduccion()), Field.Store.YES));

        if (incidencia.getFecCreacion() != null) {
            document.add(new StringField(DATE_CREATE.name(), dateFormat.format(incidencia.getFecCreacion()), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getUsuCreacion())) {
            document.add(new StringField(USER_CREATE.name(), incidencia.getUsuCreacion(), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getUsuario())) {
            document.add(new StringField(USER_UPDATE.name(), incidencia.getUsuario(), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getDescription())) {
            document.add(new StringField(DESCRIPTION.name(), StringUtils.substring(incidencia.getTxtDescripcion(), 0, 200), Field.Store.YES));
        }

        if (incidencia.getFecCita() != null) {
            document.add(new StringField(APPOINTMENT_DATE.name(), dateFormat.format(incidencia.getFecCita()), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getHoraCita())) {
            document.add(new StringField(APPOINTMENT_TIME.name(), incidencia.getHoraCita(), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getTxtInicioCita())) {
            document.add(new StringField(APPOINTMENT_BEGIN.name(), incidencia.getTxtInicioCita(), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getTxtFinCita())) {
            document.add(new StringField(APPOINTMENT_END.name(), incidencia.getTxtFinCita(), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getTxtDurcita())) {
            document.add(new StringField(APPOINTMENT_DURATION.name(), incidencia.getTxtDurcita(), Field.Store.YES));
        }

        if (incidencia.getEstado() != null && incidencia.getEstado().getId() != null) {
            document.add(new StringField(STATUS_ID.name(), incidencia.getEstado().getId().toString(), Field.Store.YES));
            document.add(new StringField(STATUS_NAME.name(), incidencia.getEstado().getName(), Field.Store.YES));
        }

        if (incidencia.getTipo() != null && incidencia.getTipo().getId() != null) {
            document.add(new StringField(TYPE_ID.name(), incidencia.getTipo().getId().toString(), Field.Store.YES));
            document.add(new StringField(TYPE_NAME.name(), incidencia.getTipo().getName(), Field.Store.YES));
        }

        if (incidencia.getTrabajo() != null && incidencia.getTrabajo().getId() != null) {

            document.add(new StringField(JOB_ID.name(), incidencia.getTrabajo().getId().toString(), Field.Store.YES));
            document.add(new StringField(JOB_NAME.name(), incidencia.getTrabajo().getName(), Field.Store.YES));
        }

        if (incidencia.getPrioridad() != null && incidencia.getPrioridad().getId() != null) {
            document.add(new StringField(PRIORITY_ID.name(), incidencia.getPrioridad().getId().toString(), Field.Store.YES));
            document.add(new StringField(PRIORITY_NAME.name(), incidencia.getPrioridad().getName(), Field.Store.YES));
        }

        if (incidencia.getResultadoFinal() != null && incidencia.getResultadoFinal().getId() != null) {
            document.add(new StringField(RESULT_ID.name(), incidencia.getResultadoFinal().getId().toString(), Field.Store.YES));
            document.add(new StringField(RESULT_NAME.name(), incidencia.getResultadoFinal().getName(), Field.Store.YES));
        }

        if (!StringUtils.isBlank(incidencia.getTxtAccion())) {
            document.add(new StringField(ACTION.name(), StringUtils.substring(incidencia.getTxtAccion(), 0, 200), Field.Store.YES));
        }

        if (incidencia.getAsignaciones() != null && !incidencia.getAsignaciones().isEmpty()) {
            StringBuilder assignments = new StringBuilder();
            for (AsignacionesSPDTO item : incidencia.getAsignaciones()) {
                document.add(new StringField(ASSIGNMENT_ID.name(), item.getId().toString(), Field.Store.YES));
                assignments.append(", ").append(item.getName());
            }
            document.add(new StringField(ASSIGNMENT_LIST_NAME.name(), assignments.substring(2), Field.Store.YES));
        }

        if (incidencia.getAtributos() != null && !incidencia.getAtributos().isEmpty()) {
            for (IncidenciasAtributosSPDTO attribute : incidencia.getAtributos()) {
                if (!StringUtils.isBlank(attribute.getTxtValor())) {
                    document.add(new TextField(String.format("%s_%d", ATTR.name(), attribute.getAtributo().getId()), attribute.getTxtValor(),
                            Field.Store.YES));
                }
            }
        }

        // customer subscriber address
        document.add(new StringField(CUSTOMER_ID.name(), incidencia.getIncidencia().getCliente().getId().toString(), Field.Store.YES));

        if (!StringUtils.isBlank(incidencia.getIncidencia().getCliente().getName())) {
            document.add(new StringField(CUSTOMER_NAME.name(), incidencia.getIncidencia().getCliente().getName(), Field.Store.YES));
        }

        if (incidencia.getIncidencia().getCliente().getDomain() != null) {
            document.add(new StringField(CUSTOMER_DOMAIN.name(), incidencia.getIncidencia().getCliente().getDomain().toString(), Field.Store.YES));
        }

        if (incidencia.getIncidencia().getAbonado() != null && incidencia.getIncidencia().getAbonado().getId() != null) {
            document.add(new StringField(SUBSCRIBER_ID.name(), incidencia.getIncidencia().getAbonado().getId().toString(), Field.Store.YES));
            document.add(new StringField(SUBSCRIBER_NAME.name(), incidencia.getIncidencia().getAbonado().getTxtTerminal(), Field.Store.YES));

            document.add(new StringField(ADDRESS.name(), DireccionFormatter.generarCalle(incidencia.getIncidencia().getAbonado().getDireccion()),
                    Field.Store.YES));
            document.add(
                    new TextField(LOCATION.name(), incidencia.getIncidencia().getAbonado().getDireccion().getLocalidad().getName(), Field.Store.YES));
            document.add(new StringField(CP.name(), incidencia.getIncidencia().getAbonado().getDireccion().getCodPostal(), Field.Store.YES));
            document.add(new StringField(PROVINCE.name(),
                    incidencia.getIncidencia().getAbonado().getDireccion().getLocalidad().getProvinciaGEDTO().getName(), Field.Store.YES));
        } else {
            document.add(new StringField(ADDRESS.name(), DireccionFormatter.generarCalle(incidencia.getIncidencia().getCliente().getDireccion()),
                    Field.Store.YES));
            document.add(
                    new TextField(LOCATION.name(), incidencia.getIncidencia().getCliente().getDireccion().getLocalidad().getName(), Field.Store.YES));
            document.add(new StringField(CP.name(), incidencia.getIncidencia().getCliente().getDireccion().getCodPostal(), Field.Store.YES));
            document.add(new StringField(PROVINCE.name(),
                    incidencia.getIncidencia().getCliente().getDireccion().getLocalidad().getProvinciaGEDTO().getName(), Field.Store.YES));
        }

        // invoice
        if (incidencia.getIncidencia().getFactura() != null) {
            if (incidencia.getIncidencia().getFactura().getId() != null) {
                document.add(new StringField(INVOICE_ID.name(), incidencia.getIncidencia().getFactura().getId().toString(), Field.Store.YES));
            }
            if (!StringUtils.isBlank(incidencia.getIncidencia().getFactura().getNumFactura())) {
                document.add(new StringField(INVOICE_NUMBER.name(), incidencia.getIncidencia().getFactura().getNumFactura(), Field.Store.YES));
            }
        }

        return document;
    }

    public IncidenciasPasosSPDTO incidenceFromDocument(Document document) {
        IncidenciasPasosSPDTO incidencia = new IncidenciasPasosSPDTO();
        incidencia.setIncidencia(new IncidenciasSPDTO());
        incidencia.setTipo(new TiposSPDTO());
        incidencia.setEstado(new EstadosSPDTO());
        incidencia.setPrioridad(new PrioridadesSPDTO());
        incidencia.setTrabajo(new TrabajosSPDTO());
        incidencia.setResultadoFinal(new ResultadoFinalSPDTO());
        incidencia.getIncidencia().setCliente(new ClienteCCDTO());
        incidencia.getIncidencia().setAbonado(new AbonadosCCDTO());

        DireccionCCDTO address = new DireccionCCDTO();
        address.setLocalidad(new LocalidadGEDTO());
        address.getLocalidad().setId(1l);
        address.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());

        for (IndexableField field : document.getFields()) {
            if (ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getIncidencia().setId(Long.parseLong(document.get(ID.name())));

            } else if (DATE_CREATE.name().equalsIgnoreCase(field.name())) {
                incidencia.setFecCreacion(parseStringDate(field));

            } else if (DATE_UPDATE.name().equalsIgnoreCase(field.name())) {
                incidencia.setFecIntroduccion(parseStringDate(field));

            } else if (APPOINTMENT_DATE.name().equalsIgnoreCase(field.name())) {
                incidencia.setFecCita(parseStringDate(field));

            } else if (APPOINTMENT_TIME.name().equalsIgnoreCase(field.name())) {
                incidencia.setHoraCita(field.stringValue());

            } else if (APPOINTMENT_BEGIN.name().equalsIgnoreCase(field.name())) {
                incidencia.setTxtInicioCita(field.stringValue());

            } else if (APPOINTMENT_END.name().equalsIgnoreCase(field.name())) {
                incidencia.setTxtFinCita(field.stringValue());

            } else if (APPOINTMENT_DURATION.name().equalsIgnoreCase(field.name())) {
                incidencia.setTxtDurcita(field.stringValue());

            } else if (DESCRIPTION.name().equalsIgnoreCase(field.name())) {
                incidencia.setTxtDescripcion(field.stringValue());

            } else if (STATUS_ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getEstado().setId(Long.parseLong(field.stringValue()));

            } else if (STATUS_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.getEstado().setName(field.stringValue());

            } else if (TYPE_ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getTipo().setId(Long.parseLong(field.stringValue()));

            } else if (TYPE_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.getTipo().setName(field.stringValue());

            } else if (JOB_ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getTrabajo().setId(Long.parseLong(field.stringValue()));

            } else if (JOB_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.getTrabajo().setName(field.stringValue());

            } else if (PRIORITY_ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getPrioridad().setId(Long.parseLong(field.stringValue()));

            } else if (PRIORITY_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.getPrioridad().setName(field.stringValue());

            } else if (RESULT_ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getResultadoFinal().setId(Long.parseLong(field.stringValue()));

            } else if (RESULT_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.getResultadoFinal().setName(field.stringValue());

            } else if (ACTION.name().equalsIgnoreCase(field.name())) {
                incidencia.setTxtAccion(field.stringValue());

            } else if (CUSTOMER_ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getIncidencia().getCliente().setId(Long.parseLong(field.stringValue()));

            } else if (CUSTOMER_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.getIncidencia().getCliente().setTxtNombre(field.stringValue());

            } else if (CUSTOMER_DOMAIN.name().equalsIgnoreCase(field.name())) {
                incidencia.getIncidencia().getCliente().setDomain(Long.parseLong(field.stringValue()));

            } else if (ADDRESS.name().equalsIgnoreCase(field.name())) {
                address.setTxtCalle(field.stringValue());
                address.setTxtFormatoCalle(field.stringValue());

            } else if (LOCATION.name().equalsIgnoreCase(field.name())) {
                address.getLocalidad().setName(field.stringValue());

            } else if (PROVINCE.name().equalsIgnoreCase(field.name())) {
                address.getLocalidad().getProvinciaGEDTO().setName(field.stringValue());

            } else if (CP.name().equalsIgnoreCase(field.name())) {
                address.setCodPostal(field.stringValue());
            } else if (SUBSCRIBER_ID.name().equalsIgnoreCase(field.name())) {
                incidencia.getIncidencia().getAbonado().setId(Long.parseLong(field.stringValue()));

            } else if (SUBSCRIBER_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.getIncidencia().getAbonado().setTxtTerminal(field.stringValue());

            } else if (USER_CREATE.name().equalsIgnoreCase(field.name())) {
                incidencia.setUsuCreacion(field.stringValue());

            } else if (USER_UPDATE.name().equalsIgnoreCase(field.name())) {
                incidencia.setUsuario(field.stringValue());

            } else if (ASSIGNMENT_ID.name().equalsIgnoreCase(field.name())) {
                if (incidencia.getAsignaciones() == null)
                    incidencia.setAsignaciones(new ArrayList<>());
                incidencia.getAsignaciones().add(new AsignacionesSPDTO(Long.parseLong(field.stringValue())));

            } else if (ASSIGNMENT_LIST_NAME.name().equalsIgnoreCase(field.name())) {
                incidencia.setTxtAsignaciones(field.stringValue());

            } else if (INVOICE_ID.name().equalsIgnoreCase(field.name())) {
                if (incidencia.getIncidencia().getFactura() == null)
                    incidencia.getIncidencia().setFactura(new FacturaBIDTO());

                incidencia.getIncidencia().getFactura().setId(Long.parseLong(field.stringValue()));

            } else if (INVOICE_NUMBER.name().equalsIgnoreCase(field.name())) {
                if (incidencia.getIncidencia().getFactura() == null)
                    incidencia.getIncidencia().setFactura(new FacturaBIDTO());

                incidencia.getIncidencia().getFactura().setNumFactura(field.stringValue());

            } else if (StringUtils.startsWith(field.name(), ATTR.name())) {
                if (incidencia.getAtributos() == null)
                    incidencia.setAtributos(new ArrayList<>());
                IncidenciasAtributosSPDTO attr = new IncidenciasAtributosSPDTO();
                attr.setAtributo(new IncidenciasAtributosMastSPDTO(Long.parseLong(StringUtils.substringAfter(field.name(), ATTR.name() + "_"))));
                attr.setTxtValor(field.stringValue());
                incidencia.getAtributos().add(attr);

            }
        }

        if (incidencia.getIncidencia().getAbonado().getId() != null) {
            incidencia.getIncidencia().getAbonado().setDireccion(address);
            incidencia.setTxtLocalidadAbonado(address.getLocalidad().getName());
        } else {
            incidencia.getIncidencia().getCliente().setDireccion(address);
            incidencia.setTxtLocalidadCliente(address.getLocalidad().getName());
        }

        return incidencia;
    }

    private Date parseStringDate(IndexableField field) {
        try {
            return dateFormat.parse(field.stringValue());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            return null;
        }
    }

    public LuceneQuery queryFromIncidence(IncidenciasPasosSPDTO incidence) {

        List<String> fields = new ArrayList<>();

        StringBuilder queryString = new StringBuilder();
        if (incidence.getIncidencia() != null && incidence.getIncidencia().getId() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.ID.name()).append(":").append(incidence.getIncidencia().getId());
            fields.add(IncidenciaFieldsLuceneDocument.ID.name());
        }

        if (incidence.getFecCreacionDesde() != null && incidence.getFecCreacionHasta() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.DATE_CREATE.name()).append(":[")
                    .append(dateFormat.format(incidence.getFecCreacionDesde())).append(" TO ")
                    .append(dateFormat.format(incidence.getFecCreacionHasta())).append("]");
            fields.add(IncidenciaFieldsLuceneDocument.DATE_CREATE.name());
        }

        if (incidence.getFecCreacionDesde() == null && incidence.getFecCreacionHasta() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.DATE_CREATE.name()).append(":[*").append(" TO ")
                    .append(dateFormat.format(incidence.getFecCreacionHasta())).append("]");
            fields.add(IncidenciaFieldsLuceneDocument.DATE_CREATE.name());
        }

        if (incidence.getFecCreacionDesde() != null && incidence.getFecCreacionHasta() == null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.DATE_CREATE.name()).append(":[")
                    .append(dateFormat.format(incidence.getFecCreacionDesde())).append(" TO ").append("*]");
            fields.add(IncidenciaFieldsLuceneDocument.DATE_CREATE.name());
        }

        if (incidence.getFecCitaDesde() != null && incidence.getFecCitaHasta() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.APPOINTMENT_DATE.name()).append(":[")
                    .append(dateFormat.format(incidence.getFecCitaDesde())).append(" TO ").append(dateFormat.format(incidence.getFecCitaHasta()))
                    .append("]");
            fields.add(IncidenciaFieldsLuceneDocument.APPOINTMENT_DATE.name());
        }

        if (incidence.getFecCitaDesde() == null && incidence.getFecCitaHasta() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.APPOINTMENT_DATE.name()).append(":[*").append(" TO ")
                    .append(dateFormat.format(incidence.getFecCitaHasta())).append("]");
            fields.add(IncidenciaFieldsLuceneDocument.APPOINTMENT_DATE.name());
        }

        if (incidence.getFecCitaDesde() != null && incidence.getFecCitaHasta() == null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.APPOINTMENT_DATE.name()).append(":[")
                    .append(dateFormat.format(incidence.getFecCitaDesde())).append(" TO ").append("*]");
            fields.add(IncidenciaFieldsLuceneDocument.APPOINTMENT_DATE.name());
        }

        if (incidence.getFecIntroduccion() != null && incidence.getFecHasta() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name()).append(":[")
                    .append(dateFormat.format(incidence.getFecIntroduccion())).append(" TO ").append(dateFormat.format(incidence.getFecHasta()))
                    .append("]");
            fields.add(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name());
        }

        if (incidence.getFecIntroduccion() == null && incidence.getFecHasta() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name()).append(":[*").append(" TO ")
                    .append(dateFormat.format(incidence.getFecHasta())).append("]");
            fields.add(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name());
        }

        if (incidence.getFecIntroduccion() != null && incidence.getFecHasta() == null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name()).append(":[")
                    .append(dateFormat.format(incidence.getFecIntroduccion())).append(" TO ").append("*]");
            fields.add(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name());
        }

        if (!StringUtils.isBlank(incidence.getLocalidad())) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.LOCATION.name()).append(":").append(incidence.getLocalidad())
                    .append(TOKEN_FUZZY);
            fields.add(IncidenciaFieldsLuceneDocument.LOCATION.name());
        }

        if (incidence.getIncidencia() != null && incidence.getIncidencia().getCliente() != null
                && incidence.getIncidencia().getCliente().getId() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.CUSTOMER_ID.name()).append(":")
                    .append(incidence.getIncidencia().getCliente().getId());
            fields.add(IncidenciaFieldsLuceneDocument.CUSTOMER_ID.name());
        }

        if (incidence.getIncidencia() != null && incidence.getIncidencia().getCliente() != null
                && incidence.getIncidencia().getCliente().getDomain() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.CUSTOMER_DOMAIN.name()).append(":")
                    .append(incidence.getIncidencia().getCliente().getDomain());
            fields.add(IncidenciaFieldsLuceneDocument.CUSTOMER_DOMAIN.name());
        }

        if (incidence.getFiltroVariosEstados() != null && !incidence.getFiltroVariosEstados().isEmpty()) {
            if (incidence.getFiltroVariosEstados().size() == 1) {
                queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.STATUS_ID.name()).append(":")
                        .append(incidence.getFiltroVariosEstados().get(0));
            } else {
                StringBuilder selectedStatus = new StringBuilder();
                for (Long id : incidence.getFiltroVariosEstados()) {
                    selectedStatus.append(TOKEN_OR).append(id);
                }
                queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.STATUS_ID.name()).append(":").append("(")
                        .append(selectedStatus.substring(4)).append(")");
            }
            fields.add(IncidenciaFieldsLuceneDocument.STATUS_ID.name());
        } else {
            if (incidence.getFilterNotStatus() != null) {
                queryString.append(TOKEN_AND).append(TOKEN_NOT).append(IncidenciaFieldsLuceneDocument.STATUS_ID.name()).append(":")
                        .append(incidence.getFilterNotStatus());
                fields.add(IncidenciaFieldsLuceneDocument.STATUS_ID.name());
            }
        }

        if (incidence.getAsignaciones() != null && !incidence.getAsignaciones().isEmpty()) {
            if (incidence.getAsignaciones().size() == 1) {
                queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.ASSIGNMENT_ID.name()).append(":")
                        .append(incidence.getAsignaciones().get(0).getId());
            } else {
                StringBuilder selectedStatus = new StringBuilder();
                for (AsignacionesSPDTO asignacion : incidence.getAsignaciones()) {
                    selectedStatus.append(TOKEN_OR).append(asignacion.getId());
                }
                queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.ASSIGNMENT_ID.name()).append(":").append("(")
                        .append(selectedStatus.substring(TOKEN_OR.length())).append(")");
            }
            fields.add(IncidenciaFieldsLuceneDocument.ASSIGNMENT_ID.name());
        }

        if (incidence.getTipo() != null && incidence.getTipo().getId() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.TYPE_ID.name()).append(":").append(incidence.getTipo().getId());
            fields.add(IncidenciaFieldsLuceneDocument.TYPE_ID.name());
        }

        if (incidence.getPrioridad() != null && incidence.getPrioridad().getId() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.PRIORITY_ID.name()).append(":")
                    .append(incidence.getPrioridad().getId());
            fields.add(IncidenciaFieldsLuceneDocument.PRIORITY_ID.name());
        }

        if (incidence.getTrabajo() != null && incidence.getTrabajo().getId() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.JOB_ID.name()).append(":").append(incidence.getTrabajo().getId());
            fields.add(IncidenciaFieldsLuceneDocument.JOB_ID.name());
        }

        if (incidence.getFiltroAtributos() != null && incidence.getFiltroAtributos().getAtributo() != null
                && incidence.getFiltroAtributos().getAtributo().getId() != null) {
            queryString.append(TOKEN_AND).append(ATTR.name()).append("_").append(incidence.getFiltroAtributos().getAtributo().getId()).append(":")
                    .append(incidence.getFiltroAtributos().getTxtValor());
            fields.add(ATTR.name() + "_" + incidence.getFiltroAtributos().getAtributo().getId().toString());
        }

        if (incidence.getIncidencia() != null && incidence.getIncidencia().getAbonado() != null
                && incidence.getIncidencia().getAbonado().getId() != null) {
            queryString.append(TOKEN_AND).append(IncidenciaFieldsLuceneDocument.SUBSCRIBER_ID.name()).append(":")
                    .append(incidence.getIncidencia().getAbonado().getId());
            fields.add(IncidenciaFieldsLuceneDocument.SUBSCRIBER_ID.name());
        }

        return new LuceneQuery(fields, queryString.substring(TOKEN_AND.length()));
    }
}
