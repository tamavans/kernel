package es.gossan.kernel.system.lucene.business;

import java.text.SimpleDateFormat;

import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.lucene.GosLuCliente;
import es.gossan.common.utils.Constantes;

public enum LuceneParserCustomer {
    get;

    private static Logger logger = LoggerFactory.getLogger(LuceneParserCustomer.class);

    private SimpleDateFormat dateFormat = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);

    public Document documentFrom(ClienteCCDTO customer) {

        Document document = new Document();

        document.add(new StringField(GosLuCliente.COD_CLIENTE.getValue(), String.valueOf(customer.getCodCliente()), Field.Store.YES));

        document.add(new TextField(GosLuCliente.NOMBRE.getValue(), StringUtils.isBlank(customer.getTxtNombre()) ? "" : customer.getTxtNombre(),
                Field.Store.YES));
        document.add(new TextField(GosLuCliente.PRIMER_APELLIDO.getValue(),
                StringUtils.isBlank(customer.getTxtApellido()) ? "" : customer.getTxtApellido(), Field.Store.YES));
        document.add(new TextField(GosLuCliente.SEGUNDO_APELLIDO.getValue(),
                StringUtils.isBlank(customer.getTxtLastApellido()) ? "" : customer.getTxtLastApellido(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.EMAIL.getValue(),
                StringUtils.isBlank(customer.getTxtEmail()) ? "" : customer.getTxtEmail().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.DNI.getValue(),
                StringUtils.isBlank(customer.getTxtIndfiscal()) ? "" : customer.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.NIF.getValue(),
                StringUtils.isBlank(customer.getTxtIndfiscal()) ? "" : customer.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.CIF.getValue(),
                StringUtils.isBlank(customer.getTxtIndfiscal()) ? "" : customer.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.FAX.getValue(),
                StringUtils.isBlank(customer.getTxtNumfax()) ? "" : customer.getTxtNumfax().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.TELEFONO.getValue(),
                StringUtils.isBlank(customer.getTxtNumtelf1()) ? "" : customer.getTxtNumtelf1().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.TELEFONO_SECUNDARIO.getValue(),
                StringUtils.isBlank(customer.getTxtNumtelf2()) ? "" : customer.getTxtNumtelf2().toLowerCase(), Field.Store.YES));
        document.add(new TextField(GosLuCliente.OBSERVACIONES.getValue(),
                StringUtils.isBlank(customer.getTxtObservaciones()) ? "" : customer.getTxtObservaciones(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.FECHA_ALTA.getValue(),
                customer.getFecAlta() != null ? dateFormat.format(customer.getFecAlta()) : "", Field.Store.YES));
        document.add(new StringField(GosLuCliente.FECHA_BAJA.getValue(),
                customer.getFecBaja() != null ? dateFormat.format(customer.getFecBaja()) : "", Field.Store.YES));
        document.add(new StringField(GosLuCliente.DOMAIN.getValue(), customer.getDomain() != null ? String.valueOf(customer.getDomain()) : "",
                Field.Store.YES));

        document.add(new StringField(GosLuCliente.COD_CLIENTE_PADRE.getValue(),
                customer.getCodClienteP() != null ? String.valueOf(customer.getCodClienteP()) : "", Field.Store.YES));

        addAddress(customer, document);

        addSubscriber(customer, document);

        addArticle(customer, document);

        return document;
    }

    private void addArticle(ClienteCCDTO customer, Document document) {
        if (customer.getArticulos() != null && !customer.getArticulos().isEmpty()) {
            for (IVStocksAtributosCCDTO ele : customer.getArticulos()) {
                document.add(new TextField(GosLuCliente.ARTICULOS.getValue(), StringUtils.isBlank(ele.getTxtAtributo()) ? "" : ele.getTxtAtributo(),
                        Field.Store.YES));
            }
        }
        if (customer.getArticulosAbonados() != null && !customer.getArticulosAbonados().isEmpty()) {
            for (AbonadoArticuloCCDTO ele : customer.getArticulosAbonados()) {
                if (ele != null) { // el listado puede ser null debido al mapping, solo pasará si num_serie y ref_aticulos es null
                    document.add(new StringField(GosLuCliente.NUM_SERIE.getValue(),
                            StringUtils.isBlank(ele.getNumSerie()) ? "" : ele.getNumSerie().toLowerCase(), Field.Store.YES));

                    document.add(new StringField(GosLuCliente.REF_ARTICULO.getValue(),
                            StringUtils.isBlank(ele.getRefArticulo()) ? "" : ele.getRefArticulo().toLowerCase(), Field.Store.YES));
                }
            }
        }
    }

    private void addSubscriber(ClienteCCDTO customer, Document document) {
        if (customer.getAbonados() != null && !customer.getAbonados().isEmpty()) {
            for (AbonadosCCDTO ele : customer.getAbonados()) {
                document.add(new StringField(GosLuCliente.TERMINAL.getValue(),
                        StringUtils.isBlank(ele.getTxtTerminal()) ? "" : ele.getTxtTerminal().toLowerCase(), Field.Store.YES));
            }
        }
    }

    private void addAddress(ClienteCCDTO customer, Document document) {
        if (customer.getDirecciones() != null && !customer.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO dircli : customer.getDirecciones()) {
                if (dircli.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.INSTALACION.getValue()) {
                    document.add(new TextField(GosLuCliente.CALLE.getValue(),
                            !StringUtils.isBlank(dircli.getDireccion().getTxtFormatoCalle()) ? dircli.getDireccion().getTxtFormatoCalle() : "",
                            Field.Store.YES));
                    document.add(new StringField(GosLuCliente.COD_POSTAL.getValue(),
                            StringUtils.isBlank(dircli.getDireccion().getCodPostal()) ? "" : dircli.getDireccion().getCodPostal(), Field.Store.YES));
                }
            }
        }
    }

    public ClienteCCDTO customerFrom(Document documento) {
        ClienteCCDTO cliente = new ClienteCCDTO();
        String value = "";

        try {
            value = documento.get(GosLuCliente.COD_CLIENTE.getValue());
            cliente.setCodCliente(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (NumberFormatException nfe) {
            logger.error(nfe.getMessage(), nfe);
        }

        value = documento.get(GosLuCliente.CIF.getValue());
        cliente.setTxtIndfiscal(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.EMAIL.getValue());
        cliente.setTxtEmail(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.FAX.getValue());
        cliente.setTxtNumfax(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.TELEFONO.getValue());
        cliente.setTxtNumtelf1(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.TELEFONO_SECUNDARIO.getValue());
        cliente.setTxtNumtelf2(StringUtils.isBlank(value) ? null : value);
        try {
            value = documento.get(GosLuCliente.FECHA_ALTA.getValue());
            cliente.setFecAlta(StringUtils.isBlank(value) ? null : dateFormat.parse(value));
        } catch (Throwable e) {
            logger.error(e.getMessage(), e);
        }
        try {
            value = documento.get(GosLuCliente.FECHA_BAJA.getValue());
            cliente.setFecBaja(StringUtils.isBlank(value) ? null : dateFormat.parse(value));
        } catch (java.text.ParseException e) {
            logger.error(e.getMessage(), e);
        }

        value = documento.get(GosLuCliente.NOMBRE.getValue());
        cliente.setTxtNombre(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.OBSERVACIONES.getValue());
        cliente.setTxtObservaciones(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.PRIMER_APELLIDO.getValue());
        cliente.setTxtApellido(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.SEGUNDO_APELLIDO.getValue());
        cliente.setTxtLastApellido(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.DOMAIN.getValue());
        try {
            cliente.setDomain(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            cliente.setDomain(null);
        }

        value = documento.get(GosLuCliente.COD_CLIENTE_PADRE.getValue());
        try {
            cliente.setCodClienteP(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            cliente.setDomain(null);
        }

        value = documento.get(GosLuCliente.CALLE.getValue());
        if (!StringUtils.isBlank(value)) {
            cliente.setDireccion(new DireccionCCDTO());
            cliente.getDireccion().setTxtFormatoCalle(value);
            value = documento.get(GosLuCliente.COD_POSTAL.getValue());
            if (!StringUtils.isBlank(value)) {
                cliente.getDireccion().setCodPostal(value);
            }
        }

        return cliente;
    }
}
