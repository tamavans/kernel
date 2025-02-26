package es.gossan.kernel.app.cc.almacen.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOAbonadoCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVCTOModeloCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOCCMapper;
import es.gossan.kernel.app.ge.direccion.business.IDireccionCCBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVCTOCCBusiness extends AdapterBasicBusiness<IVCTOCCDTO, IVCTOCCMapper> implements IIVCTOCCBusiness {

    private static final long serialVersionUID = -812209852096755955L;

    private static final String TXT_REFERENCIA = "txtReferencia";
    private static final String MODELO = "modelo";
    private static final String MODELO_ID = "modelo.id";
    private static final String DIRECCION = "direccion";
    private static final String DIRECCION_LOCALIDAD = "direccion.localidad";
    private static final String DIRECCION_LOCALIDAD_ID = "direccion.localidad.id";
    private static final String TIPO_INSTALACION = "tipoInstalacion";
    private static final String TIPO_INSTALACION_ID = "tipoInstalacion.id";
    private static final String TXT_FIBRA = "txtFibra";

    private static final Logger logger = LoggerFactory.getLogger(IVCTOCCBusiness.class);

    private IDireccionCCBusiness direccionCCBusiness;
    private IIVCTOModeloCCBusiness ivCTOModeloCCBusiness;
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;

    @Override
    public void init() {
        // NO hacemos nada
    }

    @Override
    protected void beforeCreate(IVCTOCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validar(dto);

        direccionCCBusiness.create(dto.getDireccion());
    }

    @Override
    protected void afterCreate(IVCTOCCDTO dto, IVCTOCCDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        IVCTOModeloCCDTO modelo = ivCTOModeloCCBusiness.findById(dto.getModelo());
        if (modelo == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0004, MODELO);
        }
        IVCTOAbonadoCCDTO ctoAbonado = null;
        for (int i = 1; i <= modelo.getNumPuertos(); i++) {
            ctoAbonado = new IVCTOAbonadoCCDTO();
            ctoAbonado.setCto(created);
            ctoAbonado.setPuerto(i);
            ctoAbonado.setAbonado(new AbonadosCCDTO());
            ivCTOAbonadoCCBusiness.create(ctoAbonado);
        }
    }

    @Override
    protected void beforeModify(IVCTOCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validar(dto);
        direccionCCBusiness.modify(dto.getDireccion());
    }

    @Override
    protected void beforeDelete(IVCTOCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_EN_USO));
        } catch (RuleException re) {
            throw re;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        ivCTOAbonadoCCBusiness.delete(new IVCTOAbonadoCCDTO(dto));
    }

    @Override
    public Integer equiposDisponibles() throws BusinessException {
        try {
            return getDao().equiposDisponibles();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void validar(IVCTOCCDTO dto) throws RuleException, ApiException {
        if (StringUtils.isBlank(dto.getTxtReferencia())) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, TXT_REFERENCIA);
        }
        if (dto.getModelo() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, MODELO);
        }
        if (dto.getModelo().getId() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, MODELO_ID);
        }
        if (dto.getDireccion() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, DIRECCION);
        }
        if (dto.getDireccion().getLocalidad() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, DIRECCION_LOCALIDAD);
        }
        if (dto.getDireccion().getLocalidad().getId() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, DIRECCION_LOCALIDAD_ID);
        }
        if (dto.getTipoInstalacion() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, TIPO_INSTALACION);
        }
        if (dto.getTipoInstalacion().getId() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, TIPO_INSTALACION_ID);
        }
        if (StringUtils.isBlank(dto.getTxtFibra())) {
            throw new ApiException(ClassIdEnum.CLASS_0010, GenericErrorEnum.ERROR_0002, TXT_FIBRA);
        }

        try {
            if (getDao().consultaReferencia(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA_UNICA));
            }
        } catch (RuleException re) {
            throw re;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA_UNICA), ex);
        }
    }

    @Override
    public List<IVCTOCCDTO> findAvailable(IVCTOCCDTO dto) throws BusinessException {
        try {
            return getDao().findAvailable(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    public void setIvCTOModeloCCBusiness(IIVCTOModeloCCBusiness ivCTOModeloCCBusiness) {
        this.ivCTOModeloCCBusiness = ivCTOModeloCCBusiness;
    }

    public void setIvCTOAbonadoCCBusiness(IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness) {
        this.ivCTOAbonadoCCBusiness = ivCTOAbonadoCCBusiness;
    }
}