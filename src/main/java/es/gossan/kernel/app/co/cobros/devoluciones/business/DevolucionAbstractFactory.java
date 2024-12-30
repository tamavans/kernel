package es.gossan.kernel.app.co.cobros.devoluciones.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.AbstractFactoryBean;

import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class DevolucionAbstractFactory extends AbstractFactoryBean<IDevolucionesBancarias> {

    public DevolucionAbstractFactory() {
        this.setSingleton(false);
    }

    @Override
    public Class<?> getObjectType() {
        return IDevolucionesBancarias.class;
    }

    @Override
    protected IDevolucionesBancarias createInstance() throws Exception {
        ParamGSDTO param = null;
        DevolucionAbstractDecorator decorador = null;
        DevolucionAbstractDecorator decoTmp = null;

        IParamGSBusiness paramGSBusiness = this.getBeanFactory().getBean(IParamGSBusiness.class);
        Devolucion devolucion = this.getBeanFactory().getBean(Devolucion.class);

        // cargo directo
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGO_DIRECTO_DEVOLUCION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(CargoDirectoDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(devolucion);
            decorador = decoTmp;
        }

        // inicidencia
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(IncidenciaDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
            decorador = decoTmp;
        }

        // cargos extra
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_IMPORTE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(CargosExtrasDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
            decorador = decoTmp;
        }

        // factura inmediata
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_FI_CONCEPTO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            decoTmp = this.getBeanFactory().getBean(FacturaInmediataDevolucionDecorator.class);
            decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
            decorador = decoTmp;
        }

        // MQ
        decoTmp = this.getBeanFactory().getBean(MqDevolucionDecorator.class);
        decoTmp.setComponenteDevolucion(decorador == null ? devolucion : decorador);
        decorador = decoTmp;

        return decorador;
    }
}
