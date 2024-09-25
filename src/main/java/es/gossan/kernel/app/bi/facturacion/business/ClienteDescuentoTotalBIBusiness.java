package es.gossan.kernel.app.bi.facturacion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ClienteDescuentoTotalBIDTO;
import es.gossan.common.dto.app.bi.facturacion.TipoClienteDescuentoTotalEnum;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.ClienteDescuentoTotalBIMapper;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteDescuentoTotalBIBusiness extends AdapterBasicBusiness<ClienteDescuentoTotalBIDTO, ClienteDescuentoTotalBIMapper>
        implements IClienteDescuentoTotalBIBusiness {

    private static final long serialVersionUID = -8528382453395372675L;

    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validaciones(dto);
    }

    @Override
    protected void beforeModify(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validaciones(dto);
    }

    @Override
    protected void afterCreate(ClienteDescuentoTotalBIDTO dto, ClienteDescuentoTotalBIDTO created)
            throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        LogCCDTO log = new LogCCDTO();
        log.setClass(ClienteDescuentoTotalBIBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESCUENTO_DIRECTO_CREAR.name());
        log.setDescription(dto.toString());
        logCCBusiness.create(log);
    }

    @Override
    protected void afterModify(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);
        LogCCDTO log = new LogCCDTO();
        log.setClass(ClienteDescuentoTotalBIBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESCUENTO_DIRECTO_MODIFICAR.name());
        log.setDescription(dto.toString());
        logCCBusiness.create(log);
    }

    @Override
    protected void afterDelete(ClienteDescuentoTotalBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        LogCCDTO log = new LogCCDTO();
        log.setClass(ClienteDescuentoTotalBIBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESCUENTO_DIRECTO_ELIMINAR.name());
        log.setDescription(dto.toString());
        logCCBusiness.create(log);
    }

    private void validaciones(ClienteDescuentoTotalBIDTO dto) {
        if (StringUtils.equalsIgnoreCase(dto.getTxtConcepto(), dto.getTxtConceptoOrig())) {
            dto.setTxtConcepto(null);
        }

        if (dto.getIndTipo() == TipoClienteDescuentoTotalEnum.PORCENTAJE.getValue()) {
            if (dto.getIncluirTrafico() == null) {
                dto.setIncluirTraficoB(true);
            }
        } else {
            dto.setIncluirTraficoB(false);
        }
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }
}