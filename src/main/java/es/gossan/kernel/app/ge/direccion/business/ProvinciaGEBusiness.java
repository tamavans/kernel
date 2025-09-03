package es.gossan.kernel.app.ge.direccion.business;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaProvinciaBIDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.kernel.app.bi.facturacion.business.IZonaImpositivaBIBusiness;
import es.gossan.kernel.app.bi.facturacion.business.IZonaImpositivaProvinciaBIBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.ProvinciaGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.ssh.ISSHBusiness;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProvinciaGEBusiness extends AdapterBasicBusiness<ProvinciaGEDTO, ProvinciaGEMapper> implements IProvinciaGEBusiness {

    private static final long serialVersionUID = 851064055401237838L;
    private static final Logger logger = LoggerFactory.getLogger(ProvinciaGEBusiness.class);

    private IZonaImpositivaBIBusiness zonaImpositivaBIBusiness;
    private IZonaImpositivaProvinciaBIBusiness zonaImpositivaProvinciaBIBusiness;
    private ISSHBusiness sshBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ProvinciaGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        List<ProvinciaGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_DEFAULT));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (ProvinciaGEDTO item : list) {
                    if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
                    }
                }
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeModify(ProvinciaGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        List<ProvinciaGEDTO> list = null;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_NAME));
        } else {
            dto.setName(StringUtils.trim(dto.getName()));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_DEFAULT));
        }

        if (dto.getPaisGEDTO() != null && dto.getPaisGEDTO().getId() != null && dto.getPaisGEDTO().getId().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROV_VAL_COUNTRY));
        }

        try {
            list = getDao().exists(dto);
            if (list != null && !list.isEmpty()) {
                for (ProvinciaGEDTO item : list) {
                    if (item.getPaisGEDTO().getId().equals(dto.getPaisGEDTO().getId()) && !dto.getId().equals(item.getId())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
                    }
                }
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeDelete(ProvinciaGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_PROV));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterCreate(ProvinciaGEDTO dto, ProvinciaGEDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvincia;
        Calendar calendar;

        calendar = Calendar.getInstance();
        calendar.set(calendar.get(Calendar.YEAR) - 1, 0, 1, 0, 0, 0);

        zonaImpositivaProvincia = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvincia.setCodProvincia(created.getId());
        if (created.getZonaImpositiva() == null || created.getZonaImpositiva().getId() == null) {
            List<ZonaImpositivaBIDTO> zList = zonaImpositivaBIBusiness.obtenerZonaImpositivaDefault();
            if (zList != null && !zList.isEmpty()) {
                zonaImpositivaProvincia.setCodZonaImpositiva(zList.get(0).getId());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Se solicita crear una provincia sin zona impositiva.");
            }
        } else {
            zonaImpositivaProvincia.setCodZonaImpositiva(created.getZonaImpositiva().getId());
        }
        zonaImpositivaProvincia.setFecDesde(calendar.getTime());

        zonaImpositivaProvinciaBIBusiness.create(zonaImpositivaProvincia);

        try {
            sshBusiness.pararProcesoFactuacionBackground();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected void afterModify(ProvinciaGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvinciaOld;
        List<ZonaImpositivaProvinciaBIDTO> listZonaImpositivaProvincia;
        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvinciaNew;
        Date fechaModificacion = new Date();
        /*
         * Busco la última estrada de la zona impositiva de la provincia
         */
        zonaImpositivaProvinciaOld = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvinciaOld.setCodProvincia(dto.getId());

        listZonaImpositivaProvincia = zonaImpositivaProvinciaBIBusiness.find(zonaImpositivaProvinciaOld);

        if (listZonaImpositivaProvincia != null) {
            /*
             * Sólo puede existir una tupla
             */
            if (listZonaImpositivaProvincia.size() > 1) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                        "Se ha encontrado más de una Zona Impositiva para una Provincia para el último COD_SEC");
            }

            zonaImpositivaProvinciaOld = listZonaImpositivaProvincia.get(0);
        }
        /*
         * Si la zona impositiva no ha sufrido cambio no hacemos nada
         */
        if (!dto.getZonaImpositiva().getId().equals(zonaImpositivaProvinciaOld.getCodZonaImpositiva())) {
            zonaImpositivaProvinciaOld.setFecHasta(fechaModificacion);

            zonaImpositivaProvinciaBIBusiness.modify(zonaImpositivaProvinciaOld);
            /*
             * Creo la nueva entrada con la fecha de cambio
             */
            zonaImpositivaProvinciaNew = new ZonaImpositivaProvinciaBIDTO();
            zonaImpositivaProvinciaNew.setCodProvincia(dto.getId());
            zonaImpositivaProvinciaNew.setCodZonaImpositiva(dto.getZonaImpositiva().getId());
            zonaImpositivaProvinciaNew.setFecDesde(fechaModificacion);

            zonaImpositivaProvinciaBIBusiness.create(zonaImpositivaProvinciaNew);
        }
    }

    @Override
    protected void afterDelete(ProvinciaGEDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        ZonaImpositivaProvinciaBIDTO zonaImpositivaProvincia;

        zonaImpositivaProvincia = new ZonaImpositivaProvinciaBIDTO();
        zonaImpositivaProvincia.setCodProvincia(dto.getId());

        zonaImpositivaProvinciaBIBusiness.delete(zonaImpositivaProvincia);
    }

    public final void setZonaImpositivaProvinciaBIBusiness(IZonaImpositivaProvinciaBIBusiness zonaImpositivaProvinciaBIBusiness) {
        this.zonaImpositivaProvinciaBIBusiness = zonaImpositivaProvinciaBIBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public void setZonaImpositivaBIBusiness(IZonaImpositivaBIBusiness zonaImpositivaBIBusiness) {
        this.zonaImpositivaBIBusiness = zonaImpositivaBIBusiness;
    }

}
