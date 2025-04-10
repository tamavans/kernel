package es.gossan.kernel.core.v2;

import java.io.Serializable;
import java.util.List;

import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

/**
 * Interfaz base para la lógica de negocio, proporcionando métodos para la gestión de entidades y su ciclo de vida.
 *
 * @param <E>
 *            Tipo del DTO principal gestionado por la lógica de negocio.
 * @param <F>
 *            Tipo del DTO utilizado como criterio de búsqueda.
 */
public interface IBasicBusiness<E extends BasicDTO, F extends BasicDTO> extends Serializable {

    /**
     * Inicializa el componente de negocio. Puede ser utilizado para cargar configuraciones o preparar el estado inicial.
     */
    void init();

    /**
     * Crea una nueva entidad en el sistema.
     *
     * @param dto
     *            DTO a crear.
     * @return La entidad creada con sus valores actualizados (por ejemplo, su identificador).
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    E create(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * Elimina una entidad del sistema.
     *
     * @param dto
     *            DTO a eliminar, obligatorio informar el id.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    void delete(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * Modifica una entidad existente en el sistema.
     *
     * @param dto
     *            DTO a modificar con los datos actualizados, obligatorio informar el id.
     * @return La entidad actualizada.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    E modify(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * Busca una entidad por su identificador.
     *
     * @param dto
     *            DTO a buscar, obligatorio informar el id.
     * @return La entidad correspondiente si se encuentra en el sistema.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     * @throws ApiException
     *             Si no se encuentra la entidad.
     */
    E findById(E dto) throws BusinessException, RuleException, ApiException;

    /**
     * Busca una entidad por su identificador.
     *
     * @param dto
     *            DTO a buscar, obligatorio informar el id.
     * @param throwExceptionWhenResponseIsEmpty
     *            Establece si se lanzará una excepción si DTO es nulo.
     * @return La entidad correspondiente si se encuentra en el sistema.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     * @throws ApiException
     *             Si throwExceptionWhenResponseIsEmpty y no se encuentra la entidad.
     */
    E findById(E dto, boolean throwExceptionWhenResponseIsEmpty) throws BusinessException, RuleException, ApiException;

    /**
     * Recupera todas las entidades disponibles en el sistema.
     *
     * @return Lista de todas las entidades registradas.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    List<E> findAll() throws BusinessException, RuleException, ApiException;

    /**
     * Busca entidades basadas en los criterios proporcionados.
     *
     * @param criterial
     *            DTO con los criterios de búsqueda.
     * @return Lista de entidades que coinciden con los criterios.
     * @throws BusinessException
     *             Si ocurre un error en la lógica de negocio.
     * @throws RuleException
     *             Si la operación no cumple con las reglas de negocio.
     * @throws ApiException
     *             Si ocurre un error en la lógica de negocio que puede ser reportado a los clientes del API.
     */
    List<E> find(F criterial) throws BusinessException, RuleException, ApiException;
}
