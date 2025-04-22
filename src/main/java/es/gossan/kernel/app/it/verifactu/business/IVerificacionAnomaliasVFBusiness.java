package es.gossan.kernel.app.it.verifactu.business;

import java.util.List;
import java.util.Map.Entry;

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IVerificacionAnomaliasVFBusiness {

    public void generarEventoInicial(EventoVFDTO... eventos) throws BusinessException, RuleException, ApiException;

    public List<Entry<String, Boolean>> verificar(EventoVFDTO evento) throws BusinessException, RuleException, ApiException;

    public void generarEventoInicial(RegistroVFDTO... registros) throws BusinessException, RuleException, ApiException;

    public List<Entry<String, Boolean>> verificar(RegistroVFDTO registro) throws BusinessException, RuleException, ApiException;
}
