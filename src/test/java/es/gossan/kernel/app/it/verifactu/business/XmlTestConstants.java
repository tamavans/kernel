package es.gossan.kernel.app.it.verifactu.business;

public class XmlTestConstants {

    public static final String EVENTO_XML_VALIDO = """
            <?xml version="1.0" encoding="UTF-8"?>
                <RegistroEvento xmlns="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/EventosSIF.xsd"
                                xmlns:ns2="http://www.w3.org/2000/09/xmldsig#">
                    <IDVersion>1.0</IDVersion>
                    <Evento>
                        <SistemaInformatico>
                            <NombreRazon>Gossan Software Sal</NombreRazon>
                            <NIF>B83699363</NIF>
                            <IDOtro/>
                            <NombreSistemaInformatico>Gossan</NombreSistemaInformatico>
                            <IdSistemaInformatico>01</IdSistemaInformatico>
                            <Version>3.1</Version>
                            <NumeroInstalacion>1</NumeroInstalacion>
                            <TipoUsoPosibleSoloVerifactu>N</TipoUsoPosibleSoloVerifactu>
                            <TipoUsoPosibleMultiOT>S</TipoUsoPosibleMultiOT>
                            <IndicadorMultiplesOT>N</IndicadorMultiplesOT>
                        </SistemaInformatico>
                        <ObligadoEmision>
                            <NombreRazon>Gossan Information Technologies Sl.</NombreRazon>
                            <NIF>B86717014</NIF>
                        </ObligadoEmision>
                        <FechaHoraHusoGenEvento>2025-04-11T14:21:59+02:00</FechaHoraHusoGenEvento>
                        <TipoEvento>03</TipoEvento>
                        <DatosPropiosEvento>
                            <LanzamientoProcesoDeteccionAnomaliasRegFacturacion>
                                <RealizadoProcesoSobreIntegridadHuellasRegFacturacion>S</RealizadoProcesoSobreIntegridadHuellasRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreIntegridadHuellas>1</NumeroDeRegistrosFacturacionProcesadosSobreIntegridadHuellas>
                                <RealizadoProcesoSobreIntegridadFirmasRegFacturacion>S</RealizadoProcesoSobreIntegridadFirmasRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreIntegridadFirmas>1</NumeroDeRegistrosFacturacionProcesadosSobreIntegridadFirmas>
                                <RealizadoProcesoSobreTrazabilidadCadenaRegFacturacion>S</RealizadoProcesoSobreTrazabilidadCadenaRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadCadena>1</NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadCadena>
                                <RealizadoProcesoSobreTrazabilidadFechasRegFacturacion>S</RealizadoProcesoSobreTrazabilidadFechasRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadFechas>1</NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadFechas>
                            </LanzamientoProcesoDeteccionAnomaliasRegFacturacion>
                        </DatosPropiosEvento>
                        <Encadenamiento>
                            <PrimerEvento>S</PrimerEvento>
                            <EventoAnterior/>
                        </Encadenamiento>
                        <TipoHuella>SHA256</TipoHuella>
                        <HuellaEvento>774085824CE7FA9E641B6921790DD94E6A1A58DAE660552CD1C5842B4847B19A</HuellaEvento>
                    </Evento>
                    <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#"
                                  Id="signature-15bcb63a-8f97-48d2-98db-1ed62c6adc6e">
                        <ds:SignedInfo>
                            <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                            <ds:SignatureMethod Algorithm="http://www.w3.org/2001/04/xmldsig-more#rsa-sha256"/>
                            <ds:Reference Id="reference-1b1031f2-a0ca-4ada-8a3e-c1865a8785ac"
                                          URI="">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>l4BcXe722eVoQJdQvZhIdHV5g1p3uD7XIaNmHvYjB6Q=</ds:DigestValue>
                            </ds:Reference>
                            <ds:Reference Type="http://uri.etsi.org/01903#SignedProperties"
                                          URI="#signedproperties-a271bcee-2f9e-416e-aa50-dc4cc5e547a1">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>63Og6eDrvG3yxYvofqUO7ofDOjB9YS6pcj+MYmSavxU=</ds:DigestValue>
                            </ds:Reference>
                        </ds:SignedInfo>
                        <ds:SignatureValue>
                                BRalEHp0fj7fx6p/Lf1ZHmjTH3CG6mtvscODE4D9uYbqoW01w/XA7wsfLH5KW0Pr4XFAeA1+IG30&#13;
                                4+nsTP6TjDbQCU77n5OyQDNYMiRhIKNBLNa6Q6w5P+gWmofMJWlTXsN/rommgrWYZuwCaFi5ghpR&#13;
                                2oOy6o1UFuzr9YqzNPI3kwRvIlm/cQe7ic2JFPb5gF+hp1TMFgKh00l5GbuwK+tquv70FblRWo9Q&#13;
                                odKhFhoCh+7IySLACPOpMImQzTE7bYIPi6KA0vj+4LiBxdYT3anme0GxUThMmdO6Acm/cisZMzrx&#13;
                                JBR7UIqnnzOsN5IFLfIZ/mBa1CK7k78y9COeGw==
                                </ds:SignatureValue>
                        <ds:KeyInfo>
                            <ds:X509Data>
                                <ds:X509Certificate>
                                MIIHcDCCBligAwIBAgIQUYzpDtH5VpJi4SHsFMQHzDANBgkqhkiG9w0BAQsFADBLMQswCQYDVQQG&#13;
                                EwJFUzERMA8GA1UECgwIRk5NVC1SQ00xDjAMBgNVBAsMBUNlcmVzMRkwFwYDVQQDDBBBQyBGTk1U&#13;
                                IFVzdWFyaW9zMB4XDTIyMDcyNzExMzA1MloXDTI2MDcyNzExMzA1MlowfzELMAkGA1UEBhMCRVMx&#13;
                                GDAWBgNVBAUTD0lEQ0VTLTAzODk3MDMyRzEPMA0GA1UEKgwGTUlHVUVMMRgwFgYDVQQEDA9NQVJU&#13;
                                SU5FWiBNQURSSUQxKzApBgNVBAMMIk1BUlRJTkVaIE1BRFJJRCBNSUdVRUwgLSAwMzg5NzAzMkcw&#13;
                                ggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCtRjaa7QTvO+k8tWBOVMcf1unLbvajbNzC&#13;
                                LFllrGJNk24YG13EIWCZYgtyxxQWLpEStOpSqH3jtuZk1LH0ZIMQPlAs1G8wviGFrAzr8fn/51wL&#13;
                                mdFHIj3AyF9Yu4gVTFZuIJMTHD626NctSU+KqFrB61PvYt2aB7krkUFEEtajJTj/xFoCwazHgCna&#13;
                                CdyKkiXsnAAehKdCba74jN3B4x0snFdwPJfXGZ+lJNoLoo2fVUx6pTRfLlw/VKCWaNQbFthTVefu&#13;
                                tjsNqXc9ijJSj6q9y8lVX2tuOV+RTmUlqcLa33UC0Vk6ARVaBbIwelf6VAWwW7+7pWKb053h0Zbi&#13;
                                Jw7vAgMBAAGjggQaMIIEFjCBgwYDVR0RBHwweoETYnV0b2Vza29yQGdtYWlsLmNvbaRjMGExGDAW&#13;
                                BgkrBgEEAaxmAQQMCTAzODk3MDMyRzEVMBMGCSsGAQQBrGYBAwwGTUFEUklEMRcwFQYJKwYBBAGs&#13;
                                ZgECDAhNQVJUSU5FWjEVMBMGCSsGAQQBrGYBAQwGTUlHVUVMMAwGA1UdEwEB/wQCMAAwDgYDVR0P&#13;
                                AQH/BAQDAgXgMB0GA1UdJQQWMBQGCCsGAQUFBwMEBggrBgEFBQcDAjAdBgNVHQ4EFgQUnamR52Ii&#13;
                                aWcTj+g19Xw9UN52AgEwHwYDVR0jBBgwFoAUsdRPxCN5+kQFCcbrOc/oNbC4IGQwgYIGCCsGAQUF&#13;
                                BwEBBHYwdDA9BggrBgEFBQcwAYYxaHR0cDovL29jc3B1c3UuY2VydC5mbm10LmVzL29jc3B1c3Uv&#13;
                                T2NzcFJlc3BvbmRlcjAzBggrBgEFBQcwAoYnaHR0cDovL3d3dy5jZXJ0LmZubXQuZXMvY2VydHMv&#13;
                                QUNVU1UuY3J0MIIBFQYDVR0gBIIBDDCCAQgwgfoGCisGAQQBrGYDCgEwgeswKQYIKwYBBQUHAgEW&#13;
                                HWh0dHA6Ly93d3cuY2VydC5mbm10LmVzL2RwY3MvMIG9BggrBgEFBQcCAjCBsAyBrUNlcnRpZmlj&#13;
                                YWRvIGN1YWxpZmljYWRvIGRlIGZpcm1hIGVsZWN0csOzbmljYS4gU3VqZXRvIGEgbGFzIGNvbmRp&#13;
                                Y2lvbmVzIGRlIHVzbyBleHB1ZXN0YXMgZW4gbGEgRFBDIGRlIGxhIEZOTVQtUkNNIGNvbiBOSUY6&#13;
                                IFEyODI2MDA0LUogKEMvSm9yZ2UgSnVhbiAxMDYtMjgwMDktTWFkcmlkLUVzcGHDsWEpMAkGBwQA&#13;
                                i+xAAQAwgboGCCsGAQUFBwEDBIGtMIGqMAgGBgQAjkYBATALBgYEAI5GAQMCAQ8wEwYGBACORgEG&#13;
                                MAkGBwQAjkYBBgEwfAYGBACORgEFMHIwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                                RFNBQ1VzdWFyaW9zX2VzLnBkZhMCZXMwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                                RFNBQ1VzdWFyaW9zX2VuLnBkZhMCZW4wgbUGA1UdHwSBrTCBqjCBp6CBpKCBoYaBnmxkYXA6Ly9s&#13;
                                ZGFwdXN1LmNlcnQuZm5tdC5lcy9jbj1DUkw1ODkyLGNuPUFDJTIwRk5NVCUyMFVzdWFyaW9zLG91&#13;
                                PUNFUkVTLG89Rk5NVC1SQ00sYz1FUz9jZXJ0aWZpY2F0ZVJldm9jYXRpb25MaXN0O2JpbmFyeT9i&#13;
                                YXNlP29iamVjdGNsYXNzPWNSTERpc3RyaWJ1dGlvblBvaW50MA0GCSqGSIb3DQEBCwUAA4IBAQAf&#13;
                                iTwW2cAU3xz9j8Wk/X/5O94JjNg27RuKnimekRSNyuQfVaI6/hjxJnUTK9oQ8HB9/3y/Tq5gbj4i&#13;
                                bETGDBNRFtz2QolDg8VVfQ51z/Lqmijr8Gruu0q4ktt/GFAEDBoATBEfkZ8odUHwpNEwDDoxgRph&#13;
                                h18rXRqVAvLZJ+jPMBb7rEd86/BWwKbyp5iGxu9eZmpVJqLbXx3ec720a64QGyKZGi9nLRcgowV2&#13;
                                zaM0285LQyMRh5vkzFBGZ1bTnQHm2gcctsIucD4oWaEKAHzfuw4zo4xALf+yb8c3q2e0JqEs0SB0&#13;
                                F2hQR1zmTfVtvVtlIoFffjK45ZyN4DifWXW8
                                </ds:X509Certificate>
                            </ds:X509Data>
                            <ds:KeyValue>
                                <ds:RSAKeyValue>
                                    <ds:Modulus>rUY2mu0E7zvpPLVgTlTHH9bpy272o2zcwixZZaxiTZNuGBtdxCFgmWILcscUFi6RErTqUqh947bm&#13;
                                ZNSx9GSDED5QLNRvML4hhawM6/H5/+dcC5nRRyI9wMhfWLuIFUxWbiCTExw+tujXLUlPiqhawetT&#13;
                                72Ldmge5K5FBRBLWoyU4/8RaAsGsx4Ap2gncipIl7JwAHoSnQm2u+IzdweMdLJxXcDyX1xmfpSTa&#13;
                                C6KNn1VMeqU0Xy5cP1SglmjUGxbYU1Xn7rY7Dal3PYoyUo+qvcvJVV9rbjlfkU5lJanC2t91AtFZ&#13;
                                OgEVWgWyMHpX+lQFsFu/u6Vim9Od4dGW4icO7w==</ds:Modulus>
                                    <ds:Exponent>AQAB</ds:Exponent>
                                </ds:RSAKeyValue>
                            </ds:KeyValue>
                        </ds:KeyInfo>
                        <ds:Object>
                            <xades:QualifyingProperties xmlns:xades="http://uri.etsi.org/01903/v1.3.2#"
                                                        xmlns:xades141="http://uri.etsi.org/01903/v1.4.1#"
                                                        Target="#signature-15bcb63a-8f97-48d2-98db-1ed62c6adc6e">
                                <xades:SignedProperties Id="signedproperties-a271bcee-2f9e-416e-aa50-dc4cc5e547a1">
                                    <xades:SignedSignatureProperties>
                                        <xades:SigningTime>2025-04-11T14:22:00.677+02:00</xades:SigningTime>
                                        <xades:SigningCertificate>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>KrAtjCboIYlzGvOWP5sn3P2g2V8=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>cn=AC FNMT Usuarios,ou=Ceres,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>108399116194388786017724484350348888012</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>gIty5DtXTPWHfLhBqN+IOW04q5Q=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>92211194145327068339343264961472359387</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>7FA1B7IVxJViGeKomltCmSxMLCA=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>485876308206448804701554682760554759</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                        </xades:SigningCertificate>
                                        <xades:SignaturePolicyIdentifier>
                                            <xades:SignaturePolicyId>
                                                <xades:SigPolicyId>
                                                    <xades:Identifier>urn:oid:2.16.724.1.3.1.1.2.1.9</xades:Identifier>
                                                </xades:SigPolicyId>
                                                <xades:SigPolicyHash>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>G7roucf600+f03r/o0bAOQ6WAs0=</ns2:DigestValue>
                                                </xades:SigPolicyHash>
                                                <xades:SigPolicyQualifiers>
                                                    <xades:SigPolicyQualifier>
                                                        <xades:SPURI>https://sede.administracion.gob.es/politica_de_firma_anexo_1.pdf</xades:SPURI>
                                                    </xades:SigPolicyQualifier>
                                                </xades:SigPolicyQualifiers>
                                            </xades:SignaturePolicyId>
                                        </xades:SignaturePolicyIdentifier>
                                    </xades:SignedSignatureProperties>
                                    <xades:SignedDataObjectProperties>
                                        <xades:DataObjectFormat ObjectReference="#reference-1b1031f2-a0ca-4ada-8a3e-c1865a8785ac">
                                            <xades:ObjectIdentifier>
                                                <xades:Identifier>urn:oid:1.2.840.10003.5.109.10</xades:Identifier>
                                                <xades:Description/>
                                            </xades:ObjectIdentifier>
                                            <xades:MimeType>text/xml</xades:MimeType>
                                        </xades:DataObjectFormat>
                                    </xades:SignedDataObjectProperties>
                                </xades:SignedProperties>
                            </xades:QualifyingProperties>
                        </ds:Object>
                    </ds:Signature>
                </RegistroEvento>
            """;

