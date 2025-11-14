package es.gossan.kernel.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.FacturaConceptoBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaConceptoBIBusiness extends AdapterBasicBusiness<FacturaConceptoBIDTO, FacturaConceptoBIMapper>
        implements IFacturaConceptoBIBusiness {

    private static final long serialVersionUID = 1407856616144399566L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getFecEfectividad() == null)
            dto.setFecEfectividad(new Date());

        dto.setFecSistema(new Date());

        splitTxtRelacion(dto);
    }

    @Override
    protected void afterCreate(FacturaConceptoBIDTO dto, FacturaConceptoBIDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        joinTxtRelacionAndTxtRelacion2(created);
    }

    @Override
    protected void beforeModify(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura");

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura.id");

        if (dto.getIndOrden() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "indOrden");

        dto.setFecSistema(new Date());

        splitTxtRelacion(dto);
    }

    @Override
    protected void afterModify(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        joinTxtRelacionAndTxtRelacion2(dto);
    }

    @Override
    public void modificarConcepto(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        beforeModify(dto);

        if (dto.getIndOrdenNuevo() == null || dto.getIndOrdenNuevo().longValue() < 0)
            dto.setIndOrdenNuevo(dto.getIndOrden());

        try {
            getDao().modificarConcepto(dto);
        } catch (GossanMapperException | SQLException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        afterModify(dto);
    }

    @Override
    protected void afterFind(List<FacturaConceptoBIDTO> list, FacturaConceptoBIDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);

        joinTxtRelacionAndTxtRelacion2(list);
    }

    @Override
    protected void beforeDelete(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        if (dto.getFactura() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura");

        if (dto.getFactura().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_FACTURA_CONCEPTO_BI_BUSINESS, GenericErrorEnum.ERROR_0002, "factura.id");
    }

    @SuppressWarnings("deprecation")
    private void splitTxtRelacion(FacturaConceptoBIDTO dto) {
        if (!StringUtils.isBlank(dto.getTxtRelacion()) && dto.getTxtRelacion().length() > 4000) {
            String txtRelacion = dto.getTxtRelacion();
            dto.setTxtRelacion(StringUtils.substring(txtRelacion, 0, 4000));
            dto.setTxtRelacion2(StringUtils.substring(txtRelacion, 4000));
        } else {
            dto.setTxtRelacion2(null);
        }
    }

    @Override
    protected void afterFindAll(List<FacturaConceptoBIDTO> list) throws RuleException, BusinessException {
        super.afterFindAll(list);

        joinTxtRelacionAndTxtRelacion2(list);
    }

    @Override
    protected void afterFindById(FacturaConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);

        joinTxtRelacionAndTxtRelacion2(dto);
    }

    @SuppressWarnings("deprecation")
    private void joinTxtRelacionAndTxtRelacion2(FacturaConceptoBIDTO dto) {
        dto.setTxtRelacion(StringUtils.join(dto.getTxtRelacion(), dto.getTxtRelacion2()));
        dto.setTxtRelacion2(null);
    }

    private void joinTxtRelacionAndTxtRelacion2(List<FacturaConceptoBIDTO> list) {
        if (list != null && !list.isEmpty()) {
            for (FacturaConceptoBIDTO facturaConcepto : list) {
                joinTxtRelacionAndTxtRelacion2(facturaConcepto);
            }
        }
    }

}