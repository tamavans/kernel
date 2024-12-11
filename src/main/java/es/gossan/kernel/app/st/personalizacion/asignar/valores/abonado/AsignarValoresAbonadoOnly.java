package es.gossan.kernel.app.st.personalizacion.asignar.valores.abonado;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.kernel.app.mk.business.IPaquetesMKBusiness;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.AsignarValoresEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("asignarValoresAbonadoOnly")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignarValoresAbonadoOnly implements AsignarValoresEntidades<AbonadosCCDTO> {

    private IParamGSBusiness paramGSBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;

    @Override
    public void asignarValores(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto != null) {
            autocompletarTxtTerminal(dto);
        }
    }

    private void autocompletarTxtTerminal(AbonadosCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (StringUtils.isNotBlank(dto.getTxtTerminal()) || dto.getPaquete() == null) {
            return;
        }

        PaquetesMKDTO paquete = paquetesMKBusiness.findById(dto.getPaquete());
        Long codProducto = paquete.getProducto().getId();
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TXT_TERMINAL_AUTOCOMPLETABLE_POR_COD_PRODUCTO);

        if (param == null) {
            return;
        }

        List<String> valoresParametro = getValorParametro(param);

        if (valoresParametro.contains(codProducto.toString())) {
            dto.setTxtTerminal(dto.getCliente().getCodCliente() + "_" + System.currentTimeMillis());
        }
    }

    private List<String> getValorParametro(ParamGSDTO param) {

        if (param.getValorMultiple() != null) {
            return Arrays.asList(param.getValorMultiple());
        }

        if (param.getValor() != null) {
            return Arrays.stream(param.getValor().split(",")) //
                    .map(String::trim).toList();
        }
        return Collections.emptyList();
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }
}