    public static final String EVENTO_XML_NO_VALIDO = """
            <?xml version="1.0" encoding="UTF-8"?>
                <RegistroEvento xmlns="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/EventosSIF.xsd"
                                xmlns:ns2="http://www.w3.org/2000/09/xmldsig#">
                    <IDVersion>1.0</IDVersion>
                    <Evento>
                        <SistemaInformatico>
                            <NombreRazon>Gossan Software Sal</NombreRazon>
                            <NIF>B83699363</NIF>
                            <IDOtro/>
                            <NombreSistemaInformatico>Gossan</NombreSistemaInformatico>
                            <IdSistemaInformatico>01</IdSistemaInformatico>
                            <Version>3.1</Version>
                            <NumeroInstalacion>1</NumeroInstalacion>
                            <TipoUsoPosibleSoloVerifactu>N</TipoUsoPosibleSoloVerifactu>
                            <TipoUsoPosibleMultiOT>S</TipoUsoPosibleMultiOT>
                            <IndicadorMultiplesOT>N</IndicadorMultiplesOT>
                        </SistemaInformatico>
                        <ObligadoEmision>
                            <NombreRazon>Gossan Information Technologies Sl.</NombreRazon>
                            <NIF>B86717014</NIF>
                        </ObligadoEmision>
                        <FechaHoraHusoGenEvento>2025-04-11T14:21:59+02:00</FechaHoraHusoGenEvento>
                        <TipoEvento>03</TipoEvento>
                        <DatosPropiosEvento>
                            <LanzamientoProcesoDeteccionAnomaliasRegFacturacion>
                                <RealizadoProcesoSobreIntegridadHuellasRegFacturacion>S</RealizadoProcesoSobreIntegridadHuellasRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreIntegridadHuellas>1</NumeroDeRegistrosFacturacionProcesadosSobreIntegridadHuellas>
                                <RealizadoProcesoSobreIntegridadFirmasRegFacturacion>S</RealizadoProcesoSobreIntegridadFirmasRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreIntegridadFirmas>1</NumeroDeRegistrosFacturacionProcesadosSobreIntegridadFirmas>
                                <RealizadoProcesoSobreTrazabilidadCadenaRegFacturacion>S</RealizadoProcesoSobreTrazabilidadCadenaRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadCadena>1</NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadCadena>
                                <RealizadoProcesoSobreTrazabilidadFechasRegFacturacion>S</RealizadoProcesoSobreTrazabilidadFechasRegFacturacion>
                                <NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadFechas>1</NumeroDeRegistrosFacturacionProcesadosSobreTrazabilidadFechas>
                            </LanzamientoProcesoDeteccionAnomaliasRegFacturacion>
                        </DatosPropiosEvento>
                        <Encadenamiento>
                            <PrimerEvento>S</PrimerEvento>
                            <EventoAnterior/>
                        </Encadenamiento>
                        <TipoHuella>SHA256</TipoHuella>
                        <HuellaEvento>774085824CE7FA9E641B6921790DD94E6A1A58DAE660552CD1C5842B4847B19AZZZ</HuellaEvento>
                    </Evento>
                    <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#"
                                  Id="signature-15bcb63a-8f97-48d2-98db-1ed62c6adc6e">
                        <ds:SignedInfo>
                            <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                            <ds:SignatureMethod Algorithm="http://www.w3.org/2001/04/xmldsig-more#rsa-sha256"/>
                            <ds:Reference Id="reference-1b1031f2-a0ca-4ada-8a3e-c1865a8785ac"
                                          URI="">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>l4BcXe722eVoQJdQvZhIdHV5g1p3uD7XIaNmHvYjB6Q=</ds:DigestValue>
                            </ds:Reference>
                            <ds:Reference Type="http://uri.etsi.org/01903#SignedProperties"
                                          URI="#signedproperties-a271bcee-2f9e-416e-aa50-dc4cc5e547a1">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>63Og6eDrvG3yxYvofqUO7ofDOjB9YS6pcj+MYmSavxU=</ds:DigestValue>
                            </ds:Reference>
                        </ds:SignedInfo>
                        <ds:SignatureValue>
                                BRalEHp0fj7fx6p/Lf1ZHmjTH3CG6mtvscODE4D9uYbqoW01w/XA7wsfLH5KW0Pr4XFAeA1+IG30&#13;
                                4+nsTP6TjDbQCU77n5OyQDNYMiRhIKNBLNa6Q6w5P+gWmofMJWlTXsN/rommgrWYZuwCaFi5ghpR&#13;
                                2oOy6o1UFuzr9YqzNPI3kwRvIlm/cQe7ic2JFPb5gF+hp1TMFgKh00l5GbuwK+tquv70FblRWo9Q&#13;
                                odKhFhoCh+7IySLACPOpMImQzTE7bYIPi6KA0vj+4LiBxdYT3anme0GxUThMmdO6Acm/cisZMzrx&#13;
                                JBR7UIqnnzOsN5IFLfIZ/mBa1CK7k78y9COeGw==
                                </ds:SignatureValue>
                        <ds:KeyInfo>
                            <ds:X509Data>
                                <ds:X509Certificate>
                                MIIHcDCCBligAwIBAgIQUYzpDtH5VpJi4SHsFMQHzDANBgkqhkiG9w0BAQsFADBLMQswCQYDVQQG&#13;
                                EwJFUzERMA8GA1UECgwIRk5NVC1SQ00xDjAMBgNVBAsMBUNlcmVzMRkwFwYDVQQDDBBBQyBGTk1U&#13;
                                IFVzdWFyaW9zMB4XDTIyMDcyNzExMzA1MloXDTI2MDcyNzExMzA1MlowfzELMAkGA1UEBhMCRVMx&#13;
                                GDAWBgNVBAUTD0lEQ0VTLTAzODk3MDMyRzEPMA0GA1UEKgwGTUlHVUVMMRgwFgYDVQQEDA9NQVJU&#13;
                                SU5FWiBNQURSSUQxKzApBgNVBAMMIk1BUlRJTkVaIE1BRFJJRCBNSUdVRUwgLSAwMzg5NzAzMkcw&#13;
                                ggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCtRjaa7QTvO+k8tWBOVMcf1unLbvajbNzC&#13;
                                LFllrGJNk24YG13EIWCZYgtyxxQWLpEStOpSqH3jtuZk1LH0ZIMQPlAs1G8wviGFrAzr8fn/51wL&#13;
                                mdFHIj3AyF9Yu4gVTFZuIJMTHD626NctSU+KqFrB61PvYt2aB7krkUFEEtajJTj/xFoCwazHgCna&#13;
                                CdyKkiXsnAAehKdCba74jN3B4x0snFdwPJfXGZ+lJNoLoo2fVUx6pTRfLlw/VKCWaNQbFthTVefu&#13;
                                tjsNqXc9ijJSj6q9y8lVX2tuOV+RTmUlqcLa33UC0Vk6ARVaBbIwelf6VAWwW7+7pWKb053h0Zbi&#13;
                                Jw7vAgMBAAGjggQaMIIEFjCBgwYDVR0RBHwweoETYnV0b2Vza29yQGdtYWlsLmNvbaRjMGExGDAW&#13;
                                BgkrBgEEAaxmAQQMCTAzODk3MDMyRzEVMBMGCSsGAQQBrGYBAwwGTUFEUklEMRcwFQYJKwYBBAGs&#13;
                                ZgECDAhNQVJUSU5FWjEVMBMGCSsGAQQBrGYBAQwGTUlHVUVMMAwGA1UdEwEB/wQCMAAwDgYDVR0P&#13;
                                AQH/BAQDAgXgMB0GA1UdJQQWMBQGCCsGAQUFBwMEBggrBgEFBQcDAjAdBgNVHQ4EFgQUnamR52Ii&#13;
                                aWcTj+g19Xw9UN52AgEwHwYDVR0jBBgwFoAUsdRPxCN5+kQFCcbrOc/oNbC4IGQwgYIGCCsGAQUF&#13;
                                BwEBBHYwdDA9BggrBgEFBQcwAYYxaHR0cDovL29jc3B1c3UuY2VydC5mbm10LmVzL29jc3B1c3Uv&#13;
                                T2NzcFJlc3BvbmRlcjAzBggrBgEFBQcwAoYnaHR0cDovL3d3dy5jZXJ0LmZubXQuZXMvY2VydHMv&#13;
                                QUNVU1UuY3J0MIIBFQYDVR0gBIIBDDCCAQgwgfoGCisGAQQBrGYDCgEwgeswKQYIKwYBBQUHAgEW&#13;
                                HWh0dHA6Ly93d3cuY2VydC5mbm10LmVzL2RwY3MvMIG9BggrBgEFBQcCAjCBsAyBrUNlcnRpZmlj&#13;
                                YWRvIGN1YWxpZmljYWRvIGRlIGZpcm1hIGVsZWN0csOzbmljYS4gU3VqZXRvIGEgbGFzIGNvbmRp&#13;
                                Y2lvbmVzIGRlIHVzbyBleHB1ZXN0YXMgZW4gbGEgRFBDIGRlIGxhIEZOTVQtUkNNIGNvbiBOSUY6&#13;
                                IFEyODI2MDA0LUogKEMvSm9yZ2UgSnVhbiAxMDYtMjgwMDktTWFkcmlkLUVzcGHDsWEpMAkGBwQA&#13;
                                i+xAAQAwgboGCCsGAQUFBwEDBIGtMIGqMAgGBgQAjkYBATALBgYEAI5GAQMCAQ8wEwYGBACORgEG&#13;
                                MAkGBwQAjkYBBgEwfAYGBACORgEFMHIwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                                RFNBQ1VzdWFyaW9zX2VzLnBkZhMCZXMwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                                RFNBQ1VzdWFyaW9zX2VuLnBkZhMCZW4wgbUGA1UdHwSBrTCBqjCBp6CBpKCBoYaBnmxkYXA6Ly9s&#13;
                                ZGFwdXN1LmNlcnQuZm5tdC5lcy9jbj1DUkw1ODkyLGNuPUFDJTIwRk5NVCUyMFVzdWFyaW9zLG91&#13;
                                PUNFUkVTLG89Rk5NVC1SQ00sYz1FUz9jZXJ0aWZpY2F0ZVJldm9jYXRpb25MaXN0O2JpbmFyeT9i&#13;
                                YXNlP29iamVjdGNsYXNzPWNSTERpc3RyaWJ1dGlvblBvaW50MA0GCSqGSIb3DQEBCwUAA4IBAQAf&#13;
                                iTwW2cAU3xz9j8Wk/X/5O94JjNg27RuKnimekRSNyuQfVaI6/hjxJnUTK9oQ8HB9/3y/Tq5gbj4i&#13;
                                bETGDBNRFtz2QolDg8VVfQ51z/Lqmijr8Gruu0q4ktt/GFAEDBoATBEfkZ8odUHwpNEwDDoxgRph&#13;
                                h18rXRqVAvLZJ+jPMBb7rEd86/BWwKbyp5iGxu9eZmpVJqLbXx3ec720a64QGyKZGi9nLRcgowV2&#13;
                                zaM0285LQyMRh5vkzFBGZ1bTnQHm2gcctsIucD4oWaEKAHzfuw4zo4xALf+yb8c3q2e0JqEs0SB0&#13;
                                F2hQR1zmTfVtvVtlIoFffjK45ZyN4DifWXW8
                                </ds:X509Certificate>
                            </ds:X509Data>
                            <ds:KeyValue>
                                <ds:RSAKeyValue>
                                    <ds:Modulus>rUY2mu0E7zvpPLVgTlTHH9bpy272o2zcwixZZaxiTZNuGBtdxCFgmWILcscUFi6RErTqUqh947bm&#13;
                                ZNSx9GSDED5QLNRvML4hhawM6/H5/+dcC5nRRyI9wMhfWLuIFUxWbiCTExw+tujXLUlPiqhawetT&#13;
                                72Ldmge5K5FBRBLWoyU4/8RaAsGsx4Ap2gncipIl7JwAHoSnQm2u+IzdweMdLJxXcDyX1xmfpSTa&#13;
                                C6KNn1VMeqU0Xy5cP1SglmjUGxbYU1Xn7rY7Dal3PYoyUo+qvcvJVV9rbjlfkU5lJanC2t91AtFZ&#13;
                                OgEVWgWyMHpX+lQFsFu/u6Vim9Od4dGW4icO7w==</ds:Modulus>
                                    <ds:Exponent>AQAB</ds:Exponent>
                                </ds:RSAKeyValue>
                            </ds:KeyValue>
                        </ds:KeyInfo>
                        <ds:Object>
                            <xades:QualifyingProperties xmlns:xades="http://uri.etsi.org/01903/v1.3.2#"
                                                        xmlns:xades141="http://uri.etsi.org/01903/v1.4.1#"
                                                        Target="#signature-15bcb63a-8f97-48d2-98db-1ed62c6adc6e">
                                <xades:SignedProperties Id="signedproperties-a271bcee-2f9e-416e-aa50-dc4cc5e547a1">
                                    <xades:SignedSignatureProperties>
                                        <xades:SigningTime>2025-04-11T14:22:00.677+02:00</xades:SigningTime>
                                        <xades:SigningCertificate>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>KrAtjCboIYlzGvOWP5sn3P2g2V8=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>cn=AC FNMT Usuarios,ou=Ceres,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>108399116194388786017724484350348888012</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>gIty5DtXTPWHfLhBqN+IOW04q5Q=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>92211194145327068339343264961472359387</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>7FA1B7IVxJViGeKomltCmSxMLCA=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>485876308206448804701554682760554759</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                        </xades:SigningCertificate>
                                        <xades:SignaturePolicyIdentifier>
                                            <xades:SignaturePolicyId>
                                                <xades:SigPolicyId>
                                                    <xades:Identifier>urn:oid:2.16.724.1.3.1.1.2.1.9</xades:Identifier>
                                                </xades:SigPolicyId>
                                                <xades:SigPolicyHash>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>G7roucf600+f03r/o0bAOQ6WAs0=</ns2:DigestValue>
                                                </xades:SigPolicyHash>
                                                <xades:SigPolicyQualifiers>
                                                    <xades:SigPolicyQualifier>
                                                        <xades:SPURI>https://sede.administracion.gob.es/politica_de_firma_anexo_1.pdf</xades:SPURI>
                                                    </xades:SigPolicyQualifier>
                                                </xades:SigPolicyQualifiers>
                                            </xades:SignaturePolicyId>
                                        </xades:SignaturePolicyIdentifier>
                                    </xades:SignedSignatureProperties>
                                    <xades:SignedDataObjectProperties>
                                        <xades:DataObjectFormat ObjectReference="#reference-1b1031f2-a0ca-4ada-8a3e-c1865a8785ac">
                                            <xades:ObjectIdentifier>
                                                <xades:Identifier>urn:oid:1.2.840.10003.5.109.10</xades:Identifier>
                                                <xades:Description/>
                                            </xades:ObjectIdentifier>
                                            <xades:MimeType>text/xml</xades:MimeType>
                                        </xades:DataObjectFormat>
                                    </xades:SignedDataObjectProperties>
                                </xades:SignedProperties>
                            </xades:QualifyingProperties>
                        </ds:Object>
                    </ds:Signature>
                </RegistroEvento>
            """;

