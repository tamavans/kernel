package es.gossan.kernel.app.it.verifactu.business;

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.ResultadoVerificacionVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IVerificacionAnomaliasVFBusiness {

    public EventoVFDTO generarEventoInicial(EventoVFDTO... eventos) throws BusinessException, RuleException, ApiException;

    public ResultadoVerificacionVFDTO verificar(EventoVFDTO evento) throws BusinessException, RuleException, ApiException;

    public EventoVFDTO generarEventoInicial(RegistroVFDTO... registros) throws BusinessException, RuleException, ApiException;

    public ResultadoVerificacionVFDTO verificar(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException;
}
