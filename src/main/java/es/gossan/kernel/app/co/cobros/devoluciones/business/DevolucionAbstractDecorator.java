package es.gossan.kernel.app.co.cobros.devoluciones.business;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.DevolucionDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.kernel.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness.Filters;

public abstract class DevolucionAbstractDecorator implements IDevolucionesBancarias {

    private static final Logger logger = LoggerFactory.getLogger(DevolucionAbstractDecorator.class);

    protected IParamGSBusiness paramGSBusiness;
    protected IFacturaBIBusiness facturaBIBusiness;
    protected IClienteCCBusiness clienteCCBusiness;

    private IDevolucionesBancarias componenteDevolucion;

    protected List<Long> seriesFacturacionListaNegra = new ArrayList<>();

    protected void comprobarRequisitosDecorador(DevolucionDTO dto) throws RuleException {
    }

    protected abstract ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Carga los parámetros de la funcionalidad atendiendo a las característica de la devolución
     */
    protected abstract void cargarParametros(Filters paramFilters);

    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        this.componenteDevolucion.comprobarRequisitos(dto);
        comprobarRequisitosDecorador(dto);
    }

    @Override
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException, ApiException {
        ErroresRecepcionCSBDTO error = componenteDevolucion.aplicarDevolucion(dto);

        if (error == null) {
            NumSerieBIDTO serie = null;
            FacturaBIDTO factura = null;
            ClienteCCDTO cliente = null;

            if (dto.getCartera() != null && dto.getCartera().getId() != null) {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCartera().getCodCliente()));

                // Si la factura está informada obtenemos la serie de esta, en otro caso la obtenemos del cliente
                if (dto.getCartera().getFactura() != null && dto.getCartera().getFactura().getId() != null) {
                    factura = facturaBIBusiness.findById(dto.getCartera().getFactura());
                    serie = factura.getNumSerieBIDTO();
                } else {
                    serie = cliente.getNumSerie();
                }
            }

            if (!enSeriesFacturacionListaNegra(serie)) {
                Filters paramFilters = null;

                if (serie != null) {
                    paramFilters = new Filters();
                    paramFilters.setCodNumSerie(serie.getId());
                }

                if (factura != null) {
                    if (paramFilters == null)
                        paramFilters = new Filters();

                    paramFilters.setIndTipoDocumento(factura.getTipDocum());
                    paramFilters.setFechaEmision(factura.getFecEmision());
                }

                if (cliente != null) {
                    if (paramFilters == null)
                        paramFilters = new Filters();

                    paramFilters.setCodCatCliente(cliente.getCatCliente().getId());
                }

                cargarParametros(paramFilters);

                error = aplicarDevolucionDecorador(dto);
            }
        }

        return error;
    }

    protected void cargarSeriesFacturacionListaNegra(FinalParamGSEnum finalParam) {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(finalParam);
            if (param != null) {
                String[] valorMultiple = param.getValorMultiple();

                if (valorMultiple != null) {
                    for (String valor : valorMultiple) {
                        seriesFacturacionListaNegra.add(Long.parseLong(valor.trim()));
                    }
                }
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }
    }

    /**
     * Indica si una serie de facturación está en la lista negra del decorador
     * 
     * @param serie
     *            Serie de facturación
     * @return True si está en la lista negra y false en caso contrario
     */
    private boolean enSeriesFacturacionListaNegra(NumSerieBIDTO serie) {
        if (!seriesFacturacionListaNegra.isEmpty() && serie != null) {
            return seriesFacturacionListaNegra.contains(serie.getId());
        }

        return false;
    }

    public void setComponenteDevolucion(IDevolucionesBancarias componenteDevolucion) {
        this.componenteDevolucion = componenteDevolucion;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }
}
