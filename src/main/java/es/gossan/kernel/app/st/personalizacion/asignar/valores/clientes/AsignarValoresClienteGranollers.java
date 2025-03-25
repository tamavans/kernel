package es.gossan.kernel.app.st.personalizacion.asignar.valores.clientes;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.st.personalizacion.asignar.valores.IAsignarValoresEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignarValoresClienteGranollers implements IAsignarValoresEntidades<ClienteCCDTO> {

    @Override
    public void asignarValores(ClienteCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getTxtPasswordWeb()))
            dto.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));

        if (dto.getId() != null && StringUtils.isBlank(dto.getTxtUsuarioWeb()))
            dto.setTxtUsuarioWeb(dto.getTxtIndfiscal());
    }
}
