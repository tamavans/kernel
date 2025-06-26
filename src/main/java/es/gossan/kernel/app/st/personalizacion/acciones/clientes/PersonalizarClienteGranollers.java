package es.gossan.kernel.app.st.personalizacion.acciones.clientes;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.kernel.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.kernel.app.st.personalizacion.entidades.IPersonalizarEntidades;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PersonalizarClienteGranollers implements IPersonalizarEntidades<ClienteCCDTO> {

    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;

    @Override
    public void personalizar(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        // En Granolles si la forma de pago del cliente es domiciliación, la referencia de la remesa se crea en la creación/edición del cliente y
        // no en el momento de la facturación
        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19().getValue() > 0) {
            ReferenciasRemesaCODTO rrco = new ReferenciasRemesaCODTO();
            rrco.setCodCliente(dto.getId());
            rrco.setTxtCtaAct(dto.getTxtNumformatopago());
            referenciasRemesaCOBusiness.create(rrco);
        }
    }

    public void setReferenciasRemesaCOBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
    }
}