    public static final String REGISTRO_XML_VALIDO = """
            <?xml version="1.0" encoding="UTF-8"?>
                <RegistroAlta xmlns:ns2="http://www.w3.org/2000/09/xmldsig#"
                              xmlns:ns3="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/SuministroInformacion.xsd">
                    <ns3:IDVersion>1.0</ns3:IDVersion>
                    <ns3:IDFactura>
                        <ns3:IDEmisorFactura>B86717014</ns3:IDEmisorFactura>
                        <ns3:NumSerieFactura>I--000040--24</ns3:NumSerieFactura>
                        <ns3:FechaExpedicionFactura>06-11-2024</ns3:FechaExpedicionFactura>
                    </ns3:IDFactura>
                    <ns3:RefExterna>1</ns3:RefExterna>
                    <ns3:NombreRazonEmisor>Gossan Information Technologies Sl.</ns3:NombreRazonEmisor>
                    <ns3:Subsanacion>N</ns3:Subsanacion>
                    <ns3:RechazoPrevio>X</ns3:RechazoPrevio>
                    <ns3:TipoFactura>F1</ns3:TipoFactura>
                    <ns3:DescripcionOperacion>Alta factura I--000040--24</ns3:DescripcionOperacion>
                    <ns3:Destinatarios>
                        <ns3:IDDestinatario>
                            <ns3:NombreRazon>Ayuntamiento Rociana Del Condado</ns3:NombreRazon>
                            <ns3:NIF>P2106000I</ns3:NIF>
                        </ns3:IDDestinatario>
                    </ns3:Destinatarios>
                    <ns3:Desglose>
                        <ns3:DetalleDesglose>
                            <ns3:Impuesto>01</ns3:Impuesto>
                            <ns3:ClaveRegimen>01</ns3:ClaveRegimen>
                            <ns3:CalificacionOperacion>S1</ns3:CalificacionOperacion>
                            <ns3:TipoImpositivo>21.00</ns3:TipoImpositivo>
                            <ns3:BaseImponibleOimporteNoSujeto>847.00</ns3:BaseImponibleOimporteNoSujeto>
                            <ns3:CuotaRepercutida>177.87</ns3:CuotaRepercutida>
                        </ns3:DetalleDesglose>
                    </ns3:Desglose>
                    <ns3:CuotaTotal>177.87</ns3:CuotaTotal>
                    <ns3:ImporteTotal>1024.87</ns3:ImporteTotal>
                    <ns3:Encadenamiento>
                        <ns3:PrimerRegistro>S</ns3:PrimerRegistro>
                    </ns3:Encadenamiento>
                    <ns3:SistemaInformatico>
                        <ns3:NombreRazon>Gossan Software Sal</ns3:NombreRazon>
                        <ns3:NIF>B83699363</ns3:NIF>
                        <ns3:NombreSistemaInformatico>Gossan</ns3:NombreSistemaInformatico>
                        <ns3:IdSistemaInformatico>01</ns3:IdSistemaInformatico>
                        <ns3:Version>3.1</ns3:Version>
                        <ns3:NumeroInstalacion>1</ns3:NumeroInstalacion>
                        <ns3:TipoUsoPosibleSoloVerifactu>N</ns3:TipoUsoPosibleSoloVerifactu>
                        <ns3:TipoUsoPosibleMultiOT>S</ns3:TipoUsoPosibleMultiOT>
                        <ns3:IndicadorMultiplesOT>N</ns3:IndicadorMultiplesOT>
                    </ns3:SistemaInformatico>
                    <ns3:FechaHoraHusoGenRegistro>2025-04-11T14:20:15+02:00</ns3:FechaHoraHusoGenRegistro>
                    <ns3:TipoHuella>01</ns3:TipoHuella>
                    <ns3:Huella>3A677DB593CFF52D68D36A49920027E7FA5811B5F66E774C669A07F6290D0409</ns3:Huella>
                    <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#"
                                  Id="signature-ee834e2f-9898-46f9-9824-d1d6d183f0a2">
                        <ds:SignedInfo>
                            <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                            <ds:SignatureMethod Algorithm="http://www.w3.org/2001/04/xmldsig-more#rsa-sha256"/>
                            <ds:Reference Id="reference-c960c14d-030a-4c41-bc0f-2083b963fc8b"
                                          URI="">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>uXokaYQzmSiMykT8wHmS20HSNZQgZF675LDG2llz/kQ=</ds:DigestValue>
                            </ds:Reference>
                            <ds:Reference Type="http://uri.etsi.org/01903#SignedProperties"
                                          URI="#signedproperties-829003ac-174c-4a56-9c5c-dbd9b2effb17">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>LqdBXOAQBljtHt1Sp85oqSsn5+JMhhOOj2xSIMt0uIo=</ds:DigestValue>
                            </ds:Reference>
                        </ds:SignedInfo>
                        <ds:SignatureValue>
                JCH9KFA+ueK+ylWCyUbM4MpHIV42lq8fsIkj7b9KjLevtV336UZeq1DRYQQUKbyqNwOVAMyXZTyX&#13;
                V9npz1gWa+0uwvS7yAelbuhkNH2/on7cLQcvWv/70/CSS7XZ1UhyB5w/7HEWHeYiAZMUC1PWalM9&#13;
                J1L5OA0o+d2Exro79ocsgxXvUDhCfJy4ljKtcTL8hF+WR+feKy5twryw7xDMsKVaowUCnSHIhB9S&#13;
                0nbtzmDSVL/UPhnx0QlOmuw1qPb++1pht3btT22g0/IejWMCh1eYHZ9GFcrT3TPdZKWvQJBKtcSR&#13;
                flG0Bwwu63cdrXBt6APuIqHHYML4TEwUVqX36g==
                </ds:SignatureValue>
                        <ds:KeyInfo>
                            <ds:X509Data>
                                <ds:X509Certificate>
                MIIHcDCCBligAwIBAgIQUYzpDtH5VpJi4SHsFMQHzDANBgkqhkiG9w0BAQsFADBLMQswCQYDVQQG&#13;
                EwJFUzERMA8GA1UECgwIRk5NVC1SQ00xDjAMBgNVBAsMBUNlcmVzMRkwFwYDVQQDDBBBQyBGTk1U&#13;
                IFVzdWFyaW9zMB4XDTIyMDcyNzExMzA1MloXDTI2MDcyNzExMzA1MlowfzELMAkGA1UEBhMCRVMx&#13;
                GDAWBgNVBAUTD0lEQ0VTLTAzODk3MDMyRzEPMA0GA1UEKgwGTUlHVUVMMRgwFgYDVQQEDA9NQVJU&#13;
                SU5FWiBNQURSSUQxKzApBgNVBAMMIk1BUlRJTkVaIE1BRFJJRCBNSUdVRUwgLSAwMzg5NzAzMkcw&#13;
                ggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCtRjaa7QTvO+k8tWBOVMcf1unLbvajbNzC&#13;
                LFllrGJNk24YG13EIWCZYgtyxxQWLpEStOpSqH3jtuZk1LH0ZIMQPlAs1G8wviGFrAzr8fn/51wL&#13;
                mdFHIj3AyF9Yu4gVTFZuIJMTHD626NctSU+KqFrB61PvYt2aB7krkUFEEtajJTj/xFoCwazHgCna&#13;
                CdyKkiXsnAAehKdCba74jN3B4x0snFdwPJfXGZ+lJNoLoo2fVUx6pTRfLlw/VKCWaNQbFthTVefu&#13;
                tjsNqXc9ijJSj6q9y8lVX2tuOV+RTmUlqcLa33UC0Vk6ARVaBbIwelf6VAWwW7+7pWKb053h0Zbi&#13;
                Jw7vAgMBAAGjggQaMIIEFjCBgwYDVR0RBHwweoETYnV0b2Vza29yQGdtYWlsLmNvbaRjMGExGDAW&#13;
                BgkrBgEEAaxmAQQMCTAzODk3MDMyRzEVMBMGCSsGAQQBrGYBAwwGTUFEUklEMRcwFQYJKwYBBAGs&#13;
                ZgECDAhNQVJUSU5FWjEVMBMGCSsGAQQBrGYBAQwGTUlHVUVMMAwGA1UdEwEB/wQCMAAwDgYDVR0P&#13;
                AQH/BAQDAgXgMB0GA1UdJQQWMBQGCCsGAQUFBwMEBggrBgEFBQcDAjAdBgNVHQ4EFgQUnamR52Ii&#13;
                aWcTj+g19Xw9UN52AgEwHwYDVR0jBBgwFoAUsdRPxCN5+kQFCcbrOc/oNbC4IGQwgYIGCCsGAQUF&#13;
                BwEBBHYwdDA9BggrBgEFBQcwAYYxaHR0cDovL29jc3B1c3UuY2VydC5mbm10LmVzL29jc3B1c3Uv&#13;
                T2NzcFJlc3BvbmRlcjAzBggrBgEFBQcwAoYnaHR0cDovL3d3dy5jZXJ0LmZubXQuZXMvY2VydHMv&#13;
                QUNVU1UuY3J0MIIBFQYDVR0gBIIBDDCCAQgwgfoGCisGAQQBrGYDCgEwgeswKQYIKwYBBQUHAgEW&#13;
                HWh0dHA6Ly93d3cuY2VydC5mbm10LmVzL2RwY3MvMIG9BggrBgEFBQcCAjCBsAyBrUNlcnRpZmlj&#13;
                YWRvIGN1YWxpZmljYWRvIGRlIGZpcm1hIGVsZWN0csOzbmljYS4gU3VqZXRvIGEgbGFzIGNvbmRp&#13;
                Y2lvbmVzIGRlIHVzbyBleHB1ZXN0YXMgZW4gbGEgRFBDIGRlIGxhIEZOTVQtUkNNIGNvbiBOSUY6&#13;
                IFEyODI2MDA0LUogKEMvSm9yZ2UgSnVhbiAxMDYtMjgwMDktTWFkcmlkLUVzcGHDsWEpMAkGBwQA&#13;
                i+xAAQAwgboGCCsGAQUFBwEDBIGtMIGqMAgGBgQAjkYBATALBgYEAI5GAQMCAQ8wEwYGBACORgEG&#13;
                MAkGBwQAjkYBBgEwfAYGBACORgEFMHIwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                RFNBQ1VzdWFyaW9zX2VzLnBkZhMCZXMwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                RFNBQ1VzdWFyaW9zX2VuLnBkZhMCZW4wgbUGA1UdHwSBrTCBqjCBp6CBpKCBoYaBnmxkYXA6Ly9s&#13;
                ZGFwdXN1LmNlcnQuZm5tdC5lcy9jbj1DUkw1ODkyLGNuPUFDJTIwRk5NVCUyMFVzdWFyaW9zLG91&#13;
                PUNFUkVTLG89Rk5NVC1SQ00sYz1FUz9jZXJ0aWZpY2F0ZVJldm9jYXRpb25MaXN0O2JpbmFyeT9i&#13;
                YXNlP29iamVjdGNsYXNzPWNSTERpc3RyaWJ1dGlvblBvaW50MA0GCSqGSIb3DQEBCwUAA4IBAQAf&#13;
                iTwW2cAU3xz9j8Wk/X/5O94JjNg27RuKnimekRSNyuQfVaI6/hjxJnUTK9oQ8HB9/3y/Tq5gbj4i&#13;
                bETGDBNRFtz2QolDg8VVfQ51z/Lqmijr8Gruu0q4ktt/GFAEDBoATBEfkZ8odUHwpNEwDDoxgRph&#13;
                h18rXRqVAvLZJ+jPMBb7rEd86/BWwKbyp5iGxu9eZmpVJqLbXx3ec720a64QGyKZGi9nLRcgowV2&#13;
                zaM0285LQyMRh5vkzFBGZ1bTnQHm2gcctsIucD4oWaEKAHzfuw4zo4xALf+yb8c3q2e0JqEs0SB0&#13;
                F2hQR1zmTfVtvVtlIoFffjK45ZyN4DifWXW8
                </ds:X509Certificate>
                            </ds:X509Data>
                            <ds:KeyValue>
                                <ds:RSAKeyValue>
                                    <ds:Modulus>rUY2mu0E7zvpPLVgTlTHH9bpy272o2zcwixZZaxiTZNuGBtdxCFgmWILcscUFi6RErTqUqh947bm&#13;
                ZNSx9GSDED5QLNRvML4hhawM6/H5/+dcC5nRRyI9wMhfWLuIFUxWbiCTExw+tujXLUlPiqhawetT&#13;
                72Ldmge5K5FBRBLWoyU4/8RaAsGsx4Ap2gncipIl7JwAHoSnQm2u+IzdweMdLJxXcDyX1xmfpSTa&#13;
                C6KNn1VMeqU0Xy5cP1SglmjUGxbYU1Xn7rY7Dal3PYoyUo+qvcvJVV9rbjlfkU5lJanC2t91AtFZ&#13;
                OgEVWgWyMHpX+lQFsFu/u6Vim9Od4dGW4icO7w==</ds:Modulus>
                                    <ds:Exponent>AQAB</ds:Exponent>
                                </ds:RSAKeyValue>
                            </ds:KeyValue>
                        </ds:KeyInfo>
                        <ds:Object>
                            <xades:QualifyingProperties xmlns:xades="http://uri.etsi.org/01903/v1.3.2#"
                                                        xmlns:xades141="http://uri.etsi.org/01903/v1.4.1#"
                                                        Target="#signature-ee834e2f-9898-46f9-9824-d1d6d183f0a2">
                                <xades:SignedProperties Id="signedproperties-829003ac-174c-4a56-9c5c-dbd9b2effb17">
                                    <xades:SignedSignatureProperties>
                                        <xades:SigningTime>2025-04-11T14:20:16.898+02:00</xades:SigningTime>
                                        <xades:SigningCertificate>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>KrAtjCboIYlzGvOWP5sn3P2g2V8=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>cn=AC FNMT Usuarios,ou=Ceres,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>108399116194388786017724484350348888012</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>gIty5DtXTPWHfLhBqN+IOW04q5Q=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>92211194145327068339343264961472359387</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>7FA1B7IVxJViGeKomltCmSxMLCA=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>485876308206448804701554682760554759</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                        </xades:SigningCertificate>
                                        <xades:SignaturePolicyIdentifier>
                                            <xades:SignaturePolicyId>
                                                <xades:SigPolicyId>
                                                    <xades:Identifier>urn:oid:2.16.724.1.3.1.1.2.1.9</xades:Identifier>
                                                </xades:SigPolicyId>
                                                <xades:SigPolicyHash>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>G7roucf600+f03r/o0bAOQ6WAs0=</ns2:DigestValue>
                                                </xades:SigPolicyHash>
                                                <xades:SigPolicyQualifiers>
                                                    <xades:SigPolicyQualifier>
                                                        <xades:SPURI>https://sede.administracion.gob.es/politica_de_firma_anexo_1.pdf</xades:SPURI>
                                                    </xades:SigPolicyQualifier>
                                                </xades:SigPolicyQualifiers>
                                            </xades:SignaturePolicyId>
                                        </xades:SignaturePolicyIdentifier>
                                    </xades:SignedSignatureProperties>
                                    <xades:SignedDataObjectProperties>
                                        <xades:DataObjectFormat ObjectReference="#reference-c960c14d-030a-4c41-bc0f-2083b963fc8b">
                                            <xades:ObjectIdentifier>
                                                <xades:Identifier>urn:oid:1.2.840.10003.5.109.10</xades:Identifier>
                                                <xades:Description/>
                                            </xades:ObjectIdentifier>
                                            <xades:MimeType>text/xml</xades:MimeType>
                                        </xades:DataObjectFormat>
                                    </xades:SignedDataObjectProperties>
                                </xades:SignedProperties>
                            </xades:QualifyingProperties>
                        </ds:Object>
                    </ds:Signature>
                </RegistroAlta>
            """;

