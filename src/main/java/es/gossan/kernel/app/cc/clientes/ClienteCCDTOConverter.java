package es.gossan.kernel.app.cc.clientes;

import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.utils.formatters.DireccionFormatter;
import es.gossan.kernel.app.bi.facturacion.business.IndicadorActuacion;
import es.gossan.kernel.app.ge.direccion.business.ITipoCalleCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component
@RequestScope
@Lazy
class ClienteCCDTOConverter implements IClienteCCDTOConverter {

    protected IUtilsMessages utilsMessages;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    @Autowired
    public ClienteCCDTOConverter(//
            IUtilsMessages utilsMessages, //
            ITipoCalleCCBusiness tipoCalleCCBusiness, //
            IParamGSBusiness paramGSBusiness //
    ) {
        this.utilsMessages = utilsMessages;
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
        this.paramGSBusiness = paramGSBusiness;
    }

    @Override
    public ClientesBIDTO toBIDTO(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        Long vNumDiasVenc;

        ClientesBIDTO cliBI = new ClientesBIDTO();
        cliBI.setCodCliente(dto.getId());
        cliBI.setAgrupacion(dto.getAgrupacion());
        cliBI.setCatCliente(dto.getCatCliente());
        cliBI.setCatImpositiva(dto.getCatImpositiva());
        cliBI.setCodClienteP(dto.getCodClienteP());
        cliBI.setCodTipcliente(dto.getCodTipcliente());
        cliBI.setNumSerie(dto.getNumSerie());

        cliBI.setCiclo(dto.getCiclo());

        cliBI.setGrpImpresion(dto.getGrpImpresion());
        cliBI.setTipoImpresion(dto.getTipoImpresion());

        cliBI.setFormapago(dto.getFormapago());
        cliBI.setTxtNumformatopago(dto.getTxtNumformatopago());
        cliBI.setIndActuacion(IndicadorActuacion.ALTA_CLIENTE.getValue());
        cliBI.setIndAlta(StringUtils.isBlank(dto.getTxtTitular()) ? 0 : 2);
        cliBI.setIndFacturable(dto.getIndFacturable());
        cliBI.setIndFacturado(0l);

        if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_NUM_DIASVENC_LIBRE) != null) {
            try {
                vNumDiasVenc = Long.parseLong(dto.getNumDiasvenc());
            } catch (java.lang.NumberFormatException e) {
                vNumDiasVenc = 1l;
            }

            if (vNumDiasVenc < 0) {
                vNumDiasVenc = -1l;
            } else if (vNumDiasVenc == 0) {
                vNumDiasVenc = 1l;
            }

            cliBI.setNumDiasvenc(vNumDiasVenc);
        } else {
            if (StringUtils.equalsIgnoreCase(dto.getNumDiasvenc(), "-1")) {
                cliBI.setNumDiasvenc(-1l);
            } else {
                cliBI.setNumDiasvenc(1l);
            }
        }

        if (dto.getDireccion() == null) {
            Optional<DireccionClienteCCDTO> direccionFacturacionCliente = dto.getDirecciones().stream().filter(direccionCliente -> direccionCliente
                    .getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()).findFirst();

            if (direccionFacturacionCliente.isPresent()) {
                dto.setDireccion(direccionFacturacionCliente.get().getDireccion());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Cliente sin dirección de facturación");
            }
        }

        cliBI.setCodPostal(dto.getDireccion().getCodPostal());
        cliBI.setLocalidad(dto.getDireccion().getLocalidad());
        // ojo tipo calle no tiene xq venir actualizadooo buscar en bbdd y listo.
        dto.getDireccion().setTipoCalle(tipoCalleCCBusiness.findById(dto.getDireccion().getTipoCalle()));

        cliBI.setTxtCalle(StringUtils.trim(
                DireccionFormatter.generarCalle(dto.getDireccion(), utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE))));

        cliBI.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        cliBI.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        cliBI.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        cliBI.setTxtIndfiscal(StringUtils.trim(dto.getTxtIndfiscal()));

        return cliBI;
    }
}
