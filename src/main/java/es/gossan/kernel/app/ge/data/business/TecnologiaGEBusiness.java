package es.gossan.kernel.app.ge.data.business;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.ge.TecnologiaAtributoGEDTO;
import es.gossan.common.dto.app.ge.TecnologiaGEDTO;
import es.gossan.kernel.app.ge.data.mapper.TecnologiaGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TecnologiaGEBusiness extends AdapterBasicBusiness<TecnologiaGEDTO, TecnologiaGEMapper> implements ITecnologiaGEBusiness {

    private static final long serialVersionUID = 3732814393709601978L;

    private ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void afterCreate(TecnologiaGEDTO dto, TecnologiaGEDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (AtributosDTO atr : dto.getAtributos()) {
                tecnologiaAtributoGEBusiness.create(new TecnologiaAtributoGEDTO(created.getId(), atr.getId()));
            }
        }
    }

    @Override
    protected void beforeDelete(TecnologiaGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        tecnologiaAtributoGEBusiness.delete(TecnologiaAtributoGEDTO.builder().codTecnologia(dto.getId()).build());

    }

    @Override
    protected void afterModify(TecnologiaGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        tecnologiaAtributoGEBusiness.delete(TecnologiaAtributoGEDTO.builder().codTecnologia(dto.getId()).build());

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (AtributosDTO atr : dto.getAtributos()) {
                tecnologiaAtributoGEBusiness.create(TecnologiaAtributoGEDTO.builder().id(dto.getId()).codAtributo(atr.getId()).build());
            }
        }
    }

    public void setTecnologiaAtributoGEBusiness(ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness) {
        this.tecnologiaAtributoGEBusiness = tecnologiaAtributoGEBusiness;
    }
}
