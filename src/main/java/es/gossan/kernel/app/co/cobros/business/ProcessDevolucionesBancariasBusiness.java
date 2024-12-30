package es.gossan.kernel.app.co.cobros.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.bi.facturacion.TipoFicheroDevolucion;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.app.co.cobros.devoluciones.business.IDevolucionesBancariasBussines;
import es.gossan.kernel.app.co.cobros.devoluciones.business.ILecturaDevolucionesFactoryMethod;
import es.gossan.kernel.app.co.cobros.devoluciones.business.ILecturaDevolucionesTemplate;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

public class ProcessDevolucionesBancariasBusiness implements IProcessDevolucionesBancariasBusiness {

    private IUtilsMessages utilsMessages;
    private ILecturaDevolucionesFactoryMethod lecturaDevolucionesFactoryMethod;
    private IDevolucionesBancariasBussines devolucionesBancariasBusiness;

    @Override
    public List<DevolucionDTO> leerDevoucionesDesdeArchivo(GenCSBSEPADTO dto) throws RuleException, BusinessException, ApiException {

        TipoFicheroDevolucion tipoFichero = null;
        List<DevolucionDTO> devoluciones = new ArrayList<>();

        tipoFichero = selecctFileType(dto);
        ILecturaDevolucionesTemplate lecturaDevolucionesTemplate = lecturaDevolucionesFactoryMethod.crearLector(tipoFichero);

        devoluciones = lecturaDevolucionesTemplate.leerDevoluciones(dto);
        return devoluciones;
    }

    @Override
    public ErroresRecepcionCSBDTO procesarDevolucion(DevolucionDTO devolucion) throws RuleException, BusinessException, ApiException {
        devolucionesBancariasBusiness.comprobarRequisitos(devolucion);
        return devolucionesBancariasBusiness.aplicarDevolucion(devolucion);
    }

    private TipoFicheroDevolucion selecctFileType(GenCSBSEPADTO dto) {
        TipoFicheroDevolucion tipoFichero = null;
        if (dto.getTipoFichero() == null || TipoFicheroDevolucion.SEPA_XML.equals(TipoFicheroDevolucion.fromValue(dto.getTipoFichero()))) {
            if (StringUtils.endsWithIgnoreCase(dto.getFileName(), "X9D") || StringUtils.endsWithIgnoreCase(dto.getFileName(), "X9R")) {
                tipoFichero = TipoFicheroDevolucion.SEPA_X9D;
            } else {
                tipoFichero = TipoFicheroDevolucion.SEPA_XML;
            }
        } else {
            tipoFichero = TipoFicheroDevolucion.fromValue(dto.getTipoFichero());
        }
        return tipoFichero;
    }

    @Override
    public List<ErroresRecepcionCSBDTO> validarDevoluciones(List<DevolucionDTO> devoluciones, GenCSBSEPADTO dto)
            throws BusinessException, RuleException {

        List<ErroresRecepcionCSBDTO> errores = new ArrayList<>();
        ErroresRecepcionCSBDTO err = null;

        if (devoluciones != null && !devoluciones.isEmpty()) {
            for (DevolucionDTO d : devoluciones) {
                devolucionesBancariasBusiness.comprobarRequisitos(d);
            }
            for (DevolucionDTO d : devoluciones) {
                try {
                    err = devolucionesBancariasBusiness.aplicarDevolucion(d);
                    if (err != null)
                        errores.add(err);
                } catch (RuleException ex) {
                    err = new ErroresRecepcionCSBDTO();
                    err.setCodigo(d.getRefInterna());
                    err.setNombre(d.getNombre());
                    err.setDetalleError(ex.getMessage());
                    errores.add(err);
                } catch (Exception ex) {
                    err = new ErroresRecepcionCSBDTO();
                    err.setCodigo(d.getRefInterna());
                    err.setNombre(d.getNombre());
                    err.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_GENERICO));
                    errores.add(err);
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
                }
            }
        } else {
            err = new ErroresRecepcionCSBDTO();
            err.setCodigo("Fichero");
            err.setNombre(dto.getFileName());
            err.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_VACIO));
            errores.add(err);
        }

        return errores;
    }

    public void setLecturaDevolucionesFactoryMethod(ILecturaDevolucionesFactoryMethod lecturaDevolucionesFactoryMethod) {
        this.lecturaDevolucionesFactoryMethod = lecturaDevolucionesFactoryMethod;
    }

    public void setDevolucionesBancariasBusiness(IDevolucionesBancariasBussines devolucionesBancariasBusiness) {
        this.devolucionesBancariasBusiness = devolucionesBancariasBusiness;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }
}
