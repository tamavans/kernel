package es.gossan.kernel.app.ra.llamadas.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.BolsasMinutosRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BolsasMinutosRABusiness extends AdapterBasicBusiness<BolsasMinutosRADTO, BolsasMinutosRAMapper> implements IBolsasMinutosRABusiness {

    private static final long serialVersionUID = -2667253069833636161L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void cambiarAbonadoCliente(BolsasMinutosRADTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void afterFind(List<BolsasMinutosRADTO> list, BolsasMinutosRADTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);
        if (list != null && !list.isEmpty()) {
            for (BolsasMinutosRADTO b : list) {
                b.setIndTipo(b.getNumMinutoslibresInicial() != null && b.getNumMinutoslibresInicial().longValue() > 100000 ? 1 : 0);
                // condicion compartida en LlamadasAccion - area cliente.
            }
        }
    }
}