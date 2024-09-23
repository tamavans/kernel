package es.gossan.kernel.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.dto.enums.TipoConceptoEnum;
import es.gossan.kernel.app.bi.facturacion.mapper.ConceptosBIMapper;
import es.gossan.kernel.app.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.ssh.ISSHBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ConceptosBIBusiness extends AdapterBasicBusiness<ConceptosBIDTO, ConceptosBIMapper> implements IConceptosBIBusiness {

    private static final long serialVersionUID = 4251146475709947214L;

    private static Logger logger = LoggerFactory.getLogger(ConceptosBIBusiness.class);

    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ISSHBusiness sshBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ConceptosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validarYLimpiarDatos(dto);

        dto.setIndActivo((dto.getGrpservicios() != null && !dto.getGrpservicios().isEmpty()) ? 1l : 0l);

        if (dto.getIndRedondeoFinal() == null) {
            dto.setIndRedondeoFinal(0l);
        }

        if (dto.getIndSinprorrateo() == null) {
            dto.setIndSinprorrateo(0l);
        }
    }

    @Override
    protected void afterCreate(ConceptosBIDTO dto, ConceptosBIDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        if (dto.getGrpservicios() != null && !dto.getGrpservicios().isEmpty()) {
            for (GRPServicioConceptoDTO item : dto.getGrpservicios()) {
                item.setConcepto(dto);
                grpServicioConceptoBusiness.create(item);
            }
        }

        try {
            sshBusiness.pararProcesoFactuacionBackground();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private void validarYLimpiarDatos(ConceptosBIDTO dto) throws RuleException, BusinessException {

        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_NOMBRE));
        }

        if (dto.getProducto() == null || dto.getProducto().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_PRODUCTO));
        }

        if (dto.getTipConcepto() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_TIPO));
        }

        if (dto.getConceptoCobros() == null || dto.getConceptoCobros().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_CONCEPTOCO));
        }

        if (dto.getTipConcepto().longValue() == TipoConceptoEnum.DESCUENTO.getValue() && dto.getCodConceptoOrig() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_CONCEPTOORIGEN));
        }

        if (dto.getImporte() != null && dto.getImporte().doubleValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_IMPORTE));
        }

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CUENTA_CONTABLE_OBLIGATORIA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            int max = 3;
            try {
                max = Integer.parseInt(param.getValor());
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                max = 3;
            }

            if (dto.getCodCtacontable() == null || String.valueOf(dto.getCodCtacontable()).trim().length() < max) {
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_CTA_CONTABLE, String.valueOf(max)));
            }
        }

        dto.setName(StringUtils.trim(dto.getName()));
    }

    @Override
    protected void beforeModify(ConceptosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validarYLimpiarDatos(dto);

        if (dto.getIndActivo() == null) {
            dto.setIndActivo(0l);
        }
        if (dto.getIndRedondeoFinal() == null) {
            dto.setIndRedondeoFinal(0l);
        }
        if (dto.getIndSinprorrateo() == null) {
            dto.setIndRedondeoFinal(0l);
        }

        GRPServicioConceptoDTO filtro = new GRPServicioConceptoDTO();
        filtro.setConcepto(dto);
        List<GRPServicioConceptoDTO> serviciosVigentes = grpServicioConceptoBusiness.find(filtro);
        filtro = null;

        List<GRPServicioConceptoDTO> serviciosActuales = new ArrayList<>(dto.getGrpservicios());
        boolean encontrado = false;
        if (serviciosVigentes != null && !serviciosVigentes.isEmpty()) {
            // eliminamos los que no están en el dto, creamos los que faltan, actualizamos el resto
            for (GRPServicioConceptoDTO entity : serviciosVigentes) {
                encontrado = false;
                if (serviciosActuales != null && !serviciosActuales.isEmpty()) {
                    for (GRPServicioConceptoDTO item : serviciosActuales) {
                        // no es necesario comprobar el concepto por que serán todos los mismmos.
                        if (item.getCodSec() != null && item.getCodSec().longValue() == entity.getCodSec().longValue()) {
                            encontrado = true;
                            item.setConcepto(dto);
                            grpServicioConceptoBusiness.modify(item);
                            serviciosActuales.remove(item);
                            break;
                        }
                    }
                }
                if (!encontrado) {
                    grpServicioConceptoBusiness.delete(entity);
                }
            }
        }

        // Se añade lo que resta/ o todo si no hay vigente
        if (serviciosActuales != null && !serviciosActuales.isEmpty()) {
            for (GRPServicioConceptoDTO item : serviciosActuales) {
                item.setConcepto(dto);
                grpServicioConceptoBusiness.create(item);
            }
        }
    }

    @Override
    protected void beforeDelete(ConceptosBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        Integer result;
        try {
            result = getDao().erasable(dto);
            if (result != null && result.intValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTO_BI_ERASABLE));
            }

            GRPServicioConceptoDTO grpsc = new GRPServicioConceptoDTO();
            grpsc.setConcepto(dto);
            grpServicioConceptoBusiness.delete(grpsc);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
    }

    public boolean enUso(ConceptosBIDTO dto) throws BusinessException {
        Integer result = null;
        try {
            result = getDao().erasable(dto);
            if (result != null && result.intValue() > 0) {
                return true;
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }
        return false;
    }

    @Override
    public List<ConceptosBIDTO> getComboConceptos() throws BusinessException, RuleException {
        List<ConceptosBIDTO> result = null;

        try {
            result = getDao().getComboAll();
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
        }

        return result;
    }

    @Override
    public List<Long> obtenerCtaContables(ConceptosBIDTO dto) throws BusinessException {
        try {
            return getDao().obtenerCtaContables(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<ConceptosBIDTO> obtenerConceptosPorTipo(ConceptosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getTipConcepto() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        try {
            return getDao().obtenerConceptosPorTipo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void actualizarPorServicio(ConceptosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || StringUtils.isBlank(dto.getName()) || dto.getIndAdelantado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            getDao().actualizarPorServicio(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void actualizarProducto(ConceptosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || StringUtils.isBlank(dto.getName()) || dto.getIndAdelantado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }

        try {
            getDao().actualizarProducto(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Double obtenerImpuesto(ConceptosBIDTO dto, final Long catImpositiva, final Long codProvincia) throws BusinessException {
        try {
            return getDao().obtenerImpuesto(new ConceptosBIDTO(dto.getId()) {
                private static final long serialVersionUID = 2261241350619928847L;

                @SuppressWarnings("unused")
                public Long getCatImpositiva() {
                    return catImpositiva;
                }

                @SuppressWarnings("unused")
                public Long getCodProvincia() {
                    return codProvincia;
                }
            });
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setGrpServicioConceptoBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        this.grpServicioConceptoBusiness = grpServicioConceptoBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }
}
