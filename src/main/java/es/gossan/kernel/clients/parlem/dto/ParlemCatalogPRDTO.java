package es.gossan.kernel.clients.parlem.dto;

import java.util.Date;
import java.util.Objects;

import es.gossan.common.dto.core.BasicDTO;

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

    @Override
    public boolean equals(Object obj) {
        if (obj == null)
            return false;

        if (this.getClass() != obj.getClass())
            return false;

        ParlemCatalogPRDTO parlemCatalog = (ParlemCatalogPRDTO) obj;

        return Objects.equals(this.catalogId, parlemCatalog.catalogId) && Objects.equals(this.displayName, parlemCatalog.displayName)
                && Objects.equals(this.finalPricePriceWithoutVatFinal, parlemCatalog.finalPricePriceWithoutVatFinal)
                && Objects.equals(this.timeWindowEndDate, parlemCatalog.timeWindowEndDate)
                && Objects.equals(this.timeWindowStartDate, parlemCatalog.timeWindowStartDate)
                && Objects.equals(this.displayPimBusinessKey, parlemCatalog.displayPimBusinessKey)
                && Objects.equals(this.packPimBusinessCode, parlemCatalog.packPimBusinessCode)
                && Objects.equals(this.specificationsPermanenceTime, parlemCatalog.specificationsPermanenceTime)
                && Objects.equals(this.specificationsPermanence, parlemCatalog.specificationsPermanence)
                && Objects.equals(this.discountsNumber, parlemCatalog.discountsNumber)
                && Objects.equals(this.discountsPercentaje, parlemCatalog.discountsPercentaje)
                && Objects.equals(this.codPaquete, parlemCatalog.codPaquete) && Objects.equals(this.codServicio, parlemCatalog.codServicio)
                && Objects.equals(this.codServicioDescuento, parlemCatalog.codServicioDescuento)
                && Objects.equals(this.codServicioPromocion, parlemCatalog.codServicioPromocion)
                && Objects.equals(this.codPenalizacion, parlemCatalog.codPenalizacion)
                && Objects.equals(this.codConceptoPenalizacion, parlemCatalog.codConceptoPenalizacion)
                && Objects.equals(this.codConceptoDevolucionPenalizacion, parlemCatalog.codConceptoDevolucionPenalizacion)
                && Objects.equals(this.offerPriceDurationDaysPromotionalPrize, parlemCatalog.offerPriceDurationDaysPromotionalPrize)
                && Objects.equals(this.offerPricePromotionalPrizeEndDate, parlemCatalog.offerPricePromotionalPrizeEndDate)
                && Objects.equals(this.offerPricePromotionalDurationCalculationMethod, parlemCatalog.offerPricePromotionalDurationCalculationMethod);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("class " + this.getClass().getName() + " {\n");
        sb.append("    catalogId: ").append(toIndentedString(catalogId)).append("\n");
        sb.append("    displayName: ").append(toIndentedString(displayName)).append("\n");
        sb.append("    finalPricePriceWithoutVatFinal: ").append(toIndentedString(finalPricePriceWithoutVatFinal)).append("\n");
        sb.append("    timeWindowEndDate: ").append(toIndentedString(timeWindowEndDate)).append("\n");
        sb.append("    timeWindowStartDate: ").append(toIndentedString(timeWindowStartDate)).append("\n");
        sb.append("    displayPimBusinessKey: ").append(toIndentedString(displayPimBusinessKey)).append("\n");
        sb.append("    packPimBusinessCode: ").append(toIndentedString(packPimBusinessCode)).append("\n");
        sb.append("    specificationsPermanenceTime: ").append(toIndentedString(specificationsPermanenceTime)).append("\n");
        sb.append("    specificationsPermanence: ").append(toIndentedString(specificationsPermanence)).append("\n");
        sb.append("    discountsNumber: ").append(toIndentedString(discountsNumber)).append("\n");
        sb.append("    discountsPercentaje: ").append(toIndentedString(discountsPercentaje)).append("\n");
        sb.append("    codPaquete: ").append(toIndentedString(codPaquete)).append("\n");
        sb.append("    codServicio: ").append(toIndentedString(codServicio)).append("\n");
        sb.append("    codServicioDescuento: ").append(toIndentedString(codServicioDescuento)).append("\n");
        sb.append("    codServicioPromocion: ").append(toIndentedString(codServicioPromocion)).append("\n");
        sb.append("    codPenalizacion: ").append(toIndentedString(codPenalizacion)).append("\n");
        sb.append("    codPenalizacionConcepto: ").append(toIndentedString(codConceptoPenalizacion)).append("\n");
        sb.append("    codPenalizacionConceptoDevolucion: ").append(toIndentedString(codConceptoDevolucionPenalizacion)).append("\n");
        sb.append("    offerPriceDurationDaysPromotionalPrize: ").append(toIndentedString(offerPriceDurationDaysPromotionalPrize)).append("\n");
        sb.append("    offerPricePromotionalPrizeEndDate: ").append(toIndentedString(offerPricePromotionalPrizeEndDate)).append("\n");
        sb.append("    offerPricePromotionalDurationCalculationMethod: ").append(toIndentedString(offerPricePromotionalDurationCalculationMethod))
                .append("\n");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Convert the given object to string with each line indented by 4 spaces (except the first line).
     */
    private String toIndentedString(java.lang.Object o) {
        if (o == null) {
            return "null";
        }
        return o.toString().replace("\n", "\n    ");
    }

    public String getCatalogId() {
        return catalogId;
    }

    public void setCatalogId(String catalogId) {
        this.catalogId = catalogId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Double getFinalPricePriceWithoutVatFinal() {
        return finalPricePriceWithoutVatFinal;
    }

    public void setFinalPricePriceWithoutVatFinal(Double finalPricePriceWithoutVatFinal) {
        this.finalPricePriceWithoutVatFinal = finalPricePriceWithoutVatFinal;
    }

    public Date getTimeWindowEndDate() {
        return timeWindowEndDate;
    }

    public void setTimeWindowEndDate(Date timeWindowEndDate) {
        this.timeWindowEndDate = timeWindowEndDate;
    }

    public Date getTimeWindowStartDate() {
        return timeWindowStartDate;
    }

    public void setTimeWindowStartDate(Date timeWindowStartDate) {
        this.timeWindowStartDate = timeWindowStartDate;
    }

    public String getDisplayPimBusinessKey() {
        return displayPimBusinessKey;
    }

    public void setDisplayPimBusinessKey(String displayPimBusinessKey) {
        this.displayPimBusinessKey = displayPimBusinessKey;
    }

    public String getPackPimBusinessCode() {
        return packPimBusinessCode;
    }

    public void setPackPimBusinessCode(String packPimBusinessCode) {
        this.packPimBusinessCode = packPimBusinessCode;
    }

    public String getSpecificationsPermanenceTime() {
        return specificationsPermanenceTime;
    }

    public void setSpecificationsPermanenceTime(String specificationsPermanenceTime) {
        this.specificationsPermanenceTime = specificationsPermanenceTime;
    }

    public Boolean getSpecificationsPermanence() {
        return specificationsPermanence;
    }

    public void setSpecificationsPermanence(Boolean specificationsPermanence) {
        this.specificationsPermanence = specificationsPermanence;
    }

    public Double getDiscountsNumber() {
        return discountsNumber;
    }

    public void setDiscountsNumber(Double discountsNumber) {
        this.discountsNumber = discountsNumber;
    }

    public Integer getDiscountsPercentaje() {
        return discountsPercentaje;
    }

    public void setDiscountsPercentaje(Integer discountsPercentaje) {
        this.discountsPercentaje = discountsPercentaje;
    }

    public Long getCodPaquete() {
        return codPaquete;
    }

    public void setCodPaquete(Long codPaquete) {
        this.codPaquete = codPaquete;
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public Long getCodServicioDescuento() {
        return codServicioDescuento;
    }

    public void setCodServicioDescuento(Long codServicioDescuento) {
        this.codServicioDescuento = codServicioDescuento;
    }

    public Long getCodServicioPromocion() {
        return codServicioPromocion;
    }

    public void setCodServicioPromocion(Long codServicioPromocion) {
        this.codServicioPromocion = codServicioPromocion;
    }

    public Long getCodPenalizacion() {
        return codPenalizacion;
    }

    public void setCodPenalizacion(Long codPenalizacion) {
        this.codPenalizacion = codPenalizacion;
    }

    public Long getCodConceptoPenalizacion() {
        return codConceptoPenalizacion;
    }

    public void setCodConceptoPenalizacion(Long codConceptoPenalizacion) {
        this.codConceptoPenalizacion = codConceptoPenalizacion;
    }

    public Long getCodConceptoDevolucionPenalizacion() {
        return codConceptoDevolucionPenalizacion;
    }

    public void setCodConceptoDevolucionPenalizacion(Long codConceptoDevolucionPenalizacion) {
        this.codConceptoDevolucionPenalizacion = codConceptoDevolucionPenalizacion;
    }

    public Integer getOfferPriceDurationDaysPromotionalPrize() {
        return offerPriceDurationDaysPromotionalPrize;
    }

    public void setOfferPriceDurationDaysPromotionalPrize(Integer offerPriceDurationDaysPromotionalPrize) {
        this.offerPriceDurationDaysPromotionalPrize = offerPriceDurationDaysPromotionalPrize;
    }

    public Date getOfferPricePromotionalPrizeEndDate() {
        return offerPricePromotionalPrizeEndDate;
    }

    public void setOfferPricePromotionalPrizeEndDate(Date offerPricePromotionalPrizeEndDate) {
        this.offerPricePromotionalPrizeEndDate = offerPricePromotionalPrizeEndDate;
    }

    public String getOfferPricePromotionalDurationCalculationMethod() {
        return offerPricePromotionalDurationCalculationMethod;
    }

    public void setOfferPricePromotionalDurationCalculationMethod(String offerPricePromotionalDurationCalculationMethod) {
        this.offerPricePromotionalDurationCalculationMethod = offerPricePromotionalDurationCalculationMethod;
    }

}
