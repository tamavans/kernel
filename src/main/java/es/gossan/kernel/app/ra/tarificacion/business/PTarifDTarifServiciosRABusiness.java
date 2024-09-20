package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.PTarifDTarifServiciosRADTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.ra.tarificacion.mapper.PTarifDTarifServiciosRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PTarifDTarifServiciosRABusiness extends AdapterBasicBusiness<PTarifDTarifServiciosRADTO, PTarifDTarifServiciosRAMapper>
        implements IPTarifDTarifServiciosRABusiness {

    private static final long serialVersionUID = -4977401421750783207L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validarObligatorios(PTarifDTarifServiciosRADTO dto) throws RuleException, BusinessException, ApiException {
        List<PTarifDTarifServiciosRADTO> listDTO;

        if (dto.getPaqueteMKDTO().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        if (dto.getPlanTarifarioRADTO().getCodPlantarif() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        /*
         * Verifico que para un paquete sólo se tienen configurado un sólo descuento tarifario
         */
        listDTO = find(new PTarifDTarifServiciosRADTO(dto.getPaqueteMKDTO()));

        for (PTarifDTarifServiciosRADTO loopDTO : listDTO) {

            if (dto.getId() == null || dto.getId().compareTo(loopDTO.getId()) != 0) {
                if (!loopDTO.getPlanTarifarioRADTO().getCodPlantarif().equalsIgnoreCase(dto.getPlanTarifarioRADTO().getCodPlantarif())) {
                    throw new RuleException(
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MANAGER_PTARIF_DTARIF_SERVICIOS_UN_PLAN_TARIFARIO_POR_PAQUETE));
                }
            }
        }
    }

    @Override
    protected void beforeCreate(PTarifDTarifServiciosRADTO dto) throws RuleException, BusinessException, ApiException {
        // TODO Auto-generated method stub
        super.beforeCreate(dto);

        validarObligatorios(dto);
    }

    @Override
    protected void beforeModify(PTarifDTarifServiciosRADTO dto) throws RuleException, BusinessException, ApiException {
        // TODO Auto-generated method stub
        super.beforeModify(dto);

        validarObligatorios(dto);
    }
}