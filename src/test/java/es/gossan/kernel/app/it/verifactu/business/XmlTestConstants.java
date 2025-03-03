package es.gossan.kernel.app.it.verifactu.business;

public class XmlTestConstants {

    public static final String EVENTO_XML_VALIDO = """
            <RegistroEvento xmlns="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/EventosSIF.xsd">
                <Evento>
                    <SistemaInformatico>
                        <NombreRazon>EmpresaTest</NombreRazon>
                        <IDOtro>
                            <ID>123456789</ID>
                            <CodigoPais>ES</CodigoPais>
                        </IDOtro>
                        <NombreSistemaInformatico>SistemaTest</NombreSistemaInformatico>
                        <IdSistemaInformatico>01</IdSistemaInformatico>
                        <Version>1.0</Version>
                        <NumeroInstalacion>INST-001</NumeroInstalacion>
                        <TipoUsoPosibleSoloVerifactu>SI</TipoUsoPosibleSoloVerifactu>
                        <TipoUsoPosibleMultiOT>NO</TipoUsoPosibleMultiOT>
                        <IndicadorMultiplesOT>NO</IndicadorMultiplesOT>
                    </SistemaInformatico>
                    <ObligadoEmision>ObligadoTest</ObligadoEmision>
                    <FechaHoraHusoGenEvento>2024-02-18T12:00:00</FechaHoraHusoGenEvento>
                    <TipoEvento>001</TipoEvento>
                    <Encadenamiento>
                        <PrimerEvento>PrimerEvento</PrimerEvento>
                        <EventoAnterior>EventoAnterior</EventoAnterior>
                    </Encadenamiento>
                    <TipoHuella>SHA-256</TipoHuella>
                    <HuellaEvento>A5B5830C5852B7A4EDA8631308DC63E0E4BDB09A7C9B1853AE4B4D9DCE6AFE93</HuellaEvento>
                    <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#">
                        <ds:SignedInfo>
                            <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                            <ds:SignatureMethod Algorithm="http://www.w3.org/2001/04/xmldsig-more#rsa-sha256"/>
                            <ds:Reference URI="">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>Base64DigestValue</ds:DigestValue>
                            </ds:Reference>
                        </ds:SignedInfo>
                        <ds:SignatureValue>Base64SignatureValue</ds:SignatureValue>
                        <ds:KeyInfo>
                            <ds:KeyValue>
                                <ds:RSAKeyValue>
                                    <ds:Modulus>Base64Modulus</ds:Modulus>
                                    <ds:Exponent>Base64Exponent</ds:Exponent>
                                </ds:RSAKeyValue>
                            </ds:KeyValue>
                        </ds:KeyInfo>
                    </ds:Signature>
                </Evento>
            </RegistroEvento>

            """;

    public static final String EVENTO_XML_NO_VALIDO = """
            <RegistroEvento xmlns="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/EventosSIF.xsd">
                <Evento>
                    <SistemaInformatico>
                        <NombreRazon>EmpresaTest</NombreRazon>
                        <IDOtro>
                            <ID>123456789</ID>
                            <CodigoPais>ES</CodigoPais>
                        </IDOtro>
                        <NombreSistemaInformatico>SistemaTest</NombreSistemaInformatico>
                        <IdSistemaInformatico>01</IdSistemaInformatico>
                        <Version>1.0</Version>
                        <NumeroInstalacion>INST-001</NumeroInstalacion>
                        <TipoUsoPosibleSoloVerifactu>SI</TipoUsoPosibleSoloVerifactu>
                        <TipoUsoPosibleMultiOT>NO</TipoUsoPosibleMultiOT>
                        <IndicadorMultiplesOT>NO</IndicadorMultiplesOT>
                    </SistemaInformatico>
                    <ObligadoEmision>ObligadoTest</ObligadoEmision>
                    <FechaHoraHusoGenEvento>2024-02-18T12:00:00</FechaHoraHusoGenEvento>
                    <TipoEvento>001</TipoEvento>
                    <Encadenamiento>
                        <PrimerEvento>PrimerEvento</PrimerEvento>
                        <EventoAnterior>EventoAnterior</EventoAnterior>
                    </Encadenamiento>
                    <TipoHuella>SHA-256</TipoHuella>
                    <HuellaEvento>A5B5830C5852B7A4EDA8631308DC63E0E4BDB09A7C9B1853AE4B4D9DCE6AFE94</HuellaEvento>
                    <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#">
                        <ds:SignedInfo>
                            <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315" />
                            <ds:SignatureMethod Algorithm="http://www.w3.org/2001/04/xmldsig-more#rsa-sha256" />
                            <ds:Reference URI="">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature" />
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256" />
                                <ds:DigestValue>Base64DigestValue</ds:DigestValue>
                            </ds:Reference>
                        </ds:SignedInfo>
                        <ds:SignatureValue>Base64SignatureValue</ds:SignatureValue>
                        <ds:KeyInfo>
                            <ds:KeyValue>
                                <ds:RSAKeyValue>
                                    <ds:Modulus>Base64Modulus</ds:Modulus>
                                    <ds:Exponent>Base64Exponent</ds:Exponent>
                                </ds:RSAKeyValue>
                            </ds:KeyValue>
                        </ds:KeyInfo>
                    </ds:Signature>
                </Evento>
            </RegistroEvento>
            """;

