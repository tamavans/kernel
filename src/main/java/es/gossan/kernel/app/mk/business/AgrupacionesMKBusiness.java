package es.gossan.kernel.app.mk.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.bi.facturacion.ClienteDescuentoBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesIndTipoRefEnum;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.bi.facturacion.business.IClientesDescuentosBIBusiness;
import es.gossan.kernel.app.mk.mapper.AgrupacionesMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AgrupacionesMKBusiness extends AdapterBasicBusiness<AgrupacionesMKDTO, AgrupacionesMKMapper> implements IAgrupacionesMKBusiness {

    private static final long serialVersionUID = 2120258194935095899L;

    private IAgrupacionesDescuentosMKBusiness agrupacionesDescuentosMKBusiness;
    private IClientesDescuentosBIBusiness clientesDescuentosBIBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(AgrupacionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto.getIndTipoRef() == null)
            dto.setIndTipoRef(AgrupacionesIndTipoRefEnum.PAQUETES);

        validate(dto);
    }

    @Override
    public List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws RuleException, BusinessException {
        List<AgrupacionesMKDTO> res = null;

        if (dto != null && dto.getPaquete() != null && dto.getPaquete().getId() != null) {
            try {
                res = getDao().obtenerAgrupacionesPaquete(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "No se han informado los parametros obligatorios");
        }
        return res;
    }

    @Override
    public List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
        }
        List<AgrupacionesMKDTO> list = null;
        try {
            list = getDao().obtenerOfertas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return list;
    }

    @Override
    public Map<Long, List<CuadrantesDescuentoMKDTO>> obtenerOfertasPorServicio(AgrupacionesMKDTO dto) throws RuleException, BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, Constantes.BusinessExceptionCause.FALTAN_PARAMETROS);
            }

            // Almacenamos para cada sercicio los cuadrantes de descuentos asociados en la agrupación
            Map<Long, List<CuadrantesDescuentoMKDTO>> cuadrantesDescuentosPorServicios = new HashMap<>();

            List<AgrupacionesMKDTO> agrupacionesList = getDao().obtenerOfertas(dto);

            if (agrupacionesList != null) {

                for (AgrupacionesMKDTO agrupacionLoop : agrupacionesList) {

                    for (AgrupacionesDescuentosMKDTO agrupacionDescuentoLoop : agrupacionLoop.getDescuentos()) {

                        if (agrupacionDescuentoLoop.getCuadrante() != null && agrupacionDescuentoLoop.getCuadrante().getServicio() != null
                                && agrupacionDescuentoLoop.getCuadrante().getServicio().getId() != null) {

                            if (cuadrantesDescuentosPorServicios.containsKey(agrupacionDescuentoLoop.getCuadrante().getServicio().getId())) {
                                cuadrantesDescuentosPorServicios.get(agrupacionDescuentoLoop.getCuadrante().getServicio().getId())
                                        .add(agrupacionDescuentoLoop.getCuadrante());
                            } else {
                                cuadrantesDescuentosPorServicios.put(agrupacionDescuentoLoop.getCuadrante().getServicio().getId(),
                                        new ArrayList<>(Arrays.asList(agrupacionDescuentoLoop.getCuadrante())));
                            }
                        }
                    }
                }
            }

            return cuadrantesDescuentosPorServicios;
        } catch (SQLException | GossanMapperException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    protected void afterCreate(AgrupacionesMKDTO dto, AgrupacionesMKDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        try {
            if (dto.getDescuentos() == null || !dto.getDescuentos().isEmpty()) {
                for (AgrupacionesDescuentosMKDTO item : dto.getDescuentos()) {
                    if (item.getCodSec() == null) {
                        item.setAgrupacion(dto);
                        agrupacionesDescuentosMKBusiness.create(item);
                    }
                }
            }
        } catch (Exception be) {
            dto.setId(null);
            throw be;
        }
    }

    @Override
    public AgrupacionesMKDTO modify(AgrupacionesMKDTO dto) throws BusinessException, RuleException, ApiException {
        return modify(dto, findById(dto));
    }

    @Override
    protected void beforeModify(AgrupacionesMKDTO dto, AgrupacionesMKDTO oldDto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto, oldDto);

        dto.setIndTipoRef(oldDto.getIndTipoRef());

        validate(dto);
    }

    @Override
    protected void afterModify(AgrupacionesMKDTO dto, AgrupacionesMKDTO oldDto) throws RuleException, BusinessException, ApiException {
        if (dto.getEliminar() != null && !dto.getEliminar().isEmpty()) {
            AgrupacionesDescuentosMKDTO agrdes = new AgrupacionesDescuentosMKDTO();
            agrdes.setAgrupacion(dto);
            agrdes.setCuadranteSelected(new ArrayList<>());

            for (AgrupacionesDescuentosMKDTO item : dto.getEliminar()) {
                agrdes.getCuadranteSelected().add(item.getCuadrante().getId());
            }

            agrupacionesDescuentosMKBusiness.desvincularCuadrantes(agrdes);
        }

        if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
            for (AgrupacionesDescuentosMKDTO item : dto.getDescuentos()) {
                item.setAgrupacion(dto);
                agrupacionesDescuentosMKBusiness.persistir(item);
            }
        }

        sincronizarClientesDescuentos(dto);
    }

    private void validate(AgrupacionesMKDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(ClassIdEnum.CLASS_AGRUPACIONES_MK_BUSINESS, GenericErrorEnum.ERROR_0002,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_MK_AGRUPACIONES_FIELD_NAME));

        if (dto.getIndTipoRef() == null)
            throw new RuleException(ClassIdEnum.CLASS_AGRUPACIONES_MK_BUSINESS, GenericErrorEnum.ERROR_0002,
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_MK_AGRUPACIONES_FIELD_INDTIPOREF));
    }

    private void sincronizarClientesDescuentos(AgrupacionesMKDTO dto) throws BusinessException, RuleException, ApiException {
        if (dto.getIndTipoRef() == AgrupacionesIndTipoRefEnum.CLIENTES //
                && ((dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) //
                        || (dto.getEliminar() != null && !dto.getEliminar().isEmpty()))) {

            // Busco ClienteDescuento asociados a la agrupacion
            List<ClienteDescuentoBIDTO> clienteDescuentoList = clientesDescuentosBIBusiness
                    .find(ClienteDescuentoBIDTO.builder().agrupacion(AgrupacionesMKDTO.builder().id(dto.getId()).build()).build());

            // Obtengo los clientes asociados a la agrupacion
            List<Long> clienteIdList = new ArrayList<>();

            clienteDescuentoList.forEach(clienteDescuento -> {
                if (!clienteIdList.contains(clienteDescuento.getCliente().getId())) {
                    clienteIdList.add(clienteDescuento.getCliente().getId());
                }
            });

            // Creo ClienteDescuento si procede

            if (dto.getDescuentos() != null) {

                // Recorro las agrupaciones de descuentos de la agrupacion

                for (AgrupacionesDescuentosMKDTO agrupacionDescuentoLoop : dto.getDescuentos()) {

                    // Recorro todos los clientes

                    for (Long clienteIdLoop : clienteIdList) {

                        // Busco si el cliente ya tiene asociado la agrupación-concepto

                        boolean encontrado = false;

                        for (ClienteDescuentoBIDTO clienteDescuentoLoop : clienteDescuentoList) {
                            if (clienteDescuentoLoop.getCliente().getId().equals(clienteIdLoop) //
                                    && clienteDescuentoLoop.getAgrupacion().compareTo(dto) == 0 //
                                    && clienteDescuentoLoop.getConcepto().compareTo(agrupacionDescuentoLoop.getCuadrante().getConcepto()) == 0) {
                                encontrado = true;
                                break;
                            }
                        }

                        // Si el cliente no tiene asociada la agrupación-concepto

                        if (!encontrado) {
                            clientesDescuentosBIBusiness.create(ClienteDescuentoBIDTO.builder() //
                                    .cliente(new ClienteCCDTO(clienteIdLoop)) ///
                                    .agrupacion(agrupacionDescuentoLoop.getAgrupacion()) //
                                    .concepto(agrupacionDescuentoLoop.getCuadrante().getConcepto()) //
                                    .numContadorOrig(agrupacionDescuentoLoop.getNumCiclosDesc()) //
                                    .numCiclosAplicarServicio(agrupacionDescuentoLoop.getNumCiclosAplicar()) //
                                    .numContadorDesc(agrupacionDescuentoLoop.getNumCiclosDesc()) //
                                    .build());
                        }
                    }
                }
            }

            // Con los descuento a eliminar no hacemos nada sobre ClienteDescuento, los descuento realmente no se eliminana, se marca con un fecha
            // hasta, por tanto, se dejará de aplicar en los cliente cuando llegue la fecha hasta.
        }
    }

    public void setAgrupacionesDescuentosMKBusiness(IAgrupacionesDescuentosMKBusiness agrupacionesDescuentosMKBusiness) {
        this.agrupacionesDescuentosMKBusiness = agrupacionesDescuentosMKBusiness;
    }

    public void setClientesDescuentosBIBusiness(IClientesDescuentosBIBusiness clientesDescuentosBIBusiness) {
        this.clientesDescuentosBIBusiness = clientesDescuentosBIBusiness;
    }
}
