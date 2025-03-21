package es.gossan.kernel.system.param.business;

import java.util.Date;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.mapper.ParamGSMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IParamGSBusiness extends IBasicBusiness<ParamGSDTO, ParamGSMapper> {

    public static class Filters {
        private Long codNumSerie; // Código de serie
        private Long indTipoDocumento; // Indicador de tipo de documento en factura
        private Date fechaEmision; // Fecha emisión factura
        private Long codCatCliente; // Código categoría de cliente

        public Long getCodNumSerie() {
            return codNumSerie;
        }

        public void setCodNumSerie(Long codNumSerie) {
            this.codNumSerie = codNumSerie;
        }

        public Long getIndTipoDocumento() {
            return indTipoDocumento;
        }

        public void setIndTipoDocumento(Long indTipoDocumento) {
            this.indTipoDocumento = indTipoDocumento;
        }

        public Date getFechaEmision() {
            return fechaEmision;
        }

        public void setFechaEmision(Date fechaEmision) {
            this.fechaEmision = fechaEmision;
        }

        public Long getCodCatCliente() {
            return codCatCliente;
        }

        public void setCodCatCliente(Long codCatCliente) {
            this.codCatCliente = codCatCliente;
        }
    }

    ParamGSDTO obtenerParametro(FinalParamGSEnum param) throws BusinessException;

    String obtenerValor(FinalParamGSEnum parametro) throws BusinessException;

    String obtenerValor(String parametro) throws BusinessException;

    ParamGSDTO obtenerParametro(String param) throws BusinessException;

    String obtenerValor(FinalParamGSEnum parametro, String defecto) throws BusinessException;

    String obtenerValor(String parametro, String defecto) throws BusinessException;

    ParamGSDTO obtenerParametro(FinalParamGSEnum parametro, Filters filters) throws BusinessException;

    ParamGSDTO obtenerParametro(String parametro, Filters filters) throws BusinessException;

    void persistirValor(String parametro, String valor) throws BusinessException, RuleException, ApiException;
}