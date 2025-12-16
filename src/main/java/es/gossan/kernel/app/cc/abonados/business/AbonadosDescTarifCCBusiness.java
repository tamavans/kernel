package es.gossan.kernel.app.cc.abonados.business;

import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosDescTarifCCDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosDescTarifCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadosDescTarifCCBusiness extends AdapterBasicBusiness<AbonadosDescTarifCCDTO, AbonadosDescTarifCCMapper>
        implements IAbonadosDescTarifCCBusiness {

    private static final long serialVersionUID = 8009382843768900923L;

    private static final String ABONADO = "abonado";
    private static final String ABONADO_ID = "abonado.id";
    private static final String ABONADO_FEC_DESDE = "abonado.fecDesde";
    private static final String ABONADO_COD_SEC = "abonado.codSec";
    private static final String DESCUENTO = "descuento";
    private static final String DESCUENTO_ID = "descuento.id";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected AbonadosDescTarifCCDTO doModify(AbonadosDescTarifCCDTO dto) throws BusinessInternalException {
        AbonadosDescTarifCCDTO original = doFindById(dto);
        if (!original.equalsProperties(dto)) {
            return super.doModify(dto);
        }
        return dto;
    }

    @Override
    public List<Long> descuentosPorFechas(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getAbonado() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO);

        if (dto.getAbonado().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_ID);

        if (dto.getAbonado().getFecDesde() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_FEC_DESDE);

        try {
            return getDao().descuentosPorFechas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<AbonadosDescTarifCCDTO> obtenerDescuentosAbonado(AbonadosDescTarifCCDTO dto) throws BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getAbonado() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO);

        if (dto.getAbonado().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_ID);

        try {
            return getDao().obtenerDescuentosAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void beforeDelete(AbonadosDescTarifCCDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getAbonado() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO);

        if (dto.getAbonado().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_ID);

        if (dto.getAbonado().getCodSec() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, ABONADO_COD_SEC);

        if (dto.getDescuento() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, DESCUENTO);

        if (dto.getDescuento().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_ABONADOS_DESC_TARIF_CC_BUSINESS, GenericErrorEnum.ERROR_0002, DESCUENTO_ID);
    }
}