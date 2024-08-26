package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;
import es.gossan.common.dto.app.ra.tarificacion.RedondeoRADTO;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.AsigImportesRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsigImportesRABusiness extends AdapterBasicBusiness<AsigImportesRADTO, AsigImportesRAMapper> implements IAsigImportesRABusiness {

    private static final long serialVersionUID = -5625073431194311750L;

    private IRedondeoRABusiness redondeoRABusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws BusinessException {
        List<AsigImportesRADTO> list = null;
        try {
            list = getDao().findExportar(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return list;
    }

    public void modifyAll(List<AsigImportesRADTO> dtoList) throws BusinessException, RuleException, ApiException {
        if (dtoList != null && !dtoList.isEmpty()) {
            for (AsigImportesRADTO imp : dtoList) {
                try {
                    this.doModify(imp);
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
                if (imp.getRedondeo() != null && Boolean.FALSE.equals(imp.getRedondeo().getValue())
                        && imp.getRedondeo().getDto().getImpEstablecimiento() != null) {
                    imp.getRedondeo().setValue(Boolean.TRUE);

                    if (imp.getRedondeo().getDto().getImpGenerico() == null) {
                        redondeoRABusiness.modify(imp.getRedondeo().getDto());
                    } else {
                        if (!imp.getRedondeo().getDto().getImpGenerico().equals(imp.getRedondeo().getDto().getImpEstablecimiento())) {
                            RedondeoRADTO r = new RedondeoRADTO();
                            try {
                                BeanUtils.copyProperties(r, imp.getRedondeo().getDto());
                            } catch (Exception e) {
                                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e,
                                        "### Error Al modificar el importe : " + UtilsEnum.instance.toStringObject(imp));
                            }
                            r.setTarifa(imp.getTarifa());
                            redondeoRABusiness.create(r);
                        }
                    }
                }
            }

            LogCCDTO logDTO = new LogCCDTO();
            logDTO.setCodAbonado(null);
            logDTO.setCodCliente(null);
            logDTO.setDescription("PT [" + dtoList.get(0).getPlantarif().getCodPlantarif() + "] ");
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.EDITAR_PLAN_TARIFARIO.name());
            logDTO.setClass(AsigImportesRABusiness.class);
            logCCBusiness.create(logDTO);

        }
    }

    public void setRedondeoRABusiness(IRedondeoRABusiness redondeoRABusiness) {
        this.redondeoRABusiness = redondeoRABusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }
}