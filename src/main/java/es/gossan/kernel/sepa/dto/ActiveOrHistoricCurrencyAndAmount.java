//
// Este archivo ha sido generado por la arquitectura JavaTM para la implantación de la referencia de enlace (JAXB) XML v2.2.8-b130911.1802 
// Visite <a href="http://java.sun.com/xml/jaxb">http://java.sun.com/xml/jaxb</a> 
// Todas las modificaciones realizadas en este archivo se perderán si se vuelve a compilar el esquema de origen. 
// Generado el: 2015.12.03 a las 01:07:56 PM CET 
//

package es.gossan.kernel.sepa.dto;

import java.math.BigDecimal;

import es.gossan.kernel.sepa.adapters.DoubleSEPAAdapter;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.XmlValue;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

/**
 * <p>
 * Clase Java para ActiveOrHistoricCurrencyAndAmount complex type.
 * 
 * <p>
 * El siguiente fragmento de esquema especifica el contenido que se espera que haya en esta clase.
 * 
 * <pre>
 * &lt;complexType name="ActiveOrHistoricCurrencyAndAmount">
 *   &lt;simpleContent>
 *     &lt;extension base="&lt;urn:iso:std:iso:20022:tech:xsd:pain.008.001.02>ActiveOrHistoricCurrencyAndAmount_SimpleType">
 *       &lt;attribute name="Ccy" use="required" type="{urn:iso:std:iso:20022:tech:xsd:pain.008.001.02}ActiveOrHistoricCurrencyCode" />
 *     &lt;/extension>
 *   &lt;/simpleContent>
 * &lt;/complexType>
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ActiveOrHistoricCurrencyAndAmount", propOrder = { "value" })
public class ActiveOrHistoricCurrencyAndAmount {

    @XmlValue
    @XmlJavaTypeAdapter(DoubleSEPAAdapter.class)
    protected Double value;
    @XmlAttribute(name = "Ccy", required = true)
    protected String ccy;

    /**
     * Obtiene el valor de la propiedad value.
     * 
     * @return possible object is {@link BigDecimal }
     * 
     */
    public Double getValue() {
        return value;
    }

    /**
     * Define el valor de la propiedad value.
     * 
     * @param value
     *            allowed object is {@link BigDecimal }
     * 
     */
    public void setValue(Double value) {
        this.value = value;
    }

    /**
     * Obtiene el valor de la propiedad ccy.
     * 
     * @return possible object is {@link String }
     * 
     */
    public String getCcy() {
        return ccy;
    }

    /**
     * Define el valor de la propiedad ccy.
     * 
     * @param value
     *            allowed object is {@link String }
     * 
     */
    public void setCcy(String value) {
        this.ccy = value;
    }

}
