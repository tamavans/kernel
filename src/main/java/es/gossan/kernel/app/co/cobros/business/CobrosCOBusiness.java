package es.gossan.kernel.app.co.cobros.business;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CobroCODTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoEnum;
import es.gossan.common.dto.app.co.cobros.ResponseCobroCODTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;

public class CobrosCOBusiness implements ICobrosCOBusiness {

    private static final Logger logger = LoggerFactory.getLogger(CobrosCOBusiness.class);

    private IUtilsMessages utilsMessages;
    private IFormasPagoCOBusiness formasPagoCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IRedSysBusiness redSysBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IMailBusiness mailBusiness;

    @Override
    public void chargesCreditCard(CobroCODTO cobro) throws BusinessException, RuleException, ApiException {
        List<ResponseCobroCODTO> listErrorChargeCreditCard = new ArrayList<>();
        List<FormaPagoCODTO> listFormaPago = null;
        List<CarteraCODTO> listCartera = null;
        ResponseCobroCODTO errorChargeCreditCard = null;
        FormaPagoCODTO formaPago = null;

        if (cobro.getCodFormaPago() != null) {
            formaPago = new FormaPagoCODTO(cobro.getCodFormaPago());
        } else {
            formaPago = new FormaPagoCODTO();
        }

        formaPago.setIndTipo(FormaPagoEnum.TARJETA);

        listFormaPago = formasPagoCOBusiness.find(formaPago);

        for (FormaPagoCODTO formaPagoLoop : listFormaPago) {
            listCartera = carteraCOBusiness.cargoEnTarjeta(CarteraCODTO.builder().indFormapago(formaPagoLoop.getId()).build());

            for (CarteraCODTO carteraLoop : listCartera) {
                try {
                    redSysBusiness.sendCharge(carteraLoop);
                    payDebt(carteraLoop);
                    errorChargeCreditCard = new ResponseCobroCODTO();
                    errorChargeCreditCard.setDeuda(carteraLoop.getFactura().getNumFactura());
                    errorChargeCreditCard.setMensaje(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS));
                    listErrorChargeCreditCard.add(errorChargeCreditCard);
                } catch (RuleException ex) {
                    errorChargeCreditCard = new ResponseCobroCODTO();
                    errorChargeCreditCard.setDeuda(carteraLoop.getFactura().getNumFactura());
                    errorChargeCreditCard.setMensaje(ex.getMessage());
                    listErrorChargeCreditCard.add(errorChargeCreditCard);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    errorChargeCreditCard = new ResponseCobroCODTO();
                    errorChargeCreditCard.setDeuda(carteraLoop.getFactura().getNumFactura());
                    errorChargeCreditCard.setMensaje(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGO_EN_TARJETA_ERROR_GENERICO));
                    listErrorChargeCreditCard.add(errorChargeCreditCard);
                }
            }
        }

        avisarPorMail(cobro.getEmailNotificacion(), listErrorChargeCreditCard);
    }

    private void payDebt(CarteraCODTO cartera) throws BusinessException, RuleException, ApiException {
        CollectionsCODTO collections = null;
        Long codIntroCartera = null;

        collections = new CollectionsCODTO();
        collections.setCodIntroCartera(cartera.getId());
        collections.setImporte(cartera.getImpDebe());
        collections.setCodRemesa(cartera.getId());
        collections.setCodCliente(cartera.getCodCliente());
        collections.setCodProceso(CodigoProcesoPagoEnum.PAGO_TARJETA.getValue());

        collections.setCodFormaPago(cartera.getIndFormapago());
        collections.setTxtFormaPago(cartera.getTxtNumformatopago());
        if (cartera.getFactura() != null) {
            collections.setNumfactinterno(cartera.getFactura().getId());
            collections.setNumFact(cartera.getFactura().getNumFactura());
        }
        collections.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
        collections.setFecCargo(new Date());
        collections.setFecIntro(new Date());
        collections.setRealizaPago(3);

        codIntroCartera = collectionCOBusiness.vfnPagos(collections);
        if (codIntroCartera == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGO_EN_TARJETA_ERROR_PAGO_EN_GOSSAN));
        }
    }

    private void avisarPorMail(String emails, List<ResponseCobroCODTO> listadoErrores) throws BusinessException, ApiException, RuleException {
        try {
            MailDTO mail = null;
            String[] listMail = null;
            Map<String, String> param = null;
            StringBuilder sbuild = null;

            if (StringUtils.isBlank(emails)) {
                return;
            }

            mail = new MailDTO();
            mail.setTemplate(new FileDTO(Constantes.Mail.Templates.TEMPLATE_DISK_NOTIFICACION_CLIENTE));
            mail.setSubject("Proceso cargos en tarjeta finalizado");

            listMail = UtilsEnum.instance.tokenizer(emails);
            if (listMail != null && listMail.length > 0) {
                mail.setMails(new ArrayList<>());
                for (String sm : listMail) {
                    if (EmailValidator.instance.validarMail(sm)) {
                        mail.getMails().add(sm);
                    }
                }
            }

            sbuild = new StringBuilder();
            if (listadoErrores != null && !listadoErrores.isEmpty()) {
                sbuild.append("<br/> Cargos realizados: <br />\n");
                for (ResponseCobroCODTO it : listadoErrores) {
                    sbuild.append(">>>> [Deuda: ").append(it.getDeuda()).append("] [Mensaje: ").append(it.getMensaje()).append("]  <br />\n");
                }
            } else {
                sbuild.append("No se ha realizado ningún cargo.");
            }

            param = new HashMap<>();
            param.put("resumen", sbuild.toString());
            param.put("proceso", "GOSBILLING CARGOS EN TARJETA");

            mail.setParamsTemplate(param);

            mailBusiness.configFromSystem();
            mailBusiness.sendMail(mail);
        } catch (Exception ex) {
            // No queremos que se pare el proceso si hay una mala configuración del email
            // Hay que tener en cuenta que esto solo es un error de notificación, el proceso ha ido OK
            logger.error(ex.getMessage(), ex);
        }
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setFormasPagoCOBusiness(IFormasPagoCOBusiness formasPagoCOBusiness) {
        this.formasPagoCOBusiness = formasPagoCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setRedSysBusiness(IRedSysBusiness redSysBusiness) {
        this.redSysBusiness = redSysBusiness;
    }

    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }
}
