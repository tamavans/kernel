package es.gossan.kernel.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.bi.facturacion.mapper.ClientesBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.util.FSync;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClientesBIBusiness extends AdapterBasicBusiness<ClientesBIDTO, ClientesBIMapper> implements IClientesBIBusiness {

    private static final long serialVersionUID = 2992740012753125913L;
    private static final FSync<Long, ClientesBIDTO, ClientesBIDTO> generaPeriodoClienteSync = new FSync<>();

    private IPeriodosBIBusiness periodosBIBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void marcarClienteNoFacturado(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getFecDesde() == null || dto.getCiclo() == null || dto.getCiclo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }

        try {
            getDao().actualizarPeriodoANoFacturado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeModify(ClientesBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validarObligatoriosCreateModify(dto);

        try {
            Long numP = getDao().contarPeriodosNofacturados(dto);
            // si no hay versiones sin facturar del cliente en bi se crean.
            if (numP == null || numP.longValue() == 0) {
                PeriodosBIDTO periodo = new PeriodosBIDTO();
                periodo.setCodCliente(dto.getId());
                periodo = periodosBIBusiness.obtenerSiguientePeriodoCliente(periodo);

                if (periodo != null) {
                    dto.setCodPeriodo(periodo.getId());
                    dto.setFecDesde(periodo.getFecDesde());
                    dto.setFecHasta(periodo.getFecHasta());
                    dto.setIndFacturado(0l);

                    validarObligatoriosCreate(dto);

                    getDao().duplicarCliente(dto);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void updateDir(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtCalle()) || StringUtils.isBlank(dto.getCodPostal()) || dto.getLocalidad() == null
                || dto.getLocalidad().getId() == null || dto.getLocalidad().getProvinciaGEDTO() == null
                || dto.getLocalidad().getProvinciaGEDTO().getId() == null || dto.getLocalidad().getPaisGEDTO() == null
                || dto.getLocalidad().getPaisGEDTO().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parametros");
        }
        try {
            getDao().updateDir(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public void bajaCliente(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getFecBaja() == null || dto.getFecDesde() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            Long codPeriodo = getDao().obtenerPeriodoCliente(dto);
            if (codPeriodo != null) {
                dto.setCodPeriodo(codPeriodo);
                getDao().actualizarActuacionEnBaja(dto);
                getDao().bajaCliente(dto);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Falta código de periodo");
            }
        } catch (SQLException | GossanMapperException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public void duplicarCliente(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodPeriodo() == null || dto.getFecDesde() == null || dto.getFecHasta() == null || dto.getCiclo() == null
                || dto.getCiclo().getId() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros duplicar cliente");
        }
        try {
            getDao().duplicarCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * @param dto
     *            obligatorio informar codcliente, fec_desde, codciclo,
     */
    @Override
    public void generarPeriodosClienteAltaAbonado(ClientesBIDTO cliente) throws BusinessException, ApiException {
        try {
            generaPeriodoClienteSync.execute(getId(cliente), cliente, dto -> {
                // duplicar cliente para el periodo de instalación
                PeriodosBIDTO filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(dto.getFecDesde());
                filtro.setCodCiclo(dto.getCiclo().getId());
                filtro.setFecHasta(new Date());
                addPeriodoBICliente(dto, filtro);

                // duplicamos para dos periodos anteriores
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(dto.getFecDesde());
                gc.add(Calendar.MONTH, -1);
                filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                filtro.setFecHasta(new Date());
                addPeriodoBICliente(dto, filtro);

                filtro = new PeriodosBIDTO();
                gc.setTime(dto.getFecDesde());
                gc.add(Calendar.MONTH, -2);
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                filtro.setFecHasta(new Date());
                addPeriodoBICliente(dto, filtro);

                // crear los periodos hasta el actual
                filtro = new PeriodosBIDTO();
                filtro.setCodCiclo(dto.getCiclo().getId());
                List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActualCiclo(filtro);
                if (periodos != null && periodos.size() == 1) {
                    Date maxDate = periodos.get(0).getFecHasta();

                    gc = new GregorianCalendar();
                    gc.setTime(dto.getFecDesde());
                    gc.add(Calendar.MONTH, 1);
                    while (UtilsEnum.instance.compararFechas(gc.getTime(), maxDate) <= 0) {
                        filtro = new PeriodosBIDTO();
                        filtro.setCodCliente(dto.getCodCliente());
                        filtro.setFecDesde(gc.getTime());
                        filtro.setCodCiclo(dto.getCiclo().getId());
                        addPeriodoBICliente(dto, filtro);
                        gc.add(Calendar.MONTH, 1);
                    }
                }
                return dto;
            });
        } catch (RuleException re) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, re);
        }
    }

    private Long getId(ClientesBIDTO cliente) {
        if (cliente == null || cliente.getId() == null)
            return 1l;
        return cliente.getId();
    }

    @Override
    public void generarPeriodosClienteCambioAbonado(ClientesBIDTO dto) throws BusinessException {

        // duplicar cliente para el periodo de instalación
        PeriodosBIDTO filtro = new PeriodosBIDTO();
        filtro.setCodCliente(dto.getCodCliente());
        filtro.setFecDesde(dto.getFecDesde());
        filtro.setCodCiclo(dto.getCiclo().getId());
        filtro.setFecHasta(new Date());
        addPeriodoBICliente(dto, filtro);

        // crear los periodos hasta el actual
        filtro = new PeriodosBIDTO();
        filtro.setCodCiclo(dto.getCiclo().getId());
        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodoActualCiclo(filtro);
        if (periodos != null && periodos.size() == 1) {
            Date maxDate = periodos.get(0).getFecHasta();

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(Calendar.MONTH, 1);
            while (UtilsEnum.instance.compararFechas(gc.getTime(), maxDate) <= 0) {
                filtro = new PeriodosBIDTO();
                filtro.setCodCliente(dto.getCodCliente());
                filtro.setFecDesde(gc.getTime());
                filtro.setCodCiclo(dto.getCiclo().getId());
                addPeriodoBICliente(dto, filtro);
                gc.add(Calendar.MONTH, 1);
            }
        }
    }

    @Override
    public Long comprobarClientePeriodoFacturado(ClientesBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodPeriodo() == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros consulta bi cliente");
        }
        try {
            return getDao().comprobarClientePeriodoFacturado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<ClientesBIDTO> findBasic(ClientesBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            return getDao().findBasic(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private void addPeriodoBICliente(ClientesBIDTO dto, PeriodosBIDTO filtro) throws BusinessException {
        List<PeriodosBIDTO> periodos = periodosBIBusiness.obtenerPeriodosClienteFecDesde(filtro);

        if (periodos != null && !periodos.isEmpty()) {
            ClientesBIDTO bicli = new ClientesBIDTO();
            bicli.setId(dto.getCodCliente());
            bicli.setCiclo(dto.getCiclo());
            for (PeriodosBIDTO item : periodos) {
                bicli.setFecDesde(item.getFecDesde());
                bicli.setFecHasta(item.getFecHasta());
                bicli.setCodPeriodo(item.getId());
                this.duplicarCliente(bicli);
            }
        }
    }

    public boolean estaFacturadoElPeriodoActual(ClientesBIDTO dto) throws BusinessException {

        if (dto.getId() == null || dto.getCiclo() == null || dto.getCiclo().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Es obligatorio id y ciclo");

        // obtener periodo actual para el cliente
        List<PeriodosBIDTO> list = periodosBIBusiness.obtenerPeriodoActualCiclo(new PeriodosBIDTO().setCodCicloObject(dto.getCiclo().getId()));

        if (list != null && !list.isEmpty()) {
            PeriodosBIDTO periodo = list.get(0);
            try {
                List<ClientesBIDTO> periodosClientes = getDao().find(new ClientesBIDTO(dto.getId()).setCodPeriodoObject(periodo.getId()));
                if (periodosClientes != null && !periodosClientes.isEmpty()) {
                    for (ClientesBIDTO bic : periodosClientes) {
                        if (bic.getCiclo() != null && bic.getCiclo().getId() != null && bic.getCiclo().getId().equals(dto.getCiclo().getId())) {
                            return bic.getIndFacturado() != null && bic.getIndFacturado().intValue() > 0;
                        }
                    }
                }
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }

        }

        return false;
    }

    @Override
    protected void beforeCreate(ClientesBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validarObligatoriosCreate(dto);

        validarObligatoriosCreateModify(dto);
    }

    private void validarObligatoriosCreateModify(ClientesBIDTO dto) throws ApiException {
        if (dto.getCodCliente() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codCliente"));

        if (dto.getCatCliente() == null || dto.getCatCliente().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "catCliente.id"));

        if (dto.getCatImpositiva() == null || dto.getCatImpositiva().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "catImpositiva.id"));

        if (dto.getGrpImpresion() == null || dto.getGrpImpresion().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "grpImpresion.id"));

        if (dto.getLocalidad() == null || dto.getLocalidad().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "localidad.id"));

        if (dto.getLocalidad().getPaisGEDTO() == null || dto.getLocalidad().getPaisGEDTO().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "localidad.paisGEDTO.id"));

        if (StringUtils.isBlank(dto.getCodPostal()))
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codPostal"));

        if (dto.getLocalidad().getProvinciaGEDTO() == null || dto.getLocalidad().getProvinciaGEDTO().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "localidad.provinciaGEDTO.id"));

        if (dto.getCodTipcliente() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codTipcliente"));

        if (dto.getIndActuacion() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "indActuacion"));

        if (dto.getIndAlta() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "indAlta"));

        if (dto.getIndFacturable() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "indFacturable"));

        if (dto.getFormapago() == null || dto.getFormapago().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "formapago.id"));

        if (dto.getTipoImpresion() == null || dto.getTipoImpresion().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "tipoImpresion.id"));

        if (dto.getNumDiasvenc() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "numDiasvenc"));

        if (StringUtils.isBlank(dto.getTxtCalle()))
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "txtCalle"));

        if (StringUtils.isBlank(dto.getTxtIndfiscal()))
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "txtIndfiscal"));

        if (StringUtils.isBlank(dto.getTxtNombre()))
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "txtNombre"));
    }

    private void validarObligatoriosCreate(ClientesBIDTO dto) throws ApiException {
        if (dto.getCiclo() == null || dto.getCiclo().getId() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "ciclo.id"));

        if (dto.getCodPeriodo() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codPeriodo"));

        if (dto.getFecDesde() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecDesde"));

        if (dto.getFecHasta() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "fecHasta"));

        if (dto.getIndFacturado() == null)
            throw new ApiException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "indFacturado"));
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }
}