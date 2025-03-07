package es.gossan.kernel.app.cc.abonados.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.cc.abonados.mapper.AbonadoAtributoCCMapper;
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

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoAtributoCCBusiness extends AdapterBasicBusiness<AbonadoAtributoCCDTO, AbonadoAtributoCCMapper>
        implements IAbonadoAtributoCCBusiness {
    private static final int MAX_LENGTH_VALUE = 100;

    private static final long serialVersionUID = -1783810353215145464L;

    private transient IContextApp contextApp;

    @Override
    public void init() {
        // No hacemos nada
    }

    public AbonadoAtributoCCDTO persistir(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0019, GenericErrorEnum.ERROR_0001);

        if (dto.getAbonado() == null || dto.getAbonado().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0019, GenericErrorEnum.ERROR_0002, "abonado");

        if (dto.getAtributo() == null || dto.getAtributo().getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0019, GenericErrorEnum.ERROR_0002, "atributo");

        // Buscamos el AbonadoAtributo en la BD
        AbonadoAtributoCCDTO abonadoAtributoBD = new AbonadoAtributoCCDTO(dto.getAbonado(), dto.getAtributo());
        abonadoAtributoBD = findById(abonadoAtributoBD);

        // Si el clienteAtributo es distinto al que existe en la BD realizamos la persistencia
        if (!dto.equals(abonadoAtributoBD)) {

            // Si no existe el clienteAtributo en la BD lo creamos
            if (abonadoAtributoBD == null) {
                dto.setId(1l);
                dto = this.create(dto);
            } else {
                if (abonadoAtributoBD.getAtributo().getHistorico() != null && abonadoAtributoBD.getAtributo().getHistorico().intValue() == 1) {
                    dto.setId(abonadoAtributoBD.getId() + 1l);
                    dto = this.create(dto);
                } else {
                    dto.setId(abonadoAtributoBD.getId());
                    dto = this.modify(dto);
                }
            }
        }

        return dto;
    }

    @Override
    protected void beforeCreate(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        dto.setFecSistema(new Date());

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setUsername(user.getUsername());
        }

        if (!StringUtils.isBlank(dto.getValue()) && dto.getValue().length() > MAX_LENGTH_VALUE) {
            throw new ApiException(ClassIdEnum.CLASS_0019, GenericErrorEnum.ERROR_0007, "value", dto.getValue().length(), MAX_LENGTH_VALUE);
        }

        dto.setCodPassTokenSave(System.currentTimeMillis());
    }

    @Override
    protected void beforeModify(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        GosUserDTO user = contextApp.getUser();

        dto.setFecSistema(new Date());

        if (user != null) {
            dto.setUsername(user.getUsername());
        }

        if (!StringUtils.isBlank(dto.getValue()) && dto.getValue().length() > MAX_LENGTH_VALUE) {
            throw new ApiException(ClassIdEnum.CLASS_0019, GenericErrorEnum.ERROR_0007, "value", dto.getValue().length(), MAX_LENGTH_VALUE);
        }

        AbonadoAtributoCCDTO dtoDb = null;
        try {
            dtoDb = new AbonadoAtributoCCDTO();
            dtoDb.setId(dto.getId());
            dtoDb.getAtributo().setId(dto.getAtributo().getId());
            dtoDb.getAbonado().setId(dto.getAbonado().getId());
            dtoDb = getDao().getById(dtoDb);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

        if (dtoDb.getCodPassToken() != null && !dtoDb.getCodPassToken().equals(dto.getCodPassToken())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_OUTDATED_RECORD));
        }

        dto.setCodPassTokenSave(System.currentTimeMillis());
    }

    @Override
    protected void beforeFindById(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAtributo() == null
                || dto.getAtributo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
        // No queremos lanzar ningún error si el resultado es nulo
    }

    public List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException {
        List<AbonadoAtributoCCDTO> resultado = null;
        try {
            if (dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getId() <= 0) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        new Exception("obtenerAtributosAbonado(AbonadoAtributoCCDTO dto): no id cliente"));
            }

            resultado = getDao().obtenerAtributosAbonado(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return resultado;
    }

    public List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException {
        List<AbonadoAtributoCCDTO> list = null;

        if (dto == null || dto.getAtributo() == null || dto.getAtributo().getId() == null || dto.getAbonado() == null
                || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Paramaetros");
        }
        try {
            list = getDao().obtenerHistoricoAtributosAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
        return list;
    }

    @Override
    protected void beforeDelete(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getId() <= 0 || dto.getAtributo() == null
                || dto.getAtributo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, new Exception("beforeDelete(AbonadoAtributoCCDTO dto): no id cliente"));
        }
    }

    public void deleteAllByAttrib(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException {
        try {
            if (dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getId() <= 0 || dto.getAtributo() == null
                    || dto.getAtributo().getId() == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT,
                        new Exception("deleteAllByAttrib(AbonadoAtributoCCDTO dto): no id cliente"));
            }

            getDao().deleteAllByAttrib(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AbonadoAtributoCCDTO> obtenerContratosPortabilidadesMasMovil() throws BusinessException {
        AbonadoAtributoCCDTO dto = new AbonadoAtributoCCDTO();
        dto.setId(Constantes.Atributos.MASMOVIL_CONTRATO_PORTABILIDAD); // usamos el id para filtrar atributos de tipo contrato.
        dto.setAtributo(new AtributosDTO(Constantes.Atributos.MASMOVIL_PORTABILIDAD_EN_CURSO));
        try {
            return getDao().obtenerContratosPortabilidadesMasMovil(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }
}