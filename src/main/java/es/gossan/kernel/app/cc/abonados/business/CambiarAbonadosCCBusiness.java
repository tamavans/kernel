package es.gossan.kernel.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoConsumoMinimoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoLockStatus;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.kernel.app.bi.facturacion.business.IAbonadosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.simulacion.business.ICargosBIBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosCCMapper;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.log.business.ILogCCBusiness;
import es.gossan.kernel.app.cc.log.business.LogCCBusiness;
import es.gossan.kernel.app.ra.llamadas.business.IAcumuladoRABusiness;
import es.gossan.kernel.app.ra.llamadas.business.ILlamadaRABusiness;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasSPBusiness;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.lucene.business.ILuceneClientBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CambiarAbonadosCCBusiness implements ICambiarAbonadosCCBusiness {

    private static final long serialVersionUID = -528137222961884035L;

    private static final String ID = "id";
    private static final String CLIENTE = "cliente";

    private AbonadosCCMapper dao;
    private IClienteCCBusiness clienteCCBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private ILlamadaRABusiness llamadaRABusiness;
    private IAbonadosBIBusiness abonadosBIBusiness;
    private IAcumuladoRABusiness acumuladoRABusiness;
    private IIncidenciasSPBusiness incidenciasSPBusiness;
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;
    private ILuceneClientBusiness luceneClientBusiness;
    private ILogCCBusiness logCCBusiness;
    private IContextApp contextApp;
    private transient IUtilsMessages utilsMessages;

    @Override
    public void cambiarAbonadoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException {

        validarDatosObligatorios(dto);

        AbonadosCCDTO dtoOriginal = getOriginalSubscriber(dto.getId())
                .orElseThrow(() -> new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO)));

        if (dtoOriginal.getCodAbonadoPadre() != null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CHANGE_CUSTOMER_SUBSCRIBER_REQUIRED_FATHER));
        }

        // Verificamos si el abonado está bloqueado
        if (dtoOriginal.getLockStatus() != null && dtoOriginal.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_ESTADO_BLOQUEADO));
        }

        ClienteCCDTO clienteDestino = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(dto.getCliente().getId()));

        if (clienteDestino == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        cambiarAbonadoClienteConHijos(dtoOriginal, dtoOriginal.getCliente().getId(), dto.getCliente().getId(), clienteDestino.getCiclo().getId());

        luceneClientBusiness.updateDocument(new ClienteCCDTO(dtoOriginal.getCliente().getId()));
        luceneClientBusiness.updateDocument(new ClienteCCDTO(dto.getCliente().getId()));
    }

    /**
     * @param dtoOriginal
     *            <ul>
     *            <li>id</li>
     *            <li>fecInstalacion</li>
     *            <li>[cliente]</li>
     *            <li>[codSec]</li>
     *            </ul>
     * @param codClienteOrigen
     * @param codClienteDestino
     * @param codCiclo
     */
    private void cambiarAbonadoClienteConHijos(AbonadosCCDTO dtoOriginal, long codClienteOrigen, long codClienteDestino, long codCiclo)
            throws BusinessException, RuleException, ApiException {

        if (dtoOriginal.getFecInstalacion() != null) {
            AbonadosBIDTO cambioAbonadoBI = new AbonadosBIDTO(dtoOriginal.getId());

            cambioAbonadoBI.setCodCliente(codClienteDestino);
            cambioAbonadoBI.setFecDesde(dtoOriginal.getFecInstalacion());
            cambioAbonadoBI.setCodCiclo(codCiclo);

            abonadosBIBusiness.cambiarAbonadoCliente(cambioAbonadoBI);
        }

        CargosBIDTO cargos = new CargosBIDTO();
        cargos.setCodAbonado(dtoOriginal.getId());
        cargos.setCodCliente(codClienteDestino);
        cargosBIBusiness.cambiarAbonadoCliente(cargos);

        try {
            AbonadosCCDTO cambioAbonadoCC = new AbonadosCCDTO(dtoOriginal.getId());

            cambioAbonadoCC.setCliente(new ClienteCCDTO(codClienteDestino));
            cambioAbonadoCC.setCiclo(new CiclosBIDTO(codCiclo));

            dao.cambiarAbonadoCliente(cambioAbonadoCC);

            // vemos si usa la dirección del cliente
            Long total = dao.consultaDireccionAbonado(new AbonadosCCDTO(dtoOriginal.getId()));
            if (total != null && total.longValue() > 0) {
                // usa la direcciondel cliente --> actualizar con la dirección del cliente del cambio
                dao.acutalizarDireccionCambioCliente(cambioAbonadoCC);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        // las llamadas antes xq filtramos por los registros que moveremos de ra acumulado.
        LlamadaRADTO llamada = new LlamadaRADTO();
        llamada.setCodAbonado(dtoOriginal.getId());
        llamada.setCodCliente(codClienteDestino);
        llamadaRABusiness.cambiarAbonadoCliente(llamada);

        AcumuladoRADTO acum = new AcumuladoRADTO();
        acum.setCodAbonado(dtoOriginal.getId());
        acum.setCodCliente(codClienteDestino);
        acumuladoRABusiness.cambiarAbonadoCliente(acum);

        IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
        incidencia.setAbonado(new AbonadosCCDTO(dtoOriginal.getId()));
        incidencia.setCliente(new ClienteCCDTO(codClienteDestino));
        incidenciasSPBusiness.cambiarAbonadoCliente(incidencia);

        AbonadoConsumoMinimoCCDTO consumoMinimo = new AbonadoConsumoMinimoCCDTO();
        consumoMinimo.setCodAbonado(dtoOriginal.getId());
        consumoMinimo.setCodCliente(codClienteDestino);
        abonadoConsumoMinimoCCBusiness.cambiarAbonadoCliente(consumoMinimo);

        LogCCDTO entrada = LogCCBusiness.getAbonadoASLogCCBusiness(dtoOriginal);
        entrada.setTxtOperacion(ILogCCBusiness.OPERACION.CAMBIAR_ABONADO_CLIENTE.name());
        entrada.setTxtDetalle("Cliente viejo:" + codClienteOrigen + " -> Cliente Nuevo: " + codClienteDestino);
        entrada.setClass(AbonadosCCBusiness.class);
        try {
            logCCBusiness.create(entrada);
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        changeChilds(dtoOriginal, codClienteOrigen, codClienteDestino, codCiclo);
    }

    private void validarDatosObligatorios(AbonadosCCDTO dto) throws ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, ID);

        if (dto.getCliente() == null || dto.getCliente().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_GENERIC, GenericErrorEnum.ERROR_0002, CLIENTE + "." + ID);
    }

    private Optional<AbonadosCCDTO> getOriginalSubscriber(Long subscriberId) throws BusinessException {
        AbonadosCCDTO getOriginal = new AbonadosCCDTO(subscriberId);
        getOriginal.setCliente(new ClienteCCDTO());

        GosUserDTO user = contextApp.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty()) {
            getOriginal.getCliente().setListadoDominio(user.getDominios());
        }

        try {
            return Optional.ofNullable(dao.getById(getOriginal));
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    /**
     * @param dtoOriginal
     *            <ul>
     *            <li>id</li>
     *            </ul>
     * @param codClienteOrigen
     * @param codClienteDestino
     * @param codCiclo
     */
    private void changeChilds(AbonadosCCDTO dtoOriginal, Long codClienteOrigen, Long codClienteDestino, Long codCiclo)
            throws BusinessException, RuleException, ApiException {
        try {
            List<AbonadosCCDTO> childs = dao.getChilds(new AbonadosCCDTO(dtoOriginal.getId()));
            if (childs != null && !childs.isEmpty()) {
                for (AbonadosCCDTO item : childs) {
                    cambiarAbonadoClienteConHijos(item, codClienteOrigen, codClienteDestino, codCiclo);
                }
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void cambiarAbonadoCliente(List<AbonadosCCDTO> listDto) throws BusinessException, RuleException, ApiException {
        if (listDto != null && !listDto.isEmpty()) {
            boolean abonadoBloqueado = false;
            StringBuilder lockedSuscribersList = new StringBuilder();

            // Verificamos si algún abonado está bloqueado
            for (AbonadosCCDTO dto : listDto) {

                AbonadosCCDTO dtoOriginal = getOriginalSubscriber(dto.getId())
                        .orElseThrow(() -> new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO)));

                if (dtoOriginal.getLockStatus() != null && dtoOriginal.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal())) {
                    abonadoBloqueado = true;
                    lockedSuscribersList.append(dto.getId() + ",");
                }
            }

            if (abonadoBloqueado) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADOS_ESTADO_BLOQUEADO,
                        lockedSuscribersList.toString().substring(0, lockedSuscribersList.length() - 1)));
            } else {
                for (AbonadosCCDTO dto : listDto) {
                    cambiarAbonadoCliente(dto);
                }
            }
        }
    }

    public void setDao(AbonadosCCMapper dao) {
        this.dao = dao;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setLlamadaRABusiness(ILlamadaRABusiness llamadaRABusiness) {
        this.llamadaRABusiness = llamadaRABusiness;
    }

    public void setAbonadosBIBusiness(IAbonadosBIBusiness abonadosBIBusiness) {
        this.abonadosBIBusiness = abonadosBIBusiness;
    }

    public void setAcumuladoRABusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        this.acumuladoRABusiness = acumuladoRABusiness;
    }

    public void setIncidenciasSPBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        this.incidenciasSPBusiness = incidenciasSPBusiness;
    }

    public void setLuceneClientBusiness(ILuceneClientBusiness luceneClientBusiness) {
        this.luceneClientBusiness = luceneClientBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setAbonadoConsumoMinimoCCBusiness(IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness) {
        this.abonadoConsumoMinimoCCBusiness = abonadoConsumoMinimoCCBusiness;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
