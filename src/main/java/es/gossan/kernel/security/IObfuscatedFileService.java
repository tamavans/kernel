package es.gossan.kernel.security;

import java.io.InputStream;
import java.nio.file.Path;

import es.gossan.kernel.core.exceptions.BusinessException;

/**
 * Servicio genérico para gestionar archivos de manera segura.
 * <p>
 * Permite almacenar, recuperar, comprobar existencia y eliminar archivos identificados por un ID único. Los archivos pueden ser cifrados o
 * gestionados de forma segura según la implementación concreta del servicio.
 * </p>
 *
 * <p>
 * Las implementaciones pueden decidir cómo y dónde se almacenan los archivos: en disco, base de datos, almacenamiento en la nube, etc.
 * </p>
 *
 * <p>
 * Todos los métodos pueden lanzar {@link BusinessException} en caso de errores de negocio o de seguridad durante la operación.
 * </p>
 */
public interface IObfuscatedFileService {

    /**
     * Comprueba si existe un archivo identificado por el ID dado.
     *
     * @param id
     *            identificador único del archivo
     * @return {@code true} si el archivo existe, {@code false} en caso contrario
     * @throws BusinessException
     *             si ocurre un error al acceder al almacenamiento
     */
    boolean exists(String id) throws BusinessException;

    /**
     * Almacena un archivo de manera segura.
     *
     * @param id
     *            identificador único con el que se almacenará el archivo
     * @param input
     *            flujo de datos que contiene el archivo a almacenar
     * @throws BusinessException
     *             si ocurre un error durante la operación de almacenamiento
     */
    void save(String id, InputStream input) throws BusinessException;

    /**
     * Recupera el archivo asociado al ID dado.
     *
     * @param id
     *            identificador único del archivo
     * @return {@link InputStream} con el contenido del archivo
     * @throws BusinessException
     *             si el archivo no existe o ocurre un error durante la recuperación
     */
    InputStream recover(String id) throws BusinessException;

    /**
     * Elimina el archivo asociado al ID dado.
     *
     * @param id
     *            identificador único del archivo
     * @throws BusinessException
     *             si el archivo no existe o ocurre un error durante la eliminación
     */
    void delete(String id) throws BusinessException;

    /**
     * Obtiene la ruta asociada al ID dato.
     * 
     * @param id
     *            identificador único del archivo
     * @return ruta asociada al ID dato
     */
    Path getPath(String id) throws BusinessException;
}
