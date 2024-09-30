package es.gossan.kernel.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.cc.abonados.mapper.PenalizacionCCMapper;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PenalizacionCCBusiness extends AdapterBasicBusiness<PenalizacionCCDTO, PenalizacionCCMapper> implements IPenalizacionCCBusiness {

    private static final long serialVersionUID = 5106964357313798486L;

    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    private void validarDTO(PenalizacionCCDTO dto) throws RuleException, BusinessException {
        validarDuplicado(dto);

        if (dto.getNumImporte() == null || dto.getNumImporte().longValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_IMPORTE));
        }
        if (dto.getNumDuracion() == null || dto.getNumDuracion().longValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION));
        }
        if (dto.getIndTipo() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION_TIPO));
        }
        if (dto.getCodConcepto() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_CONCEPTO));
        }
    }

    @Override
    protected void beforeModify(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    @Override
    protected void afterCreate(PenalizacionCCDTO dto, PenalizacionCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [id: " + created.getId() + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void afterModify(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    @Override
    protected void beforeDelete(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        Long total = null;
        try {
            total = getDao().exists(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        if (total != null && total > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_CONCEPTO));
        }
    }

    @Override
    protected void afterDelete(PenalizacionCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription(" [" + UtilsEnum.instance.toStringObject(dto) + "] ");
        logDTO.setClass(this.getClass());
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name() + "_PENALIZACION");
        logCCBusiness.create(logDTO);
    }

    private void validarDuplicado(PenalizacionCCDTO dto) throws RuleException, BusinessException {
        try {
            dto.setName(dto.getName().trim());
            PenalizacionCCDTO filterPenalizacion = new PenalizacionCCDTO();
            filterPenalizacion.setName(dto.getName());
            List<PenalizacionCCDTO> list = getDao().find(filterPenalizacion);

            if (!list.isEmpty()) {
                if (dto.getId() == null) {
                    // Si se está creando lanzamo el error registro duplicado.
                    throw new RuleException(
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_REGISTRO_DUPLICADO));
                } else {
                    // Si es una modificación, tenemos que verificar que el registro que se está modificado no es el mismo antes de lanzar el error.
                    for (PenalizacionCCDTO penalizacionLoop : list) {
                        if (!penalizacionLoop.getId().equals(dto.getId())) {
                            throw new RuleException(utilsMessages
                                    .getMessage(FinalKeyPropertiesEnum.SERVICIOS_MASMOVIL_CLIENTE_EXTERNO_VALIDACION_REGISTRO_DUPLICADO));
                        }
                    }
                }
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean enUso(PenalizacionCCDTO dto) throws BusinessException {
        Long result = null;
        try {
            result = getDao().exists(dto);
            if (result != null && result > 0) {
                return true;
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return false;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }
}