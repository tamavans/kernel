package es.gossan.kernel.app.it.avatel.atenea;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.dto.app.pr.ConceptoAteneaPRDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.line.services.AdditionalBonus;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.ICargosBIBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.pr.business.IConceptosAteneaPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ContractAdditionalBonusBusiness implements IContractAdditionalBonusBusiness {

    private static final long serialVersionUID = -7604137925202000757L;

    private ICreateAteneaFactory createAteneaFactory;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IConceptosAteneaPRBusiness conceptosAteneaPRBusiness;
    private IUtilsMessages utilsMessages;

    @Override
    public void crontract(Long customerId, Long subscriberId, Long[] selectedBonus) throws RuleException, BusinessException, ApiException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(customerId));
        AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriberId));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        List<ConceptosBIDTO> bonusAvailables = loadBonus();
        PeriodosBIDTO periodoActual = obtenerPeriodoActual(customerId);
        Map<Long, String> mapConceptosAtenea = loadMatchConceptosAtenea();

        List<CargosBIDTO> cargos = new ArrayList<>();
        AdditionalBonus additionalBonus = new AdditionalBonus();

        additionalBonus.setBonus(new ArrayList<>());
        for (Long idBono : selectedBonus) {
            cargos.add(getCargo(customerId, subscriberId, idBono, periodoActual, bonusAvailables));
            if (!mapConceptosAtenea.containsKey(idBono)) {
                for (ConceptosBIDTO concepto : bonusAvailables)
                    if (concepto.getId().equals(idBono))
                        throw new RuleException(
                                utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_CONCEPTO_NO_CONFIG, concepto.getName()));
            }
            additionalBonus.getBonus().add(Integer.parseInt(mapConceptosAtenea.get(idBono)));
        }

        cargosBIBusiness.createAll(cargos);

        additionalBonus.setMsisdn(abonado.getTxtTerminal());
        try {
            service.get().createServicesLineService().buyAdditinialBonus(additionalBonus);
        } catch (AteneaDataException ex) {
            throw new RuleException(ex.getMessage(), ex);
        }
    }

    private List<ConceptosBIDTO> loadBonus() throws BusinessException, RuleException, ApiException {
        ConceptosBIDTO filtro = new ConceptosBIDTO();
        filtro.setProducto(new ProductoGEDTO(Constantes.Product.ATENEA_MOVIL_BONO));
        return conceptosBIBusiness.find(filtro);
    }

    private CargosBIDTO getCargo(Long customerId, Long subscriberId, Long idBono, PeriodosBIDTO periodoActual, List<ConceptosBIDTO> bonusAvailables) {

        CargosBIDTO cargo = new CargosBIDTO();
        cargo.setCodAbonado(subscriberId);
        cargo.setCodCliente(customerId);
        cargo.setFecCargos(new Date());
        cargo.setPeriodo(periodoActual);

        for (ConceptosBIDTO bono : bonusAvailables) {
            if (bono.getId().equals(idBono)) {
                cargo.setConcepto(bono);
                cargo.setTxtConcepto(bono.getName());
                cargo.setImpCargo(bono.getImporte());
                cargo.setNumUnidades(1d);
            }
        }

        return cargo;
    }

    private PeriodosBIDTO obtenerPeriodoActual(Long customerId) throws BusinessException, RuleException, ApiException {
        PeriodosBIDTO periodoActual = null;

        PeriodosBIDTO filtroPeriodoCliente = new PeriodosBIDTO();
        filtroPeriodoCliente.setCodCliente(customerId);
        periodoActual = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(filtroPeriodoCliente);

        if (periodoActual == null) {

            PeriodosBIDTO primerPeridoNoFacturado = new PeriodosBIDTO();
            primerPeridoNoFacturado.setFecDesde(new Date());
            primerPeridoNoFacturado.setIndFacturado(0);
            List<PeriodosBIDTO> resultados = periodosBIBusiness.find(primerPeridoNoFacturado);
            if (resultados != null && !resultados.isEmpty()) {
                periodoActual = resultados.get(0);
            }
        }

        return periodoActual;
    }

    private Map<Long, String> loadMatchConceptosAtenea() throws BusinessException, RuleException, ApiException {
        Map<Long, String> mapConceptosAtenea = new HashMap<>();
        List<ConceptoAteneaPRDTO> list = conceptosAteneaPRBusiness.findAll(null);
        if (list != null && !list.isEmpty()) {
            for (ConceptoAteneaPRDTO item : list) {
                mapConceptosAtenea.put(item.getCodConcepto(), item.getCodAtenea());
            }
        }
        return mapConceptosAtenea;
    }

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setConceptosAteneaPRBusiness(IConceptosAteneaPRBusiness conceptosAteneaPRBusiness) {
        this.conceptosAteneaPRBusiness = conceptosAteneaPRBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
