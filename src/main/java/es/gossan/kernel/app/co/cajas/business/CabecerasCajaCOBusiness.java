package es.gossan.kernel.app.co.cajas.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.co.cajas.ArqueosCODTO;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.kernel.app.co.cajas.mapper.CabecerasCajaCOMapper;
import es.gossan.kernel.config.IContextApp;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CabecerasCajaCOBusiness extends AdapterBasicBusiness<CabecerasCajaCODTO, CabecerasCajaCOMapper> implements ICabecerasCajaCOBusiness {

    private static final long serialVersionUID = -9210807774499091811L;

    private transient IContextApp contextApp;
    private IArqueosCOBusiness arqueosCOBusiness;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(CabecerasCajaCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getCaja() == null || dto.getCaja().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_CAJA_OBL));
        }
        if (dto.getImpInicial() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_IMPINI_OBL));
        }
        dto.setFecApertura(new Date());
    }

    @Override
    public void cerrarCaja(CabecerasCajaCODTO dto) throws BusinessException, RuleException, ApiException {
        GosUserDTO user = null;

        if (dto == null || dto.getImpTotal() == null || dto.getImpTotal().doubleValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_IMP_TOTAL));
        }

        if (dto.getArqueos() == null || dto.getArqueos().isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_RECUENTO));
        }

        for (ArqueosCODTO item : dto.getArqueos()) {
            if (item.getNumCantidad() != null && item.getNumCantidad().intValue() < 0) {
                // Se ha relizado un arqueo negativo en la moneda x, revise el recuento.
                throw new RuleException(
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_VNEGATIVO, item.getMoneda().getName()));
            }
        }

        boolean encontrado = false;

        if (dto.getImpSobrante() != null || dto.getImpFaltante() != null) {
            for (ArqueosCODTO item : dto.getArqueos()) {
                if (item.getNumCantidad() != null && item.getNumCantidad().intValue() > 0) {
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CABECERA_CAJA_CO_VALIDA_ARQUEO_VACIO));
                // No se ha informado ninguna cantidad en el arqueo revise el recuento.
            }
        }

        user = contextApp.getUser();
        if (user != null && !StringUtils.isBlank(user.getUsername())) {
            dto.setTxtUsuario(user.getUsername());
        } else {
            dto.setTxtUsuario("Usuario Desconocido");
        }
        dto.setFecCierre(new Date());

        try {
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        for (ArqueosCODTO item : dto.getArqueos()) {
            if (item.getNumCantidad() != null && item.getNumCantidad().intValue() > 0) {
                item.setCabecera(dto);
                arqueosCOBusiness.create(item);
            }
        }

        CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
        cabecera.setCaja(dto.getCaja());
        cabecera.setImpInicial(dto.getImpTotal());
        create(cabecera);
    }

    @Override
    public List<CabecerasCajaCODTO> obtenerCabecerasVacias(CabecerasCajaCODTO dto) throws BusinessException {
        if (dto == null || dto.getCaja() == null || dto.getCaja().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan parametros");
        }
        try {
            return getDao().obtenerCabecerasVacias(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean estaCabCajaCerrada(CabecerasCajaCODTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Fata id");
        }
        try {
            Long result = getDao().estaCabCajaCerrada(dto);
            return result != null && result.longValue() >= 1;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), ex));
        }
    }

    @Override
    public CabecerasCajaCODTO findCabeceraActiva() throws BusinessException, RuleException, ApiException {
        CabecerasCajaCODTO cabeceraCaja = null;

        GosUserDTO user = contextApp.getUser();
        if (user != null) {
            CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
            filtro.setTxtUsuario(user.getUsername());

            List<CajasUsuariosCODTO> cajasUsuariosList = cajasUsuariosCOBusiness.find(filtro);

            if (cajasUsuariosList != null && !cajasUsuariosList.isEmpty()) {
                CabecerasCajaCODTO cabeceraCajaFind = new CabecerasCajaCODTO();
                cabeceraCajaFind.setCaja(new CajasCODTO(cajasUsuariosList.get(0).getCodCaja()));
                cabeceraCajaFind.setActiva(true);

                List<CabecerasCajaCODTO> cabecerasCajaList = find(cabeceraCajaFind);

                if (cabecerasCajaList != null && !cabecerasCajaList.isEmpty()) {
                    cabeceraCaja = cabecerasCajaList.get(0);
                }
            }
        }

        return cabeceraCaja;
    }

    public void setContextApp(IContextApp contextApp) {
        this.contextApp = contextApp;
    }

    public void setArqueosCOBusiness(IArqueosCOBusiness arqueosCOBusiness) {
        this.arqueosCOBusiness = arqueosCOBusiness;
    }

    public void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }
}