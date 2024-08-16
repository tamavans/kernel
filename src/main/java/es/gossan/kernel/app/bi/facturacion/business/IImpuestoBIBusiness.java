package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.common.dto.app.bi.facturacion.ImpuestoBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ImpuestoBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IImpuestoBIBusiness extends IBasicBusiness<ImpuestoBIDTO, ImpuestoBIMapper> {

    ImpuestoBIDTO obtenerImpuestoConcepto(ImpuestoBIDTO dto) throws BusinessException;

    Double obtenerImpuestoServicio(ImpuestoBIDTO dto) throws BusinessException;
}