package es.gossan.kernel.app.co.cajas.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.app.co.cajas.mapper.CabecerasCajaCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cajas.CabecerasCajaCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICabecerasCajaCOBusiness extends IBasicBusiness<CabecerasCajaCODTO, CabecerasCajaCOMapper> {
    /**
     * obtiene las cabeceras asociadas a la caja indicada que esten vacias, si ya existe una cabecera cerrada para la caja indicada no devuelve nada.
     * 
     * @param dto
     *            contiene el filtro con el codigo de la caja, este valor será obligatorio.
     * @return listado de cabeceras asociadas con la caja.
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<CabecerasCajaCODTO> obtenerCabecerasVacias(CabecerasCajaCODTO dto) throws BusinessException;

    /**
     * Persiste en el modelo de datos el arqueo realizado por el usuario.
     * 
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     * @throws ApiException
     */
    void cerrarCaja(CabecerasCajaCODTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Indica si la cabecera de la caja se cerró
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    boolean estaCabCajaCerrada(CabecerasCajaCODTO dto) throws BusinessException;

    CabecerasCajaCODTO findCabeceraActiva() throws BusinessException, RuleException, ApiException;

}