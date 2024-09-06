package es.gossan.kernel.app.ra.llamadas.business;

import java.util.List;

import es.gossan.kernel.app.ra.llamadas.mapper.CDRClaseRAMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ra.llamadas.CDRClaseCargarRADTO;
import es.gossan.common.dto.app.ra.llamadas.CDRClaseRADTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICDRClaseRABusiness extends IBasicBusiness<CDRClaseRADTO, CDRClaseRAMapper> {

    List<String> cargar(CDRClaseCargarRADTO dto) throws BusinessException;

}