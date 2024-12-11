package es.gossan.kernel.app.it.avatel.atenea;

import java.util.ArrayList;
import java.util.List;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.it.atenea.model.customer.AteneaDocumentType;
import es.gossan.it.atenea.model.customer.CustomerType;
import es.gossan.it.atenea.model.customer.NewOwner;
import es.gossan.it.atenea.model.customer.UpdateCustomer;

public enum GetUpdateCustomerRequest {
    from;

    public UpdateCustomer customer(ClienteCCDTO customer) {
        UpdateCustomer updateCustomer = new UpdateCustomer();

        updateCustomer.setNewOwner(createOwner(customer));

        return updateCustomer;
    }

    public UpdateCustomer customer(ClienteCCDTO customer, List<AbonadosCCDTO> subscriber) {
        UpdateCustomer updateCustomer = new UpdateCustomer();

        List<String> numbers = new ArrayList<>();
        for (AbonadosCCDTO item : subscriber) {
            numbers.add(item.getTxtTerminal());
        }
        updateCustomer.setNumbers(numbers);

        updateCustomer.setNewOwner(createOwner(customer));

        return updateCustomer;
    }

    private NewOwner createOwner(ClienteCCDTO customer) {
        NewOwner owner = new NewOwner();
        owner.setCustomerId(String.valueOf(customer.getId()));

        owner.setDocument(customer.getTxtIndfiscal());
        owner.setDocumentType(getFiscalType(customer));

        if (owner.getDocumentType().equals(AteneaDocumentType.CIF.value())) {
            owner.setSocialReason(customer.getTxtNombre());
            owner.setType(CustomerType.EMPRESA.value());
        } else {
            owner.setName(customer.getTxtNombre());
            owner.setFirstName(customer.getTxtApellido());
            owner.setLastName(customer.getTxtLastApellido());
            owner.setType(CustomerType.PARTICULAR.value());
        }

        if (customer.getNacionalidad() != null && customer.getNacionalidad().getId() != null) {
            owner.setNacionalidad(String.valueOf(customer.getNacionalidad().getId()));
        } else {
            owner.setNacionalidad("");
        }
        return owner;
    }

    private int getFiscalType(ClienteCCDTO dto) {
        if (dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.CIF.getValue())) {
            return AteneaDocumentType.CIF.value();
        } else if (dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.PASAPORTE.getValue())) {
            return AteneaDocumentType.PAS.value();
        } else if (dto.getTipoIdentificador().getId().equals(TipoIdentificacionEnum.NIE.getValue())) {
            return AteneaDocumentType.NIE.value();
        }
        return AteneaDocumentType.NIF.value();
    }

}
