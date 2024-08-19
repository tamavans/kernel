package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;

public interface ConceptosBIMapper extends BaseMapperInterface<ConceptosBIDTO> {

    List<ConceptosBIDTO> getComboAll() throws GossanMapperException, SQLException;

    Integer erasable(ConceptosBIDTO criteria) throws GossanMapperException, SQLException;

    List<Long> obtenerCtaContables(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    List<ConceptosBIDTO> obtenerConceptosPorTipo(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    void actualizarPorServicio(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    void actualizarProducto(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

    Double obtenerImpuesto(ConceptosBIDTO dto) throws GossanMapperException, SQLException;

}
