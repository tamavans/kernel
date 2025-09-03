package es.gossan.kernel.app.bi.facturacion.business;

import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ClienteDescuentoBIDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.helpers.validations.ValidationUtils;
import es.gossan.kernel.app.bi.facturacion.mapper.ClientesDescuentosBIMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.v2.AdapterBasicBusiness;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClientesDescuentosBIBusiness extends AdapterBasicBusiness<ClienteDescuentoBIDTO, ClienteDescuentoBIDTO, ClientesDescuentosBIMapper>
        implements IClientesDescuentosBIBusiness {

    private static final long serialVersionUID = 8495330210939388087L;

    private static final String NUM_CONTADOR_ORIG = "numContadorOrig";
    private static final String NUM_CONTADOR_DESC = "numContadorDesc";
    private static final String CONCEPTO = "concepto";
    private static final String AGRUPACION = "agrupacion";
    private static final String CLIENTE = "cliente";
    private static final String CONCEPTO_ID = "concepto.id";
    private static final String AGRUPACION_ID = "agrupacion.id";
    private static final String CLIENTE_ID = "cliente.id";

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(ClienteDescuentoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(ClienteDescuentoBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_CLIENTES_DESCUENTOS_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        validate(dto);
    }

    private void validate(ClienteDescuentoBIDTO dto) {
        Objects.requireNonNull(dto.getCliente(), CLIENTE);
        Objects.requireNonNull(dto.getCliente().getId(), CLIENTE_ID);
        ValidationUtils.requirePositive(dto.getCliente().getId(), CLIENTE_ID);

        Objects.requireNonNull(dto.getAgrupacion(), AGRUPACION);
        Objects.requireNonNull(dto.getAgrupacion().getId(), AGRUPACION_ID);
        ValidationUtils.requirePositive(dto.getAgrupacion().getId(), AGRUPACION_ID);

        Objects.requireNonNull(dto.getConcepto(), CONCEPTO);
        Objects.requireNonNull(dto.getConcepto().getId(), CONCEPTO_ID);
        ValidationUtils.requirePositive(dto.getConcepto().getId(), CONCEPTO_ID);

        Objects.requireNonNull(dto.getNumContadorDesc(), NUM_CONTADOR_DESC);
        ValidationUtils.requirePositive(dto.getNumContadorDesc(), NUM_CONTADOR_DESC);

        Objects.requireNonNull(dto.getNumContadorOrig(), NUM_CONTADOR_ORIG);
        ValidationUtils.requirePositive(dto.getNumContadorOrig(), NUM_CONTADOR_ORIG);
    }

    @Override
    protected void beforeDelete(ClienteDescuentoBIDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_CLIENTES_DESCUENTOS_BI_BUSINESS, GenericErrorEnum.ERROR_0001);

        boolean hayFiltro = false;

        if (dto.getCliente() != null && dto.getCliente().getId() != null)
            hayFiltro = true;

        if (!hayFiltro && dto.getAgrupacion() != null && dto.getAgrupacion().getId() != null)
            hayFiltro = true;

        if (!hayFiltro && dto.getConcepto() != null && dto.getConcepto().getId() != null)
            hayFiltro = true;

        if (!hayFiltro)
            throw new NoSuchElementException(String.format(Constantes.BusinessExceptionCause.DEBE_ESTABLECER_UNO_DE_LOS_SIGUIENTES_CAMPOS,
                    CLIENTE_ID + ", " + AGRUPACION_ID + " o " + CONCEPTO_ID));
    }
}
