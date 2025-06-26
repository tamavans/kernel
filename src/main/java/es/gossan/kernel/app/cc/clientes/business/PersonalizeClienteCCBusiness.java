package es.gossan.kernel.app.cc.clientes.business;

import java.sql.SQLException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoHerenciaClienteEnum;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.kernel.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.kernel.app.cc.clientes.IClienteCCDTOConverter;
import es.gossan.kernel.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.kernel.app.st.personalizacion.entidades.ContextoPersonalizacionEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;

@Component
@RequestScope
@Lazy
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
class PersonalizeClienteCCBusiness implements IPersonalizeClienteCCBusiness {

    @Autowired(required = true)
    protected transient IUtilsMessages utilsMessages;

    private ClienteCCMapper clienteCCDAO;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IClienteCCDTOConverter clienteCCDTOConverter;
    private ContextoPersonalizacionEntidades contextoPersonalizacionEntidades;

    @Override
    public void personalizeForNew(ClienteCCDTO dto, ClienteCCDTO created) throws BusinessException, RuleException, ApiException {

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValue()) {
                    dto.setDireccion(item.getDireccion());
                }
                item.setCliente(new ClienteCCDTO(created.getId()));
                direccionClienteCCBusiness.create(item);
            }
        }

        if (dto.getCodClienteP() != null) {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(dto.getCodClienteP());
            cliente.setCodTipcliente(TipoHerenciaClienteEnum.CON_HIJOS.getValue());
            try {
                clienteCCDAO.updateSubnivel(cliente);
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }

        createBICliente(dto);

        contextoPersonalizacionEntidades.obtenerPersonalizadorCliente().personalizar(dto);
    }

    private void createBICliente(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        // cliente
        ClientesBIDTO bicliente = clienteCCDTOConverter.toBIDTO(dto);
        try {
            List<PeriodosBIDTO> list = null;
            list = clienteCCDAO.obtenerPeriodoCliente(dto);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }

            clientesBIBusiness.create(bicliente);

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(Calendar.MONTH, +1);

            ClienteCCDTO filtro = new ClienteCCDTO();
            filtro.setCodCliente(dto.getCodCliente());
            filtro.setFecDesde(gc.getTime());
            filtro.setFecHasta(null);

            filtro.setCiclo(new CiclosBIDTO(dto.getCiclo().getId()));

            list = clienteCCDAO.obtenerPeriodoCliente(filtro);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }
            clientesBIBusiness.create(bicliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    public void setClienteCCDAO(ClienteCCMapper clienteCCDAO) {
        this.clienteCCDAO = clienteCCDAO;
    }

    public void setUtilsMessages(IUtilsMessages utilsMessages) {
        this.utilsMessages = utilsMessages;
    }

    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setClienteCCDTOConverter(IClienteCCDTOConverter clienteCCDTOConverter) {
        this.clienteCCDTOConverter = clienteCCDTOConverter;
    }

    public void setContextoPersonalizacionEntidades(ContextoPersonalizacionEntidades contextoPersonalizacionEntidades) {
        this.contextoPersonalizacionEntidades = contextoPersonalizacionEntidades;
    }
}
