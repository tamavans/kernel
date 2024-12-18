package es.gossan.kernel.core.mail.business.personalize;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.mail.InLineDTO;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaConceptoBIBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public class PersonalizeFacturaMailBusinessEstabanell implements IPersonalizeFacturaMailBusiness {

    private static final Logger logger = LoggerFactory.getLogger(PersonalizeFacturaMailBusinessEstabanell.class);

    private static final long COD_CONCEPTO_LLAMADAS = 2000L;

    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptosBIBusiness;

    private FacturaBIDTO factura;
    private Locale locale;

    public PersonalizeFacturaMailBusinessEstabanell(IClientesBIBusiness clientesBIBusiness, //
            IFacturaBIBusiness facturaBIBusiness, //
            IFacturaConceptoBIBusiness facturaConceptosBIBusiness, //
            FacturaBIDTO factura, //
            Locale locale) {

        super();

        this.clientesBIBusiness = clientesBIBusiness;
        this.facturaBIBusiness = facturaBIBusiness;
        this.facturaConceptosBIBusiness = facturaConceptosBIBusiness;

        this.factura = factura;
        this.locale = locale;
    }

    @Override
    public void updateParamsTemplate(Map<String, String> paramsTemplate) throws BusinessException, RuleException, ApiException {
        SimpleDateFormat formatMonthName = new SimpleDateFormat("MMMMM", locale);

        paramsTemplate.put("mes", StringUtils.capitalize(formatMonthName.format(factura.getFecEmision()).toLowerCase()));

        FacturaConceptoBIDTO facturaConceptoConsumoFiltro = new FacturaConceptoBIDTO();
        facturaConceptoConsumoFiltro.setFactura(new FacturaBIDTO(factura.getId()));
        facturaConceptoConsumoFiltro.setListConceptos(Arrays.asList(COD_CONCEPTO_LLAMADAS));
        List<FacturaConceptoBIDTO> listFacturasConceptoConsumo = facturaConceptosBIBusiness.find(facturaConceptoConsumoFiltro);

        Double importeConsumos = 0d;
        if (listFacturasConceptoConsumo != null) {
            for (FacturaConceptoBIDTO facturaConceptoConsumo : listFacturasConceptoConsumo) {
                if (facturaConceptoConsumo.getImpConcepto() != null) {
                    importeConsumos += facturaConceptoConsumo.getImpConcepto();
                }
            }
        }

        paramsTemplate.put("consumos", NumberFormat.getCurrencyInstance().format(importeConsumos));

        ClientesBIDTO clienteBI = null;

        if (factura.getCodCliente() != null) {
            ClientesBIDTO filterdto = new ClientesBIDTO(factura.getCodCliente());
            filterdto.setCodPeriodo(factura.getCodPeriodo());
            List<ClientesBIDTO> clientesbiList = clientesBIBusiness.find(filterdto);

            if (clientesbiList != null && clientesbiList.size() == 1) {
                clienteBI = clientesbiList.get(0);
            } else {
                clienteBI = clientesBIBusiness.findById(filterdto);
            }
        }

        String catCliente = StringUtils.EMPTY;
        if (clienteBI != null && clienteBI.getCatCliente() != null && clienteBI.getCatCliente().getId() != null) {
            catCliente = String.valueOf(clienteBI.getCatCliente().getId());
        }

        paramsTemplate.put("cat", catCliente);

        factura = facturaBIBusiness.findById(factura);

        paramsTemplate.put("direccion", factura.getTxtCalle());
        paramsTemplate.put("importe", NumberFormat.getCurrencyInstance().format(factura.getTotFactura()));
    }

    @Override
    public void updateInLine(List<InLineDTO> listInLine) throws BusinessException, RuleException, ApiException {
        try {
            listInLine.add(new InLineDTO("logo", Files.readAllBytes(Paths.get("/home/gossan/resources/impresion/MAIL/logoEstabanell.png"))));
            listInLine.add(new InLineDTO("PUAM_Cat", Files.readAllBytes(Paths.get("/home/gossan/resources/impresion/MAIL/PUAM_Cat.png"))));
            listInLine.add(new InLineDTO("PUAM_Cast", Files.readAllBytes(Paths.get("/home/gossan/resources/impresion/MAIL/PUAM_Cast.png"))));
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
    }
}
