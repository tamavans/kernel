package es.gossan.kernel.core.mybatis.typehandlers;

import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import es.gossan.common.dto.model.bi.facturacion.NumSerieFormatoBIIndReinicioEnum;
import es.gossan.common.utils.dto.enums.IntEnumTypeHandler;

@MappedTypes(NumSerieFormatoBIIndReinicioEnum.class)
@MappedJdbcTypes(value = JdbcType.NUMERIC)
public class NumSerieFormatoBIIndReinicioEnumTypeHandler extends IntEnumTypeHandler<NumSerieFormatoBIIndReinicioEnum> {

    public NumSerieFormatoBIIndReinicioEnumTypeHandler() {
        super(NumSerieFormatoBIIndReinicioEnum.class);
    }
}