    public static final String REGISTRO_XML_VALIDO = """
                        <RegFactuSistemaFacturacion xmlns="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/SuministroLR.xsd">
                <Cabecera>
                    <ObligadoEmision>
                        <NombreRazon>EMPRESA TEST</NombreRazon>
                        <NIF>A39200019</NIF>
                    </ObligadoEmision>
                </Cabecera>
                <RegistroFactura>
                    <RegistroAlta>
                        <IDVersion>1.0</IDVersion>
                        <IDFactura>
                            <IDEmisorFactura>A39200019</IDEmisorFactura>
                            <NumSerieFactura>A20241111-163</NumSerieFactura>
                            <FechaExpedicionFactura>01-11-2024</FechaExpedicionFactura>
                        </IDFactura>
                        <Huella>EB950683BFD0479A1B9A14FFDFFF5BFB403CDDC98CC79193A21140A1F838E42A</Huella>
                    </RegistroAlta>
                </RegistroFactura>
                <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#">
                    <ds:SignedInfo>
                        <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                        <ds:SignatureMethod Algorithm="http://www.w3.org/2000/09/xmldsig#rsa-sha1"/>
                        <ds:Reference URI="">
                            <ds:Transforms>
                                <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
                            </ds:Transforms>
                            <ds:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                            <ds:DigestValue>...</ds:DigestValue>
                        </ds:Reference>
                    </ds:SignedInfo>
                    <ds:SignatureValue>...</ds:SignatureValue>
                    <ds:KeyInfo>
                        <ds:X509Data>
                            <ds:X509Certificate>...</ds:X509Certificate>
                        </ds:X509Data>
                    </ds:KeyInfo>
                </ds:Signature>
            </RegFactuSistemaFacturacion>


                                    """;

    public static final String REGISTRO_XML_NO_VALIDO = """
                        <RegFactuSistemaFacturacion xmlns="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/SuministroLR.xsd">
                <Cabecera>
                    <ObligadoEmision>
                        <NombreRazon>EMPRESA TEST</NombreRazon>
                        <NIF>A39200019</NIF>
                    </ObligadoEmision>
                </Cabecera>
                <RegistroFactura>
                    <RegistroAlta>
                        <IDVersion>1.0</IDVersion>
                        <IDFactura>
                            <IDEmisorFactura>A39200019</IDEmisorFactura>
                            <NumSerieFactura>A20241111-163</NumSerieFactura>
                            <FechaExpedicionFactura>01-11-2024</FechaExpedicionFactura>
                        </IDFactura>
                        <Huella>EB950683BFD0479A1B9A14FFDFFF5BFB403CDDC98CC79193A21140A1F838E42A--</Huella>
                    </RegistroAlta>
                </RegistroFactura>
                <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#">
                    <ds:SignedInfo>
                        <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                        <ds:SignatureMethod Algorithm="http://www.w3.org/2000/09/xmldsig#rsa-sha1"/>
                        <ds:Reference URI="">
                            <ds:Transforms>
                                <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
                            </ds:Transforms>
                            <ds:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                            <ds:DigestValue>...</ds:DigestValue>
                        </ds:Reference>
                    </ds:SignedInfo>
                    <ds:SignatureValue>...</ds:SignatureValue>
                    <ds:KeyInfo>
                        <ds:X509Data>
                            <ds:X509Certificate>...</ds:X509Certificate>
                        </ds:X509Data>
                    </ds:KeyInfo>
                </ds:Signature>
            </RegFactuSistemaFacturacion>


                                    """;
}
