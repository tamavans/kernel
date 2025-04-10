package es.gossan.kernel.app.cc.almacen.business;

import java.sql.SQLException;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IVStocksCCBusiness extends AdapterBasicBusiness<IVStocksCCDTO, IVStocksCCMapper> implements IIVStocksCCBusiness {

    private static final long serialVersionUID = -3735376017551452245L;

    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IVStocksCCDTO dto) throws RuleException, BusinessException {
        // No hacemos nada
    }

    @Override
    protected IVStocksCCDTO doCreate(IVStocksCCDTO dto) throws BusinessInternalException {
        try {
            if (getDao().exsist(dto) < 1) {
                return super.doCreate(dto);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return dto;
    }

    @Override
    protected void afterCreate(IVStocksCCDTO dto, IVStocksCCDTO created) throws RuleException, BusinessException, ApiException {
        IVArticulosCCDTO articulo;
        int seq = 0;
        super.afterCreate(dto, created);

        if (dto != null) {
            try {

                if (dto.getAtributos() == null || dto.getAtributos().isEmpty()) {
                    Integer val = getDao().calcularSeqMaxima(dto);
                    seq = (val != null) ? val.intValue() + 1 : 1;
                    articulo = ivArticulosCCBusiness.findById(dto.getArticulo());
                    for (double i = 0, MMAX = dto.getUnidades() != null ? dto.getUnidades() : 1; i < MMAX; i++) {
                        // Si no tiene atributos no se crean.
                        for (int j = 0, max = (articulo != null && articulo.getNumAtributos() != null) ? articulo.getNumAtributos().intValue()
                                : 0; j < max; j++) {
                            if (j == 0) {
                                ivStocksAtributosCCBusiness.create(
                                        new IVStocksAtributosCCDTO((long) (seq + i), dto, (long) (j + 1), null, null, false, dto.getCodOrden()));
                            } else {
                                ivStocksAtributosCCBusiness
                                        .create(new IVStocksAtributosCCDTO((long) (seq + i), dto, (long) (j + 1), null, null, false));
                            }
                        }
                    }
                } else {
                    // Caso almacen --> Almacen; tipo orden 3
                    Integer val = getDao().calcularSeqMaxima(dto); // Articulo y almacen nuevo
                    seq = (val != null) ? val.intValue() + 1 : 1;
                    for (IVStocksAtributosCCDTO item : dto.getAtributos()) {
                        item.setNewCodSeq((long) seq);
                        ivStocksAtributosCCBusiness.actualizarAlmacen2Almacen(item); // update del viejo al nuevo. Actualizamos almacen y secuencia.
                        seq++;
                    }

                }
            } catch (GossanMapperException | SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
    }

    @Override
    protected void beforeFindById(IVStocksCCDTO dto) throws RuleException, BusinessException {
        // No hacemos nada
    }

    @Override
    protected void afterFindById(IVStocksCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);

        if (dto != null)
            dto.setAtributos(ivStocksAtributosCCBusiness.findWithAbonado(new IVStocksAtributosCCDTO(dto)));
    }

    @Override
    protected void beforeModify(IVStocksCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getArticulo() == null || dto.getArticulo().getId() == null || dto.getArticulo().getId().intValue() <= 0
                || dto.getAlmacen() == null || dto.getAlmacen().getId() == null || dto.getAlmacen().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public Double calcularTotal(IVStocksCCDTO dto) throws BusinessException {
        Double value = 0d;
        try {
            Double entradas = getDao().calcularEntradasTotales(dto);
            Double salidas = getDao().calcularSalidasTotales(dto);
            value = ((entradas != null) ? entradas.doubleValue() : 0) - ((salidas != null) ? salidas.doubleValue() : 0);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return value;
    }

    @Override
    public Double calcularAsignados(IVStocksCCDTO dto) throws BusinessException {
        Double value = null;
        try {
            if (dto.getArticulo().getNumAtributos() == null) {
                dto.setArticulo(ivArticulosCCBusiness.findById(dto.getArticulo()));
            }
            if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos().intValue() > 0) {
                value = 0d;
                Integer i = getDao().calcularAsignados(dto);
                if (i != null) {
                    value = i.doubleValue();
                }
            } else {
                value = getDao().calcularSalidasTotales(dto);
                Double entradasSinProveedor = getDao().calcularEntradasTotalesMenosProveedor(dto);
                value = (value != null ? value : 0d) - (entradasSinProveedor != null ? entradasSinProveedor : 0d);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return value != null ? value : 0d;
    }

    @Override
    public Integer calcularLibres(IVStocksCCDTO dto) throws BusinessException {
        Integer value = null;
        try {
            value = getDao().calcularLibres(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return value != null ? value : 0;
    }

    @Override
    public Integer calcularSinReferencia(IVStocksCCDTO dto) throws BusinessException {
        Integer value = null;
        try {
            value = getDao().calcularSinReferencia(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return value != null ? value : 0;
    }

    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    public void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }
}
