package es.gossan.kernel.app.ge.query.business;

import es.gossan.common.dto.app.ge.query.QueryGEDTO;
import es.gossan.common.dto.app.ge.query.QueryInfoDTO;

public interface QueryExcuteListener {

    void processResult(QueryGEDTO info, QueryInfoDTO dto, int estado);

    default void stopAction() {
    };

}
