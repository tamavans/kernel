package es.gossan.kernel.app.cc.clientes;

import java.util.Optional;

import org.apache.commons.lang3.StringUtils;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.utils.formatters.DireccionFormatter;
import es.gossan.kernel.app.bi.facturacion.business.IndicadorActuacion;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

class ClienteCCDTOConverter implements IClienteCCDTOConverter {

    protected IUtilsMessages utilsMessages;

    @Override
    public ClientesBIDTO toBIDTO(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {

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

        cliBI.setNumDiasvenc(Long.parseLong(dto.getNumDiasvenc()));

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

        cliBI.setTxtCalle(formatearDireccion(dto));

        cliBI.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        cliBI.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        cliBI.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        cliBI.setTxtIndfiscal(StringUtils.trim(dto.getTxtIndfiscal()));

        return cliBI;
    }

    private String formatearDireccion(ClienteCCDTO dto) {
        return StringUtils.trim( //
                DireccionFormatter.generarCalle(dto.getDireccion(), //
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE)));
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
