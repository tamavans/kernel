package es.gossan.kernel.system.ssh;

import java.io.ByteArrayOutputStream;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.utils.CallBackAction;

public interface ISSHBusiness {

    CallBackAction getCba();

    void setCba(CallBackAction cba);

    int createConexionSSH(String comando, ByteArrayOutputStream baos) throws BusinessException;

    int ejecutarComando(FinalParamGSEnum comando, String... args) throws BusinessException, RuleException;

    int ejecutarComando(String comando, String... args) throws BusinessException, RuleException;

    boolean comprobarEstadoProceso();

    void arrancarProcesoFactuacion() throws BusinessException, RuleException;

    void pararProcesoFactuacion() throws BusinessException, RuleException;

    void pararProcesoFactuacionBackground() throws BusinessException, RuleException;
}
