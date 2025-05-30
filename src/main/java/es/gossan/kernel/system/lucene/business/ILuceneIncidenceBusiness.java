package es.gossan.kernel.system.lucene.business;

import java.util.List;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ILuceneIncidenceBusiness {

    void createDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void updateDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void deleteDocument(long codIncidence);

    boolean isActiveLucene();

    List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException, ApiException;

    boolean isActiveSearch();

    void createDocument(List<IncidenciasPasosSPDTO> listIncidenciasPasos);

    void cleanPath() throws BusinessException;
}
