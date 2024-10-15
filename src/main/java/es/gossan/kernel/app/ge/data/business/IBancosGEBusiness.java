package es.gossan.kernel.app.ge.data.business;

import es.gossan.common.dto.app.ge.BancosGEDTO;
import es.gossan.kernel.app.ge.data.mapper.BancosGEMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IBancosGEBusiness extends IBasicBusiness<BancosGEDTO, BancosGEMapper> {

    String calcularCodigoBanco(String iban) throws RuleException;
}