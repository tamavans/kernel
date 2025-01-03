package es.gossan.kernel.app.pr.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.sql.SQLException;
import java.util.Collections;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.kernel.app.pr.business.ServicioFinetworkPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioFinetworkPRMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.common.dto.app.pr.ServicioFinetworkPRDTO;

@RunWith(MockitoJUnitRunner.class)
public class ServicioFinetworkPRBusinessTest {
    @InjectMocks
    private ServicioFinetworkPRBusiness servicioFinetworkPRBusiness;

    @Mock
    private ServicioFinetworkPRMapper dao;

    @Mock
    private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = ApiException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException, ApiException {
        // when
        servicioFinetworkPRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioFinetworkPRDTO servicioFinetwork = new ServicioFinetworkPRDTO(null, 1);
        // when
        servicioFinetworkPRBusiness.create(servicioFinetwork);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioFinetworkPRDTO servicioFinetwork = new ServicioFinetworkPRDTO(0l, 1);
        // when
        servicioFinetworkPRBusiness.create(servicioFinetwork);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullIdFinetwork() throws BusinessException, RuleException, ApiException {
        // given
        ServicioFinetworkPRDTO servicioFinetwork = new ServicioFinetworkPRDTO(1L, null);
        // when
        servicioFinetworkPRBusiness.create(servicioFinetwork);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroIdFinetwork() throws BusinessException, RuleException, ApiException {
        // given
        ServicioFinetworkPRDTO servicioFinetwork = new ServicioFinetworkPRDTO(1L, 0);
        // when
        servicioFinetworkPRBusiness.create(servicioFinetwork);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException, ApiException {
        // given
        ServicioFinetworkPRDTO servicioFinetwork = new ServicioFinetworkPRDTO(1l, 1);
        ServicioFinetworkPRDTO servicioFinetworkReturn = new ServicioFinetworkPRDTO(1l, 1);

        given(dao.find(any(ServicioFinetworkPRDTO.class))).willReturn(Collections.singletonList(servicioFinetworkReturn));

        // when
        servicioFinetworkPRBusiness.create(servicioFinetwork);
    }
}
