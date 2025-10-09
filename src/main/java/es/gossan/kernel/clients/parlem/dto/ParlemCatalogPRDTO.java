package es.gossan.kernel.clients.parlem.dto;

import java.util.Date;

import es.gossan.common.dto.core.BasicDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class ParlemCatalogPRDTO extends BasicDTO {

    private static final long serialVersionUID = -2039372886609155091L;

    private String catalogId;
    private String displayName;
    private Double finalPricePriceWithoutVatFinal;
    private Date timeWindowEndDate;
    private Date timeWindowStartDate;
    private String displayPimBusinessKey;
    private String packPimBusinessCode;
    private String specificationsPermanenceTime;
    private Boolean specificationsPermanence;
    private Double discountsNumber;
    private Integer discountsPercentaje;
    private Long codPaquete;
    private Long codServicio;
    private Long codServicioDescuento;
    private Long codServicioPromocion;
    private Long codPenalizacion;
    private Long codConceptoPenalizacion;
    private Long codConceptoDevolucionPenalizacion;
    private Integer offerPriceDurationDaysPromotionalPrize;
    private Date offerPricePromotionalPrizeEndDate;
    private String offerPricePromotionalDurationCalculationMethod;

}
