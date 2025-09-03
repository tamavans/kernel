package es.gossan.kernel.app.co.cajas.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.dto.app.co.cajas.CajaCODTO;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import es.gossan.kernel.app.co.cajas.ControladorCajasEnum;
import es.gossan.kernel.app.co.cajas.mapper.CajasCOMapper;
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
public class CajasCOBusiness extends AdapterBasicBusiness<CajaCODTO, CajasCOMapper> implements ICajasCOBusiness {

    private static final long serialVersionUID = 2056635177097886642L;

    private static final Logger logger = LoggerFactory.getLogger(CajasCOBusiness.class);

    private transient IContextApp contextApp;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);

        dto.setFecCreacion(new Date());
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            dto.setTxtUsuarioAlta(user.getUsername());
        } else {
            dto.setTxtUsuarioAlta("Desconocido");
            logger.warn("{} >>> beforeCreate: - Usuario desconocido -", this.getClass());
        }
    }

    @Override
    protected void afterCreate(CajaCODTO dto, CajaCODTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);
        CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
        cabecera.setCaja(dto);
        cabecera.setImpInicial(0d);
        cabecerasCajaCOBusiness.create(cabecera);
        dto.setCabecera(cabecera);
    }

    @Override
    protected void beforeModify(CajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(CajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        List<CajasUsuariosCODTO> clist = null;
        List<CabecerasCajaCODTO> list = null;
        CabecerasCajaCODTO filtro = null;
        CajasUsuariosCODTO filtroCaja = null;

        filtro = new CabecerasCajaCODTO();
        filtro.setCaja(dto);
        // valida que las cabeceras abiertas no tengan operaciones y q no existan cabeceras cerradas.
        list = cabecerasCajaCOBusiness.obtenerCabecerasVacias(filtro);
        if (list == null || list.isEmpty()) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CAJAS_CO_MESSAGE_DELETE_OPERACIONES_ASOCIADAS));
        } else {
            for (CabecerasCajaCODTO item : list) {
                // Valida si tiene operaciones asignadas la cabecera no cerrada.
                if (item.getId() != null && item.getId().longValue() < 0) {
                    throw new RuleException(
                            utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CAJAS_CO_MESSAGE_DELETE_ARQUEOS_ASOCIADOS));
                }
                for (CabecerasCajaCODTO ele : list) {
                    cabecerasCajaCOBusiness.delete(ele);
                }
            }
        }

        filtroCaja = new CajasUsuariosCODTO();
        filtroCaja.setCodCaja(dto.getId());
        clist = cajasUsuariosCOBusiness.find(filtroCaja);
        if (clist != null && !clist.isEmpty()) {
            // Borramos todas las cajas asociadas.
            for (CajasUsuariosCODTO item : clist) {
                cajasUsuariosCOBusiness.delete(item);
            }
        }
    }

    @Override
    public boolean operacionesEnCurso(CajaCODTO dto) throws BusinessException {
        if (dto != null && dto.getId() != null) {
            try {
                Long value = getDao().operacionesEnCurso(dto);
                return value != null && value.longValue() > 0;
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan parametros");
        }
    }

    @Override
    public CajaCODTO cajaActiva() throws BusinessException, RuleException, ApiException {
        CajaCODTO caja = null;
        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
            filtro.setTxtUsuario(user.getUsername());

            List<CajasUsuariosCODTO> cajasUsuariosList = cajasUsuariosCOBusiness.find(filtro);

            if (cajasUsuariosList != null && !cajasUsuariosList.isEmpty()) {
                caja = new CajaCODTO(cajasUsuariosList.get(0).getCodCaja());
            }
        }
        return caja;
    }

    @Override
    public boolean bloquearCaja(Long codCaja) {
        return ControladorCajasEnum.instance.bloquearCaja(getKeyCajaBloqueada(codCaja));
    }

    @Override
    public void liberarCaja(Long codCaja) {
        ControladorCajasEnum.instance.liberarCaja(getKeyCajaBloqueada(codCaja));
    }

    @Override
    public boolean estaBloqueada(Long codCaja) {
        return ControladorCajasEnum.instance.estaBloqueada(getKeyCajaBloqueada(codCaja));
    }

    private String getKeyCajaBloqueada(Long codCaja) {
        final String sessionName = contextApp.getProfile().name();
        return sessionName.concat(String.valueOf(codCaja));
    }

    private void validate(CajaCODTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_CAJASCO_BUSINESS, GenericErrorEnum.ERROR_0002,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CAJAS_CO_FIELD_NAME);

        if (dto.getName().length() > CajaCODTO.NAME_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_CAJASCO_BUSINESS, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CAJAS_CO_FIELD_NAME, dto.getName().length(), CajaCODTO.NAME_SIZE);

        if (!StringUtils.isBlank(dto.getDescription()) && dto.getDescription().length() > CajaCODTO.DESCRIPTION_SIZE)
            throw new RuleException(ClassIdEnum.CLASS_CAJASCO_BUSINESS, GenericErrorEnum.ERROR_0007,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CAJAS_CO_FIELD_DESCRIPTION, dto.getDescription().length(),
                    CajaCODTO.DESCRIPTION_SIZE);

        if (dto.getIndDefecto() != null && (dto.getIndDefecto() < CajaCODTO.IND_DEFECTO_MIN || dto.getIndDefecto() > CajaCODTO.IND_DEFECTO_MAX))
            throw new RuleException(ClassIdEnum.CLASS_CAJASCO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CAJAS_CO_FIELD_IND_ORDEN);

        if (dto.getCodCtaContable() != null && dto.getCodCtaContable() < CajaCODTO.IND_DEFECTO_MIN)
            throw new RuleException(ClassIdEnum.CLASS_CAJASCO_BUSINESS, GenericErrorEnum.ERROR_0012,
                    FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CAJAS_CO_FIELD_COD_CTA_CONTABLE);

        if (existsName(dto) > 0)
            throw new RuleException(ClassIdEnum.CLASS_CAJASCO_BUSINESS, GenericErrorEnum.ERROR_0013);
    }

    private Long existsName(CajaCODTO dto) throws BusinessException {
        try {
            return getDao().existsName(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    public void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }
}