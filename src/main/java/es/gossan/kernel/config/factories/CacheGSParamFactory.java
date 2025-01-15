package es.gossan.kernel.config.factories;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.system.param.business.CacheGSParamService;
import es.gossan.kernel.system.param.business.CacheGSParamServiceImpl;
import es.gossan.kernel.system.param.mapper.ParamGSMapper;

public class CacheGSParamFactory {

    private static final Logger logger = LoggerFactory.getLogger(CacheGSParamFactory.class);

    private IContextApp contextApp;

    private static final Map<ConnectionProfileEnum, CacheGSParamService> cacheParametersByProfile;

    static {
        cacheParametersByProfile = new TreeMap<>();
    }

    public CacheGSParamService instanceCacheOfSession() {
        CacheGSParamService cache = null;

        ConnectionProfileEnum profile = contextApp.getProfile();
        cache = cacheParametersByProfile.get(profile);
        if (cache == null) {
            cache = new CacheGSParamServiceImpl(load());
            cacheParametersByProfile.put(profile, cache);
        }

        return cache;
    }

    private Map<String, ParamGSDTO> load() {
        TreeMap<String, ParamGSDTO> map = new TreeMap<>();

        try {
            ParamGSMapper paramGSDAO = contextApp.getBean("paramGSDAO", ParamGSMapper.class);

            List<ParamGSDTO> list = paramGSDAO.getAll();
            for (ParamGSDTO item : list)
                map.put(item.getKey(), item);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return map;
    }

    public void refresh() {
        cacheParametersByProfile.remove(contextApp.getProfile());
        cacheParametersByProfile.put(contextApp.getProfile(), new CacheGSParamServiceImpl(load()));
    }

    @Autowired
    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

}
