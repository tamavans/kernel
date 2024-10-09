package es.gossan.kernel.app.cc.almacen.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksAtributosCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IIVStocksAtributosCCBusiness extends IBasicBusiness<IVStocksAtributosCCDTO, IVStocksAtributosCCMapper> {

    void modifyAll(List<IVStocksAtributosCCDTO> entities) throws BusinessException, RuleException, GossanMapperException, SQLException;

    List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException;

    void actualizarAlmacen2Almacen(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException;

    List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws BusinessException, RuleException, ApiException;

    List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws BusinessException, ApiException;

    List<IVStocksAtributosCCDTO> updateCodAbonado(IVStocksAtributosCCDTO filtro, Long codAbonado) throws BusinessException, ApiException;

    IVStocksAtributosCCDTO updateTxtAtributo(IVStocksAtributosCCDTO filtro, String txtAtributo) throws BusinessException, ApiException, RuleException;
}
