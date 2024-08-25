package es.gossan.kernel.app.ra.tarificacion.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.ra.tarificacion.mapper.DescuLlamadaMKRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DescuLlamadaMKRABusiness extends AdapterBasicBusiness<DescuLlamadaMKRADTO, DescuLlamadaMKRAMapper> implements IDescuLlamadaMKRABusiness {

    private static final long serialVersionUID = -2818739089254736061L;

    private IBolsasMKRABusiness bolsasMKRABusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(DescuLlamadaMKRADTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getImpEstablecimiento() == null || dto.getImpEstablecimiento().doubleValue() < 0) {
            dto.setImpEstablecimiento(0d);
        }

        if (dto.getTipValor() == null || dto.getTipValor().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        // el tipo 9 aplica el importe el resto de tipos que tienen bolsa no lo hacen
        if (dto.getTipValor().getIndBolsa() != null && dto.getTipValor().getIndBolsa().intValue() == 1
                && dto.getTipValor().getId().longValue() != 9) {
            dto.setImpDescuento(0d);
        }

        if (dto.getBolsa() != null && dto.getBolsa().getId() == null) {
            if ((dto.getBolsa().getNumMinutos() != null && dto.getBolsa().getNumMinutos().longValue() > 0)
                    || (dto.getBolsa().getImpConsumoMinimo() != null && dto.getBolsa().getImpConsumoMinimo().doubleValue() > 0)) {
                bolsasMKRABusiness.create(dto.getBolsa());
            }
        }
    }

    @Override
    public List<String> obtenerPrefijos() throws BusinessException {
        try {
            return getDao().obtenerPrefijos();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setBolsasMKRABusiness(IBolsasMKRABusiness bolsasMKRABusiness) {
        this.bolsasMKRABusiness = bolsasMKRABusiness;
    }
}