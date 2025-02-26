package es.gossan.kernel.app.it.avatel.atenea;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.line.services.ChangeSim;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.ICargosBIBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ChangeSimAteneaBusiness implements IChangeSimAteneaBusiness {

    private static final long serialVersionUID = -5048893446284876146L;

    private ICreateAteneaFactory createAteneaFactory;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IUtilsMessages utilsMessages;

    @Override
    public void changeSIM(Long subscriberId, String newIccid, boolean charge) throws RuleException, BusinessException, ApiException {

        AbonadosCCDTO subscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriberId));

        if (charge) {
            addCharges(subscriber);
        }
        ateneaChangeSIM(subscriber, newIccid, charge);
    }

    private void ateneaChangeSIM(AbonadosCCDTO subscriber, String newIccid, boolean charge) throws RuleException, BusinessException {
        Optional<DomainDTO> domain = abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        try {
            ChangeSim newSim = new ChangeSim();
            newSim.setMsisdn(subscriber.getTxtTerminal());
            newSim.setIccid(newIccid);
            newSim.setAdditionalCharge(charge);
            service.get().createServicesLineService().changeSim(newSim);
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    private void addCharges(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException {

        CargosBIDTO cargo = new CargosBIDTO();
        cargo.setCodAbonado(subscriber.getId());
        cargo.setCodCliente(subscriber.getCliente().getId());
        cargo.setFecCargos(new Date());
        cargo.setPeriodo(obtenerPeriodoActual(subscriber.getCliente().getId()));

        Optional<ConceptosBIDTO> conceptoCambioSIM = obtenerConceptoCargo();
        if (!conceptoCambioSIM.isPresent())
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_VALIDA_CHARGE_CONCEPT_NOT_AVAILABLE));

        cargo.setConcepto(conceptoCambioSIM.get());
        cargo.setTxtConcepto(conceptoCambioSIM.get().getName());
        cargo.setImpCargo(conceptoCambioSIM.get().getImporte());
        cargo.setNumUnidades(1d);

        cargosBIBusiness.create(cargo);
    }

    private Optional<ConceptosBIDTO> obtenerConceptoCargo() throws BusinessException, RuleException, ApiException {

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COD_CONCEPTO_ATENEA_CAMBIO_SIM);

        if (param != null && StringUtils.isNotBlank(param.getValor())) {
            ConceptosBIDTO concepto = new ConceptosBIDTO(Long.parseLong(param.getValor()));
            concepto = conceptosBIBusiness.findById(concepto);
            if (concepto != null)
                return Optional.of(concepto);
        }

        return Optional.empty();
    }

    private PeriodosBIDTO obtenerPeriodoActual(Long customerId) throws BusinessException, RuleException, ApiException {
        PeriodosBIDTO filtroPeriodoCliente = new PeriodosBIDTO();
        filtroPeriodoCliente.setCodCliente(customerId);
        PeriodosBIDTO periodoActual = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(filtroPeriodoCliente);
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

    public void setCreateAteneaFactory(ICreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
