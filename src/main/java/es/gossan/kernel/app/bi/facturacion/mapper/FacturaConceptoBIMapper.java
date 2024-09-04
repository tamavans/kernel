package es.gossan.kernel.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaConceptoBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaConceptoBIMapper extends BaseMapperInterface<FacturaConceptoBIDTO> {

    void modificarConcepto(FacturaConceptoBIDTO dto) throws GossanMapperException, SQLException;

}