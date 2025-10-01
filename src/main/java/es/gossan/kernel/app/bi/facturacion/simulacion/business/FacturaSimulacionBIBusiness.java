package es.gossan.kernel.app.bi.facturacion.simulacion.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionAbonadoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionCriteriaBIDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.kernel.app.bi.facturacion.simulacion.mapper.FacturaSimulacionBIMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.AdapterBasicBusiness;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.ssh.ISSHBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaSimulacionBIBusiness
        extends AdapterBasicBusiness<FacturaSimulacionBIDTO, FacturaSimulacionCriteriaBIDTO, FacturaSimulacionBIMapper>
        implements IFacturaSimulacionBIBusiness {

    private static final long serialVersionUID = 7650490256948514481L;

    private static final Logger logger = LoggerFactory.getLogger(FacturaSimulacionBIBusiness.class);

    private transient IContextApp contextApp;
    private IFacturaSimulacionAbonadoBIBusiness facturaSimulacionAbonadoBIBusiness;
    private IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness;
    private transient ISSHBusiness sshBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeDelete(FacturaSimulacionBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getIndPacobros() == 1) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_OPERACION_NO_PERMITIDA_FACTURA_PASO_COBROS_SI));
        }
        if (dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterDelete(FacturaSimulacionBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);
        facturaSimulacionAbonadoBIBusiness.delete(new FacturaSimulacionAbonadoBIDTO(dto.getId()));
        facturaSimulacionConceptoBIBusiness.delete(new FacturaSimulacionConceptoBIDTO(dto.getId()));
    }

    @Override
    public Long facturasProcesadas(FacturaSimulacionCriteriaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan parámetros");
            }
            return getDao().facturasProcesadas(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan parámetros");
            }

            GosUserDTO guser = contextApp.getUser();
            FacturaBIDTO f = new FacturaBIDTO() {
                private static final long serialVersionUID = 1125412543452356L;

                @SuppressWarnings("unused")
                public List<DomainDTO> getListadoDominio() {
                    return guser.getDominios();
                }
            };

            try {
                BeanUtils.copyProperties(f, dto);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
            return getDao().findLikeFactura(f);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public int borrarTodasSimulaciones() throws BusinessException {
        try {
            facturaSimulacionAbonadoBIBusiness.deleteAll();
            facturaSimulacionConceptoBIBusiness.deleteAll();
            return getDao().deleteAll();
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void crearFactura(FacturaSimulacionBIDTO factura) throws BusinessException, RuleException {
        if (factura == null || factura.getCodPeriodo() == null || factura.getCodCliente() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        int result;
        result = sshBusiness.ejecutarComando(FinalParamGSEnum.BI_CLIENTESTART, "-f" + factura.getCodPeriodo(), "-c" + factura.getCodCliente(), "-s1");

        if (result != 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error");
        }
    }

    @Override
    public FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionCriteriaBIDTO dto) throws BusinessException {
        try {
            return getDao().totalesFacturas(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void deleteCiclo(FacturaSimulacionCriteriaBIDTO dto) throws BusinessException {
        try {
            getDao().deleteCiclo(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setFacturaSimulacionAbonadoBIBusiness(IFacturaSimulacionAbonadoBIBusiness facturaSimulacionAbonadoBIBusiness) {
        this.facturaSimulacionAbonadoBIBusiness = facturaSimulacionAbonadoBIBusiness;
    }

    public void setFacturaSimulacionConceptoBIBusiness(IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness) {
        this.facturaSimulacionConceptoBIBusiness = facturaSimulacionConceptoBIBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }
}