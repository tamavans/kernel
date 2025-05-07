package es.gossan.kernel.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ViewFacturaBIMapper;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ViewFacturaBIBusiness extends AdapterBasicBusiness<ViewFacturaBIDTO, ViewFacturaBIMapper> implements IViewFacturaBIBusiness {

    private static final long serialVersionUID = -5203983206708615196L;

    private ICarteraCOBusiness carteraCOBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeFindById(ViewFacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getNumFactinterno() == null || dto.getTipoFactura() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws BusinessException, RuleException, ApiException {
        List<ViewFacturaBIDTO> list = null;
        List<CarteraCODTO> carteraList = null;

        if (dto != null && dto.getCodCliente() != null) {
            try {
                list = getDao().findFacturasByCliente(dto);

                for (ViewFacturaBIDTO viewFacturaLoop : list) {
                    carteraList = carteraCOBusiness
                            .find(CarteraCODTO.builder().factura(new FacturaBIDTO(viewFacturaLoop.getNumFactinterno())).build());

                    viewFacturaLoop.setImporteEnCartera(0d);

                    for (CarteraCODTO carteraLoop : carteraList) {
                        viewFacturaLoop.setImporteEnCartera(viewFacturaLoop.getImporteEnCartera() + carteraLoop.getImpDebe());
                    }
                }
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, new Exception("findFacturasByCliente"));
        }
        return list;
    }

    public final void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }
}