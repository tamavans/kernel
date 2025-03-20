package es.gossan.kernel.app.it.verifactu.business;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFDTO;
import es.gossan.common.dto.app.it.verifactu.ModoTrabajoVFEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.it.verifactu.mapper.ModosTrabajoVFMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ModosTrabajoVFBusiness extends AdapterBasicBusiness<ModoTrabajoVFDTO, ModosTrabajoVFMapper> implements IModosTrabajoVFBusiness {

    private static final long serialVersionUID = 4049284219019096571L;

    private static final FSync<Long, ModoTrabajoVFDTO, ModoTrabajoVFDTO> createSync = new FSync<>();

    @Override
    public void init() {
        // No hacemos nada.
    }

    @Override
    public ModoTrabajoVFDTO modify(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public void delete(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        throw new BusinessException(BusinessErrorCode.METHOD_UNAVAILABLE);
    }

    @Override
    public ModoTrabajoVFDTO create(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0001);

        if (dto.getEmpresa() == null || dto.getEmpresa().getId() == null)
            throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_MODOS_TRABAJO_FIELD_EMPRESA);

        // Solo es posible crear una configuración al mismo tiempo para un emisor de factura.
        return createSync.execute(dto.getEmpresa().getId(), dto, super::create);
    }

    @Override
    protected void beforeCreate(ModoTrabajoVFDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        verify(dto);

        afterVerify(dto);
    }

    @Override
    protected ModoTrabajoVFDTO doCreate(ModoTrabajoVFDTO dto) throws BusinessInternalException {
        // Buscamos la última configuración del emisor de factura.
        ModoTrabajoVFDTO filter = new ModoTrabajoVFDTO();
        filter.setEmpresa(dto.getEmpresa());

        ModoTrabajoVFDTO lastDto;
        try {
            lastDto = getDao().getLast(filter);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }

        // Si existe una configuración previa establecemos la fecha hasta.
        if (lastDto != null) {
            Calendar fecDesdeLastDto = Calendar.getInstance();
            fecDesdeLastDto.setTime(lastDto.getFecDesde());

            boolean create = true;

            // Si la nueva fecDesde es mayor que la del último registro tenemos que actualizar el último registro y crear uno nuevo, en
            // otro caso, actualizamos el último registro y no creamos.
            if (dto.getFecDesde().compareTo(fecDesdeLastDto.getTime()) > 0) {

                // Si estamos trabajando en modo VeriFactu tenemos que completar el año para pasar a modo NO VeriFactu.
                if (lastDto.getModoTrabajo() == ModoTrabajoVFEnum.VERIFACTU //
                        && dto.getModoTrabajo() == ModoTrabajoVFEnum.NO_VERIFACTU) {

                    Calendar fecDesdeNew = Calendar.getInstance();

                    fecDesdeNew.set(fecDesdeLastDto.get(Calendar.YEAR) + 1, 0, 1, 0, 0, 0);

                    dto.setFecDesde(fecDesdeNew.getTime());
                }

                lastDto.setFecHasta(dto.getFecDesde());

                create = true;
            } else {
                lastDto.setModoTrabajo(dto.getModoTrabajo());

                create = false;
            }

            try {
                if (create) {
                    doModify(lastDto);
                } else {
                    return doModify(lastDto);
                }
            } catch (BusinessInternalException e) {
                errOracle(e);

                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
            }
        }

        // Creamos la nueva configuración.
        try {
            return super.doCreate(dto);
        } catch (BusinessInternalException e) {
            errOracle(e);

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
        }
    }

    private void verify(ModoTrabajoVFDTO dto) throws RuleException {
        if (dto.getModoTrabajo() == null)
            throw new RuleException(ClassIdEnum.CLASS_0033, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_INTEGRATION_VERIFACTU_MODOS_TRABAJO_FIELD_MODO_TRABAJO);
    }

    private void afterVerify(ModoTrabajoVFDTO dto) {
        dto.setFecDesde(new Date());
        dto.setFecHasta(null);
    }

    @Override
    public ModoTrabajoVFDTO getLast(ModoTrabajoVFDTO dto) throws BusinessException, RuleException, ApiException {
        try {
            return getDao().getLast(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

}