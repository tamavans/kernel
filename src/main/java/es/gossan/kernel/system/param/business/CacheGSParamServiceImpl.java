
package es.gossan.kernel.system.param.business;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

import es.gossan.common.dto.app.gs.param.ParamGSDTO;

public class CacheGSParamServiceImpl implements CacheGSParamService {

    private static final long serialVersionUID = -8973681137374042379L;

    private Map<String, ParamGSDTO> cacheParams;

    public CacheGSParamServiceImpl(Map<String, ParamGSDTO> cacheParams) {
        this.cacheParams = cacheParams;
    }

    @Override
    public Optional<ParamGSDTO> getParam(String paramId) {
        if (cacheParams != null) {
            ParamGSDTO param = cacheParams.get(paramId);
            if (param != null)
                return Optional.of(of(param));
        }

        return Optional.empty();
    }

    @Override
    public void setParam(ParamGSDTO value) {
        if (cacheParams != null) {
            if (cacheParams.containsKey(value.getKey())) {
                cacheParams.replace(value.getKey(), of(value));
            } else {
                cacheParams.put(value.getKey(), of(value));
            }
        }
    }

    private ParamGSDTO of(ParamGSDTO cache) {
        ParamGSDTO copyParam = new ParamGSDTO();
        copyParam.setKey(cache.getKey());
        copyParam.setTipo(cache.getTipo());
        copyParam.setToken(cache.getToken());
        copyParam.setValor(cache.getValor());
        return copyParam;
    }

    @Override
    public List<ParamGSDTO> getAll() {
        List<ParamGSDTO> listParam = new ArrayList<>();

        for (Entry<String, ParamGSDTO> entry : cacheParams.entrySet()) {
            listParam.add(of(entry.getValue()));
        }

        return listParam;
    }

}
