package es.gossan.kernel.app.bi.facturacion.business;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.bi.facturacion.mapper.ImpuestoBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ImpuestoBIBusiness extends AdapterBasicBusiness<ImpuestoBIDTO, ImpuestoBIMapper> implements IImpuestoBIBusiness {

    private static final long serialVersionUID = 6369479330993314307L;
    private static final Logger logger = LoggerFactory.getLogger(ImpuestoBIBusiness.class);

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public ImpuestoBIDTO obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodConcepto() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            List<ImpuestoBIDTO> l = getDao().obtenerImpuestoConcepto(dto);

            if (l != null && l.size() == 1) {
                return l.get(0);
            }

            if (l == null || l.isEmpty()) {
                logger.warn("El concepto no tiene impuesto asociado [" + dto.getCodConcepto() + "]");
                return null;
            }

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "Tiene más de un impuesto asociado [" + dto.getCodConcepto() + "]: " + l.size());
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodServicio() == null || dto.getCodCatImpositiva() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerImpuestoServicio(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

}
