package es.gossan.kernel.app.bi.facturacion.business;

import es.gossan.common.dto.app.bi.facturacion.TipoDocumentoEnum;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IBonoSocialBIBusiness {

    BonoSocial getBonoSocial(Long clientId) throws BusinessException;

    boolean isActive() throws BusinessException;

    /**
     * Indica si para un tipo de documento está permitido aplicar el bono social. <br>
     * La configuración de los tipos de documentos permitidos se realiza a través del parámetro de GS_PARAM BONO_SOCIAL_TIPOS_DOCUMENTOS_PERMITIDOS.
     * 
     * @return Es verdadero si <b>tipoDocumento</b> está permitido, falso en caso contrario.
     */
    boolean tipoDocumentoPermitido(TipoDocumentoEnum tipoDocumento) throws BusinessException;

}
