
package es.gossan.kernel.system.param.business;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import es.gossan.common.dto.app.gs.param.ParamGSDTO;

public interface CacheGSParamService extends Serializable {

    Optional<ParamGSDTO> getParam(String paramId);

    void setParam(ParamGSDTO value);

    List<ParamGSDTO> getAll();

}
