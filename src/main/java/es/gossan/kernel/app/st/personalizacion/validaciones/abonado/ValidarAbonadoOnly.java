package es.gossan.kernel.app.st.personalizacion.validaciones.abonado;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Component("validarAbonadoOnly")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ValidarAbonadoOnly implements ValidarEntidades<AbonadosCCDTO> {

    private static final int ATRIBUTO_COMERCIAL = 12;
    private static final int SERVICIO_BONIFICACION = 31;
    private static final int ARTICULO_ = 10004; // pendiente ver???

    protected IUtilsMessages utilsMessages;

    @Override
    public void validar(AbonadosCCDTO dto) throws RuleException {
        if (dto != null) {
            // validarFechaPermanencia(dto);
            validarComercial(dto);
            validarFechaHastaBonificacion(dto);
            validarArticulo(dto);
        }
    }

    private void validarArticulo(AbonadosCCDTO dto) throws RuleException {
        if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            for (AbonadoArticuloCCDTO item : dto.getArticulos()) {
                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId() == ARTICULO_) {
                    if (!StringUtils.isBlank(item.getNumSerie()) && validarIP(item.getNumSerie())) {
                        throw new RuleException(FinalKeyPropertiesEnum.VE_ABONADO_ONLY_ARTICULO_IP);
                    }
                }
            }
        }
    }

    private boolean validarIP(String numSerie) {
        String[] ip = numSerie.split("\\.");
        boolean validar = false;
        if (ip.length == 4) {

            try {
                validar = true;
                for (int i = 0; i < 4 && validar; i++) {
                    validar = Integer.parseInt(ip[i]) < 256;
                }
            } catch (Exception e) {
                validar = false;
            }
        }
        return validar;

    }

    private void validarFechaHastaBonificacion(AbonadosCCDTO dto) throws RuleException {
        if (dto.getServicios() != null && !dto.getServicios().isEmpty()) {
            for (AbonadoServicioCCDTO item : dto.getServicios()) {
                if (item.getServicio() != null && item.getServicio().getId() == SERVICIO_BONIFICACION) {
                    if (item.getFecHasta() == null) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_ABONADO_ONLY_SERVICIO_BONIFICACION));
                    }
                    break;
                }
            }
        }
    }

    private void validarComercial(AbonadosCCDTO dto) throws RuleException {
        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (AbonadoAtributoCCDTO item : dto.getAtributos()) {
                if (item.getAtributo().getId() == ATRIBUTO_COMERCIAL) {
                    if (StringUtils.isBlank(item.getName())) {
                        item.setName("NO ASIGNADO");
                        item.setFecValor(new Date());
                    }
                    break;
                }
            }
        }
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
