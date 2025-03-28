package es.gossan.kernel.app.it.verifactu.business;

import java.io.IOException;
import java.util.List;
import java.util.Map.Entry;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.xml.sax.SAXException;

import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import jakarta.xml.bind.JAXBException;
import xades4j.XAdES4jException;

public interface IVerificacionAnomaliasVFBusiness {

    public List<Entry<String, Boolean>> verificar(EventoVFDTO... eventosVF) throws BusinessException, RuleException, ApiException, JAXBException,
            ParserConfigurationException, SAXException, IOException, XAdES4jException, TransformerException;

    public List<Entry<String, Boolean>> verificar(RegistroVFDTO... registrosVF) throws BusinessException, RuleException, ApiException, JAXBException,
            ParserConfigurationException, SAXException, IOException, XAdES4jException, TransformerException;
}
