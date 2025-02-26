package es.gossan.kernel.app.mk.business;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.mk.mapper.GRPServicioConceptoMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GRPServicioConceptoBusiness extends AdapterBasicBusiness<GRPServicioConceptoDTO, GRPServicioConceptoMapper>
        implements IGRPServicioConceptoBusiness {

    private static final long serialVersionUID = 2607739961964954031L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(GRPServicioConceptoDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        GRPServicioConceptoDTO filtro = obtenerIntervalo(dto);
        if (filtro != null) {
            if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), filtro.getFecDesde()) < 0) {
                // Si la fecha es inferior al intervalo
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(filtro.getFecDesde());
                gc.add(Calendar.DAY_OF_YEAR, -1);
                dto.setFecHasta(gc.getTime());
            } else {
                if (UtilsEnum.instance.compararFechas(dto.getFecDesde(), filtro.getFecHasta()) > 0) {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(dto.getFecDesde());
                    gc.add(Calendar.DAY_OF_YEAR, -1);

                    GRPServicioConceptoDTO sc = new GRPServicioConceptoDTO();
                    sc.setConcepto(dto.getConcepto());
                    sc.setFecHasta(gc.getTime());

                    try {
                        getDao().actualizarUltima(sc);
                    } catch (Exception ex) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
                    }
                } else {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_GRP_SERVICIO_CONCEPTO));
                }
            }
        }
    }

    @Override
    protected void beforeModify(GRPServicioConceptoDTO dto) throws RuleException, BusinessException, ApiException {
        dto.setId(0l);
        super.beforeModify(dto);
    }

    @Override
    protected void beforeDelete(GRPServicioConceptoDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
    }

    @Override
    public void delete(GRPServicioConceptoDTO dto) throws BusinessException, RuleException, ApiException {
        super.delete(dto);
        if ((dto.getConcepto() == null || dto.getConcepto().getId() == null)
                && (dto.getGrupoServicio() == null || dto.getGrupoServicio().getId() == null)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
    }

    @Override
    public GRPServicioConceptoDTO obtenerIntervalo(GRPServicioConceptoDTO dto) throws BusinessException {
        GRPServicioConceptoDTO ele = null;
        List<GRPServicioConceptoDTO> list = null;

        try {
            if (dto != null && dto.getConcepto() != null && dto.getConcepto().getId() != null) {
                list = getDao().obtenerIntervalo(dto);

                if (list != null && !list.isEmpty()) {
                    ele = list.get(0);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return ele;
    }
}