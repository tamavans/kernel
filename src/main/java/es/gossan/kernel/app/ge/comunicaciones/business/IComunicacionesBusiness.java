package es.gossan.kernel.app.ge.comunicaciones.business;

import es.gossan.common.dto.app.ge.comunicaciones.ComunicacionesDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarAlarmasDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarCorreosConsultaDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsBuscadorDTO;
import es.gossan.common.dto.app.ge.comunicaciones.EnviarSmsConsultaDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IComunicacionesBusiness {

    long generarComunicacionesDevoluciones() throws BusinessException, RuleException, ApiException;

    long avanzarIncidenciasEnBloque(ComunicacionesDTO dto) throws BusinessException;

    void enviarCorreosConsulta(EnviarCorreosConsultaDTO dto);

    void enviarAlarmas(EnviarAlarmasDTO dto);

    boolean isActiveProcEnvioAlarmas();

    void enviarSmsConsulta(EnviarSmsConsultaDTO dto);

    void enviarSmsBuscador(EnviarSmsBuscadorDTO dto) throws BusinessException, ApiException, RuleException;

    void enviarCorreosBuscador(EnviarCorreosBuscadorDTO dto) throws BusinessException, ApiException, RuleException;
}
