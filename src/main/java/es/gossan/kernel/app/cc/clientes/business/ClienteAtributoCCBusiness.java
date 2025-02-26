package es.gossan.kernel.app.cc.clientes.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteAtributoCCMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteAtributoCCBusiness extends AdapterBasicBusiness<ClienteAtributoCCDTO, ClienteAtributoCCMapper>
        implements IClienteAtributoCCBusiness {

    private static final long serialVersionUID = -5705437809522537611L;

    private transient IContextApp contextApp;
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ClienteAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecSistema(new Date());

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setUsername(user.getUsername());
        }

        dto.setCodPassTokenSave(System.currentTimeMillis());
    }

    @Override
    protected void beforeModify(ClienteAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        dto.setFecSistema(new Date());
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setUsername(user.getUsername());
        }

        ClienteAtributoCCDTO dtoDb = null;
        try {
            dtoDb = new ClienteAtributoCCDTO();
            dtoDb.setId(dto.getId());
            dtoDb.getAtributo().setId(dto.getAtributo().getId());
            dtoDb.getCliente().setId(dto.getCliente().getId());
            dtoDb = getDao().getById(dtoDb);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        if (dtoDb.getCodPassToken() != null && !dtoDb.getCodPassToken().equals(dto.getCodPassToken())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD));
        }

        dto.setCodPassTokenSave(System.currentTimeMillis());
    }

    public ClienteAtributoCCDTO persistir(ClienteAtributoCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0018, GenericErrorEnum.ERROR_0001);

        if (dto.getCliente() == null || dto.getCliente().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0018, GenericErrorEnum.ERROR_0002, "cliente");

        if (dto.getAtributo() == null || dto.getAtributo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0018, GenericErrorEnum.ERROR_0002, "atributo");

        // Buscamos el clienteAtributo en la BD
        ClienteAtributoCCDTO clienteAtributoBD = new ClienteAtributoCCDTO(dto.getCliente(), dto.getAtributo());
        clienteAtributoBD = findById(clienteAtributoBD);

        // Si el clienteAtributo es distinto al que existe en la BD realizamos la persistencia
        if (!dto.equals(clienteAtributoBD)) {

            // Si no existe el clienteAtributo en la BD lo creamos
            if (clienteAtributoBD == null) {
                dto.setId(1l);
                dto = this.create(dto);
            } else {
                if (clienteAtributoBD.getAtributo().getHistorico() != null && clienteAtributoBD.getAtributo().getHistorico().intValue() == 1) {
                    dto.setId(clienteAtributoBD.getId() + 1l);
                    dto = this.create(dto);
                } else {
                    dto.setId(clienteAtributoBD.getId());
                    dto = this.modify(dto);
                }
            }
        }

        return dto;
    }

    public List<ClienteAtributoCCDTO> obtenerAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException, RuleException {
        List<ClienteAtributoCCDTO> resultado = null;
        try {
            if (dto.getCliente() == null || dto.getCliente().getId() == null || dto.getCliente().getId() <= 0) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        new Exception("obtenerAtributosCliente(ClienteAtributoCCDTO dto): no id cliente"));
            }

            resultado = getDao().obtenerAtributosCliente(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return resultado;
    }

    @Override
    protected void afterFindById(ClienteAtributoCCDTO dto) throws RuleException, BusinessException {
        // No queremos lanzar ningún error si el resultado es nulo
    }

    public List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(ClienteAtributoCCDTO dto) throws BusinessException {
        List<ClienteAtributoCCDTO> list = null;

        if (dto == null || dto.getAtributo() == null || dto.getAtributo().getId() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Paramaetros");
        }
        try {
            list = getDao().obtenerHistoricoAtributosCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
        return list;
    }

    @Override
    protected void beforeFindById(ClienteAtributoCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null || dto.getAtributo() == null
                || dto.getAtributo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public String findMaxValue(ClienteAtributoCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Paramaetros");
        }
        try {
            return getDao().findMaxValue(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public String obtenerIdiomaCliente(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Falta identificador cliente");
        }

        ParamGSDTO vParam = null;
        String vLanguageCountry = null;
        ClienteAtributoCCDTO vClienteAtributo = new ClienteAtributoCCDTO();
        vClienteAtributo.setCliente(cliente);
        vClienteAtributo.setAtributo(new AtributosDTO(Constantes.Atributos.Cliente.LOCALE));

        List<ClienteAtributoCCDTO> vClienteAtributos;
        try {
            vClienteAtributos = getDao().find(vClienteAtributo);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
            vLanguageCountry = vClienteAtributos.get(0).getValue();
        } else {
            vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

            if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                vLanguageCountry = vParam.getValor();
            }
        }

        if (!StringUtils.isBlank(vLanguageCountry)) {
            return vLanguageCountry;
        } else {
            return String.format("%s_%s", Constantes.DEFAULT_LOCALE_LANG, Constantes.DEFAULT_LOCALE_COUNTRY);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}