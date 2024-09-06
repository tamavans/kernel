package es.gossan.kernel.app.ra.llamadas.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.AnomaliaRADTO;
import es.gossan.common.dto.app.ra.llamadas.BolsasMinutosRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.kernel.app.ra.llamadas.mapper.AnomaliaRAMapper;
import es.gossan.kernel.app.ra.tarificacion.business.IAnomaliaRABusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AnomaliaRABusiness extends AdapterBasicBusiness<AnomaliaRADTO, AnomaliaRAMapper> implements IAnomaliaRABusiness {

    private static final long serialVersionUID = 142673854653136317L;

    private IBolsasMinutosRABusiness bolsasMinutosRABusiness;
    private IAcumuladoRABusiness acumuladoRABusiness;
    private ILlamadaRABusiness llamadaRABusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    public void crearAnomaliaCliente(AnomaliaRADTO dto) throws BusinessException {
        if (dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Falta el parametro codigo de cliente");
        }
        try {
            this.getDao().crearAnomaliaCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void prepararRetasa(AnomaliaRADTO dto) throws BusinessException {

        if (dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Falta el parametro codigo de cliente");
        }

        try {
            // no retasan tipso de llamadas entre 10 y 19 incluidos
            crearAnomaliaCliente(dto);

            LlamadaRADTO llamada = new LlamadaRADTO();
            llamada.setCodCliente(dto.getCodCliente());
            llamada.setCodCarrier(dto.getCodCarrier());
            llamadaRABusiness.delete(llamada);

            AcumuladoRADTO acumulado = new AcumuladoRADTO();
            acumulado.setCodCliente(dto.getCodCliente());
            acumulado.setCodOperador(dto.getCodCarrier());
            acumuladoRABusiness.delete(acumulado);

            BolsasMinutosRADTO bolsa = new BolsasMinutosRADTO();
            bolsa.setCodCliente(dto.getCodCliente());
            bolsasMinutosRABusiness.delete(bolsa);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

    @Override
    public int prepararRetasaPorBloques(AnomaliaRADTO dto) throws BusinessException {
        try {
            return this.getDao().prepararRetasaPorBloques(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public List<AnomaliaRADTO> obtenerCarriers(AnomaliaRADTO dto) throws BusinessException {
        try {
            return this.getDao().obtenerCarriers(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public Date findIniLlamada(AnomaliaRADTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumMovil1())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
        try {
            return getDao().findIniLlamada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public Long consultaTotalAnomalias(AnomaliaRADTO dto) throws BusinessException {
        try {
            return getDao().consultaTotalAnomalias(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    public List<AnomaliaRADTO> consultaAgrupadaAnomalias() throws BusinessException {
        try {
            return getDao().consultaAgrupadaAnomalias(new AnomaliaRADTO());
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setBolsasMinutosRABusiness(IBolsasMinutosRABusiness bolsasMinutosRABusiness) {
        this.bolsasMinutosRABusiness = bolsasMinutosRABusiness;
    }

    public void setAcumuladoRABusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        this.acumuladoRABusiness = acumuladoRABusiness;
    }

    public void setLlamadaRABusiness(ILlamadaRABusiness llamadaRABusiness) {
        this.llamadaRABusiness = llamadaRABusiness;
    }

}