    public static final String REGISTRO_XML_NO_VALIDO = """
            <?xml version="1.0" encoding="UTF-8"?>
                <RegistroAlta xmlns:ns2="http://www.w3.org/2000/09/xmldsig#"
                              xmlns:ns3="https://www2.agenciatributaria.gob.es/static_files/common/internet/dep/aplicaciones/es/aeat/tike/cont/ws/SuministroInformacion.xsd">
                    <ns3:IDVersion>1.0</ns3:IDVersion>
                    <ns3:IDFactura>
                        <ns3:IDEmisorFactura>B86717014</ns3:IDEmisorFactura>
                        <ns3:NumSerieFactura>I--000040--24</ns3:NumSerieFactura>
                        <ns3:FechaExpedicionFactura>06-11-2024</ns3:FechaExpedicionFactura>
                    </ns3:IDFactura>
                    <ns3:RefExterna>1</ns3:RefExterna>
                    <ns3:NombreRazonEmisor>Gossan Information Technologies Sl.</ns3:NombreRazonEmisor>
                    <ns3:Subsanacion>N</ns3:Subsanacion>
                    <ns3:RechazoPrevio>X</ns3:RechazoPrevio>
                    <ns3:TipoFactura>F1</ns3:TipoFactura>
                    <ns3:DescripcionOperacion>Alta factura I--000040--24</ns3:DescripcionOperacion>
                    <ns3:Destinatarios>
                        <ns3:IDDestinatario>
                            <ns3:NombreRazon>Ayuntamiento Rociana Del Condado</ns3:NombreRazon>
                            <ns3:NIF>P2106000I</ns3:NIF>
                        </ns3:IDDestinatario>
                    </ns3:Destinatarios>
                    <ns3:Desglose>
                        <ns3:DetalleDesglose>
                            <ns3:Impuesto>01</ns3:Impuesto>
                            <ns3:ClaveRegimen>01</ns3:ClaveRegimen>
                            <ns3:CalificacionOperacion>S1</ns3:CalificacionOperacion>
                            <ns3:TipoImpositivo>21.00</ns3:TipoImpositivo>
                            <ns3:BaseImponibleOimporteNoSujeto>847.00</ns3:BaseImponibleOimporteNoSujeto>
                            <ns3:CuotaRepercutida>177.87</ns3:CuotaRepercutida>
                        </ns3:DetalleDesglose>
                    </ns3:Desglose>
                    <ns3:CuotaTotal>177.87</ns3:CuotaTotal>
                    <ns3:ImporteTotal>1024.87</ns3:ImporteTotal>
                    <ns3:Encadenamiento>
                        <ns3:PrimerRegistro>S</ns3:PrimerRegistro>
                    </ns3:Encadenamiento>
                    <ns3:SistemaInformatico>
                        <ns3:NombreRazon>Gossan Software Sal</ns3:NombreRazon>
                        <ns3:NIF>B83699363</ns3:NIF>
                        <ns3:NombreSistemaInformatico>Gossan</ns3:NombreSistemaInformatico>
                        <ns3:IdSistemaInformatico>01</ns3:IdSistemaInformatico>
                        <ns3:Version>3.1</ns3:Version>
                        <ns3:NumeroInstalacion>1</ns3:NumeroInstalacion>
                        <ns3:TipoUsoPosibleSoloVerifactu>N</ns3:TipoUsoPosibleSoloVerifactu>
                        <ns3:TipoUsoPosibleMultiOT>S</ns3:TipoUsoPosibleMultiOT>
                        <ns3:IndicadorMultiplesOT>N</ns3:IndicadorMultiplesOT>
                    </ns3:SistemaInformatico>
                    <ns3:FechaHoraHusoGenRegistro>2025-04-11T14:20:15+02:00</ns3:FechaHoraHusoGenRegistro>
                    <ns3:TipoHuella>01</ns3:TipoHuella>
                    <ns3:Huella>3A677DB593CFF52D68D36A49920027E7FA5811B5F66E774C669A07F6290D0409ZZZ</ns3:Huella>
                    <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#"
                                  Id="signature-ee834e2f-9898-46f9-9824-d1d6d183f0a2">
                        <ds:SignedInfo>
                            <ds:CanonicalizationMethod Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                            <ds:SignatureMethod Algorithm="http://www.w3.org/2001/04/xmldsig-more#rsa-sha256"/>
                            <ds:Reference Id="reference-c960c14d-030a-4c41-bc0f-2083b963fc8b"
                                          URI="">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>uXokaYQzmSiMykT8wHmS20HSNZQgZF675LDG2llz/kQ=</ds:DigestValue>
                            </ds:Reference>
                            <ds:Reference Type="http://uri.etsi.org/01903#SignedProperties"
                                          URI="#signedproperties-829003ac-174c-4a56-9c5c-dbd9b2effb17">
                                <ds:Transforms>
                                    <ds:Transform Algorithm="http://www.w3.org/TR/2001/REC-xml-c14n-20010315"/>
                                </ds:Transforms>
                                <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
                                <ds:DigestValue>LqdBXOAQBljtHt1Sp85oqSsn5+JMhhOOj2xSIMt0uIo=</ds:DigestValue>
                            </ds:Reference>
                        </ds:SignedInfo>
                        <ds:SignatureValue>
                JCH9KFA+ueK+ylWCyUbM4MpHIV42lq8fsIkj7b9KjLevtV336UZeq1DRYQQUKbyqNwOVAMyXZTyX&#13;
                V9npz1gWa+0uwvS7yAelbuhkNH2/on7cLQcvWv/70/CSS7XZ1UhyB5w/7HEWHeYiAZMUC1PWalM9&#13;
                J1L5OA0o+d2Exro79ocsgxXvUDhCfJy4ljKtcTL8hF+WR+feKy5twryw7xDMsKVaowUCnSHIhB9S&#13;
                0nbtzmDSVL/UPhnx0QlOmuw1qPb++1pht3btT22g0/IejWMCh1eYHZ9GFcrT3TPdZKWvQJBKtcSR&#13;
                flG0Bwwu63cdrXBt6APuIqHHYML4TEwUVqX36g==
                </ds:SignatureValue>
                        <ds:KeyInfo>
                            <ds:X509Data>
                                <ds:X509Certificate>
                MIIHcDCCBligAwIBAgIQUYzpDtH5VpJi4SHsFMQHzDANBgkqhkiG9w0BAQsFADBLMQswCQYDVQQG&#13;
                EwJFUzERMA8GA1UECgwIRk5NVC1SQ00xDjAMBgNVBAsMBUNlcmVzMRkwFwYDVQQDDBBBQyBGTk1U&#13;
                IFVzdWFyaW9zMB4XDTIyMDcyNzExMzA1MloXDTI2MDcyNzExMzA1MlowfzELMAkGA1UEBhMCRVMx&#13;
                GDAWBgNVBAUTD0lEQ0VTLTAzODk3MDMyRzEPMA0GA1UEKgwGTUlHVUVMMRgwFgYDVQQEDA9NQVJU&#13;
                SU5FWiBNQURSSUQxKzApBgNVBAMMIk1BUlRJTkVaIE1BRFJJRCBNSUdVRUwgLSAwMzg5NzAzMkcw&#13;
                ggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCtRjaa7QTvO+k8tWBOVMcf1unLbvajbNzC&#13;
                LFllrGJNk24YG13EIWCZYgtyxxQWLpEStOpSqH3jtuZk1LH0ZIMQPlAs1G8wviGFrAzr8fn/51wL&#13;
                mdFHIj3AyF9Yu4gVTFZuIJMTHD626NctSU+KqFrB61PvYt2aB7krkUFEEtajJTj/xFoCwazHgCna&#13;
                CdyKkiXsnAAehKdCba74jN3B4x0snFdwPJfXGZ+lJNoLoo2fVUx6pTRfLlw/VKCWaNQbFthTVefu&#13;
                tjsNqXc9ijJSj6q9y8lVX2tuOV+RTmUlqcLa33UC0Vk6ARVaBbIwelf6VAWwW7+7pWKb053h0Zbi&#13;
                Jw7vAgMBAAGjggQaMIIEFjCBgwYDVR0RBHwweoETYnV0b2Vza29yQGdtYWlsLmNvbaRjMGExGDAW&#13;
                BgkrBgEEAaxmAQQMCTAzODk3MDMyRzEVMBMGCSsGAQQBrGYBAwwGTUFEUklEMRcwFQYJKwYBBAGs&#13;
                ZgECDAhNQVJUSU5FWjEVMBMGCSsGAQQBrGYBAQwGTUlHVUVMMAwGA1UdEwEB/wQCMAAwDgYDVR0P&#13;
                AQH/BAQDAgXgMB0GA1UdJQQWMBQGCCsGAQUFBwMEBggrBgEFBQcDAjAdBgNVHQ4EFgQUnamR52Ii&#13;
                aWcTj+g19Xw9UN52AgEwHwYDVR0jBBgwFoAUsdRPxCN5+kQFCcbrOc/oNbC4IGQwgYIGCCsGAQUF&#13;
                BwEBBHYwdDA9BggrBgEFBQcwAYYxaHR0cDovL29jc3B1c3UuY2VydC5mbm10LmVzL29jc3B1c3Uv&#13;
                T2NzcFJlc3BvbmRlcjAzBggrBgEFBQcwAoYnaHR0cDovL3d3dy5jZXJ0LmZubXQuZXMvY2VydHMv&#13;
                QUNVU1UuY3J0MIIBFQYDVR0gBIIBDDCCAQgwgfoGCisGAQQBrGYDCgEwgeswKQYIKwYBBQUHAgEW&#13;
                HWh0dHA6Ly93d3cuY2VydC5mbm10LmVzL2RwY3MvMIG9BggrBgEFBQcCAjCBsAyBrUNlcnRpZmlj&#13;
                YWRvIGN1YWxpZmljYWRvIGRlIGZpcm1hIGVsZWN0csOzbmljYS4gU3VqZXRvIGEgbGFzIGNvbmRp&#13;
                Y2lvbmVzIGRlIHVzbyBleHB1ZXN0YXMgZW4gbGEgRFBDIGRlIGxhIEZOTVQtUkNNIGNvbiBOSUY6&#13;
                IFEyODI2MDA0LUogKEMvSm9yZ2UgSnVhbiAxMDYtMjgwMDktTWFkcmlkLUVzcGHDsWEpMAkGBwQA&#13;
                i+xAAQAwgboGCCsGAQUFBwEDBIGtMIGqMAgGBgQAjkYBATALBgYEAI5GAQMCAQ8wEwYGBACORgEG&#13;
                MAkGBwQAjkYBBgEwfAYGBACORgEFMHIwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                RFNBQ1VzdWFyaW9zX2VzLnBkZhMCZXMwNxYxaHR0cHM6Ly93d3cuY2VydC5mbm10LmVzL3Bkcy9Q&#13;
                RFNBQ1VzdWFyaW9zX2VuLnBkZhMCZW4wgbUGA1UdHwSBrTCBqjCBp6CBpKCBoYaBnmxkYXA6Ly9s&#13;
                ZGFwdXN1LmNlcnQuZm5tdC5lcy9jbj1DUkw1ODkyLGNuPUFDJTIwRk5NVCUyMFVzdWFyaW9zLG91&#13;
                PUNFUkVTLG89Rk5NVC1SQ00sYz1FUz9jZXJ0aWZpY2F0ZVJldm9jYXRpb25MaXN0O2JpbmFyeT9i&#13;
                YXNlP29iamVjdGNsYXNzPWNSTERpc3RyaWJ1dGlvblBvaW50MA0GCSqGSIb3DQEBCwUAA4IBAQAf&#13;
                iTwW2cAU3xz9j8Wk/X/5O94JjNg27RuKnimekRSNyuQfVaI6/hjxJnUTK9oQ8HB9/3y/Tq5gbj4i&#13;
                bETGDBNRFtz2QolDg8VVfQ51z/Lqmijr8Gruu0q4ktt/GFAEDBoATBEfkZ8odUHwpNEwDDoxgRph&#13;
                h18rXRqVAvLZJ+jPMBb7rEd86/BWwKbyp5iGxu9eZmpVJqLbXx3ec720a64QGyKZGi9nLRcgowV2&#13;
                zaM0285LQyMRh5vkzFBGZ1bTnQHm2gcctsIucD4oWaEKAHzfuw4zo4xALf+yb8c3q2e0JqEs0SB0&#13;
                F2hQR1zmTfVtvVtlIoFffjK45ZyN4DifWXW8
                </ds:X509Certificate>
                            </ds:X509Data>
                            <ds:KeyValue>
                                <ds:RSAKeyValue>
                                    <ds:Modulus>rUY2mu0E7zvpPLVgTlTHH9bpy272o2zcwixZZaxiTZNuGBtdxCFgmWILcscUFi6RErTqUqh947bm&#13;
                ZNSx9GSDED5QLNRvML4hhawM6/H5/+dcC5nRRyI9wMhfWLuIFUxWbiCTExw+tujXLUlPiqhawetT&#13;
                72Ldmge5K5FBRBLWoyU4/8RaAsGsx4Ap2gncipIl7JwAHoSnQm2u+IzdweMdLJxXcDyX1xmfpSTa&#13;
                C6KNn1VMeqU0Xy5cP1SglmjUGxbYU1Xn7rY7Dal3PYoyUo+qvcvJVV9rbjlfkU5lJanC2t91AtFZ&#13;
                OgEVWgWyMHpX+lQFsFu/u6Vim9Od4dGW4icO7w==</ds:Modulus>
                                    <ds:Exponent>AQAB</ds:Exponent>
                                </ds:RSAKeyValue>
                            </ds:KeyValue>
                        </ds:KeyInfo>
                        <ds:Object>
                            <xades:QualifyingProperties xmlns:xades="http://uri.etsi.org/01903/v1.3.2#"
                                                        xmlns:xades141="http://uri.etsi.org/01903/v1.4.1#"
                                                        Target="#signature-ee834e2f-9898-46f9-9824-d1d6d183f0a2">
                                <xades:SignedProperties Id="signedproperties-829003ac-174c-4a56-9c5c-dbd9b2effb17">
                                    <xades:SignedSignatureProperties>
                                        <xades:SigningTime>2025-04-11T14:20:16.898+02:00</xades:SigningTime>
                                        <xades:SigningCertificate>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>KrAtjCboIYlzGvOWP5sn3P2g2V8=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>cn=AC FNMT Usuarios,ou=Ceres,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>108399116194388786017724484350348888012</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>gIty5DtXTPWHfLhBqN+IOW04q5Q=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>92211194145327068339343264961472359387</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                            <xades:Cert>
                                                <xades:CertDigest>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>7FA1B7IVxJViGeKomltCmSxMLCA=</ns2:DigestValue>
                                                </xades:CertDigest>
                                                <xades:IssuerSerial>
                                                    <ns2:X509IssuerName>ou=AC RAIZ FNMT-RCM,o=FNMT-RCM,c=ES</ns2:X509IssuerName>
                                                    <ns2:X509SerialNumber>485876308206448804701554682760554759</ns2:X509SerialNumber>
                                                </xades:IssuerSerial>
                                            </xades:Cert>
                                        </xades:SigningCertificate>
                                        <xades:SignaturePolicyIdentifier>
                                            <xades:SignaturePolicyId>
                                                <xades:SigPolicyId>
                                                    <xades:Identifier>urn:oid:2.16.724.1.3.1.1.2.1.9</xades:Identifier>
                                                </xades:SigPolicyId>
                                                <xades:SigPolicyHash>
                                                    <ns2:DigestMethod Algorithm="http://www.w3.org/2000/09/xmldsig#sha1"/>
                                                    <ns2:DigestValue>G7roucf600+f03r/o0bAOQ6WAs0=</ns2:DigestValue>
                                                </xades:SigPolicyHash>
                                                <xades:SigPolicyQualifiers>
                                                    <xades:SigPolicyQualifier>
                                                        <xades:SPURI>https://sede.administracion.gob.es/politica_de_firma_anexo_1.pdf</xades:SPURI>
                                                    </xades:SigPolicyQualifier>
                                                </xades:SigPolicyQualifiers>
                                            </xades:SignaturePolicyId>
                                        </xades:SignaturePolicyIdentifier>
                                    </xades:SignedSignatureProperties>
                                    <xades:SignedDataObjectProperties>
                                        <xades:DataObjectFormat ObjectReference="#reference-c960c14d-030a-4c41-bc0f-2083b963fc8b">
                                            <xades:ObjectIdentifier>
                                                <xades:Identifier>urn:oid:1.2.840.10003.5.109.10</xades:Identifier>
                                                <xades:Description/>
                                            </xades:ObjectIdentifier>
                                            <xades:MimeType>text/xml</xades:MimeType>
                                        </xades:DataObjectFormat>
                                    </xades:SignedDataObjectProperties>
                                </xades:SignedProperties>
                            </xades:QualifyingProperties>
                        </ds:Object>
                    </ds:Signature>
                </RegistroAlta>
             """;
}
