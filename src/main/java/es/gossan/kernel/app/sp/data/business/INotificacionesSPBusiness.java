package es.gossan.kernel.app.sp.data.business;

import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;
import es.gossan.kernel.app.sp.data.mapper.NotificacionesSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface INotificacionesSPBusiness extends IBasicBusiness<NotificacionesSPDTO, NotificacionesSPMapper> {

    NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) throws BusinessException;

}
