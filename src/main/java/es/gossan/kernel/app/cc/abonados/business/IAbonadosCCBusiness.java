package es.gossan.kernel.app.cc.abonados.business;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import es.gossan.common.dto.app.cc.abonados.AbonadoPaqueteRelacionados;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.abonados.CosteTotalPaqueteContratadoConsultaEnum;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadosCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAbonadosCCBusiness extends IBasicBusiness<AbonadosCCDTO, AbonadosCCMapper> {

    static final Long LIMIT_SEARCH_BY_CUSTOMER = 20l;

    List<AbonadosCCDTO> findFineGranular(AbonadosCCDTO criteria, boolean showDescTarif) throws BusinessException, RuleException, ApiException;

    /**
     * devuelve el número de versiones posteriores a la fecha de baja
     * 
     * @param dto
     *            obligatorio informar id y fecBaja
     */
    Long consultaVersionesAbonadoPostFecBaja(AbonadosCCDTO dto) throws BusinessException;

    /**
     * aplica la baja al abonado y a los servicios dejando constancia de las tablas cc_log y en qe_operaciones; las versionesa futuro del abonado
     * serán eliminadas.
     * 
     * @param dto
     *            será obligatorio el codigo del abonado, la fecha de baja y abonado observacioesn
     */
    void bajaAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Consulta si el abonado esta activo en la fecha baja indicada. Pueno no existir, estar ya de baja, etc... Si se da el caso dev null en otro caso
     * dev el cod sec del abonado.
     * 
     * @param dto
     *            id del abonado obligatorio y fec_baja.
     * @return null si no está vigente, entero positivo en otro caso.
     */
    Long consultaAbonadoVigenteFecBaja(AbonadosCCDTO dto) throws BusinessException;

    /**
     * Anula la baja del abonado, recuperando sus servicios e información de la operación en qe_operaciones.
     * 
     * @param dto
     *            id y codsec será obligatorios
     */
    void anularBajaAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * permite rehabilitar un abonado.
     */
    void rehabilitarAbonado(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * DEvuelve el historico de abonados cod_abonado, sec, fec desde y hasta.
     */
    List<AbonadosCCDTO> obtenerHistoricoAbonado(AbonadosCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> obtenerAbonadosCombo(AbonadosCCDTO dto) throws BusinessException;

    Double costeTotalPaqueteContratado(AbonadosCCDTO dto) throws BusinessException;

    Double costeTotalPaqueteContratado(AbonadosCCDTO dto, CosteTotalPaqueteContratadoConsultaEnum costeTotalPaqueteContratadoConsulta)
            throws BusinessException;

    boolean existeTxtTerminal(AbonadosCCDTO dto) throws BusinessException, ApiException, RuleException;

    Long consultaSecEnBIAbonado(AbonadosCCDTO dto) throws BusinessException;

    Date obtenerFecDesdeInicial(AbonadosCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> obtenerAbonadosPlantarifario(AbonadosCCDTO dto) throws BusinessException;

    List<Long> obtenerTodoServiciosOpcionales(AbonadosCCDTO dto) throws BusinessException;

    void actualizarAboandoIPTV(AbonadosCCDTO dto) throws BusinessException;

    /**
     * Realizada un findFineGranular y devuelve directamente los datos obtenidos del base de datos.
     */
    List<AbonadosCCDTO> threadFindGranular(AbonadosCCDTO criteria) throws BusinessException;

    AbonadosCCDTO getMinimalById(AbonadosCCDTO dto) throws BusinessException;

    List<String> descuentosAbonado(AbonadosCCDTO dto) throws BusinessException;

    void desinstalar(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    List<String> obtenerAbonadosTelefonos(AbonadosCCDTO dto) throws BusinessException;

    Long obtenerCodSec(AbonadosCCDTO dto) throws BusinessException;

    Long obtenerCliente(AbonadosCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> getChilds(AbonadosCCDTO dto) throws BusinessException;

    void lockStatus(AbonadosCCDTO dto) throws BusinessException, RuleException, ApiException;

    void unLockStatus(AbonadosCCDTO dto) throws BusinessException, RuleException;

    List<AbonadoPaqueteRelacionados> abonadosConPaquetesRelacinados(AbonadosCCDTO dto) throws BusinessException, RuleException;

    Optional<DomainDTO> obtenerDominio(AbonadosCCDTO dto) throws BusinessException;

    void updateMigraManual(AbonadosCCDTO dto) throws BusinessException;

    Long countSubscriberByCustomer(AbonadosCCDTO dto) throws BusinessException, ApiException;

    List<AbonadosCCDTO> searchByCustomerAndTxtTerminal(AbonadosCCDTO abonado) throws BusinessException, ApiException;

    List<AbonadosCCDTO> findByListId4OMV(List<Long> listId) throws RuleException, BusinessException;

    Date fechaMenorRALLamadas(AbonadosCCDTO abonado) throws BusinessException;

    List<AbonadosCCDTO> findServiciosClientes(AbonadosCCDTO dto) throws BusinessException;

    void instalar(AbonadosCCDTO abonado) throws RuleException, BusinessException, ApiException;

    AbonadosCCDTO findByIdWithServices(AbonadosCCDTO abonado) throws RuleException, BusinessException, ApiException;

    List<AbonadosCCDTO> findBasic(AbonadosCCDTO dto) throws BusinessException;

    List<AbonadosCCDTO> getMinimalByFatherId(AbonadosCCDTO fatherSubscriber) throws BusinessException;
}
