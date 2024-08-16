package es.gossan.kernel.app.re.informes.business;

import java.util.List;

import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.kernel.app.re.informes.mapper.InformesREMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IInformesREBusiness extends IBasicBusiness<InformesREDTO, InformesREMapper> {

    void anadirPermiso(InformesREDTO dto) throws RuleException, BusinessException;

    void eliminarPermiso(InformesREDTO dto) throws RuleException, BusinessException;

    List<String> listarPermisos() throws BusinessException;
}
