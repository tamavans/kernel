package es.gossan.kernel.app.it.verifactu.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ISistemaInformaticoBusiness<R> {

    static final String ID_SISTEMA_INFORMATICO = "01";
    static final String NOMBRE_SISTEMA_INFORMCATICO = "Gossan";
    static final String NIF = "B83699363";
    static final String NOMBRE_RAZON = "Gossan Software Sal";

    R generar() throws RuleException, BusinessException, ApiException;

}
