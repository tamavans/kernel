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

import es.gossan.kernel.app.pr.business.ServicioOpencablePRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioOpencablePRMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.common.dto.app.pr.ServicioOpencablePRDTO;

@RunWith(MockitoJUnitRunner.class)
public class ServicioOpencablePRBusinessTest {
    @InjectMocks
    private ServicioOpencablePRBusiness servicioOpencablePRBusiness;

    @Mock
    private ServicioOpencablePRMapper dao;

    @Mock
    private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = ApiException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException, ApiException {
        // when
        servicioOpencablePRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioOpencablePRDTO servicioOpencable = new ServicioOpencablePRDTO(null, 1, 0);
        // when
        servicioOpencablePRBusiness.create(servicioOpencable);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException, ApiException {
        // given
        ServicioOpencablePRDTO servicioOpencable = new ServicioOpencablePRDTO(0l, 1, 0);
        // when
        servicioOpencablePRBusiness.create(servicioOpencable);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullIdOpencable() throws BusinessException, RuleException, ApiException {
        // given
        ServicioOpencablePRDTO servicioOpencable = new ServicioOpencablePRDTO(1l, null, 0);
        // when
        servicioOpencablePRBusiness.create(servicioOpencable);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroIdOpencable() throws BusinessException, RuleException, ApiException {
        // given
        ServicioOpencablePRDTO servicioOpencable = new ServicioOpencablePRDTO(1l, 0, 0);
        // when
        servicioOpencablePRBusiness.create(servicioOpencable);
    }

    @Test(expected = BusinessException.class)
    public void shouldNotBeNullIndTipo() throws BusinessException, RuleException, ApiException {
        // given
        ServicioOpencablePRDTO servicioOpencable = new ServicioOpencablePRDTO(1l, 1, null);
        // when
        servicioOpencablePRBusiness.create(servicioOpencable);
    }

    @Test(expected = BusinessException.class)
    public void shouldBeValidIndTipo() throws BusinessException, RuleException, ApiException {
        // given
        ServicioOpencablePRDTO servicioOpencable = new ServicioOpencablePRDTO(1l, 1, -1);
        // when
        servicioOpencablePRBusiness.create(servicioOpencable);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException, ApiException {
        // given
        ServicioOpencablePRDTO servicioOpencable = new ServicioOpencablePRDTO(1l, 1, 0);
        ServicioOpencablePRDTO servicioOpencableReturn = new ServicioOpencablePRDTO(1l, 1, 0);

        given(dao.find(any(ServicioOpencablePRDTO.class))).willReturn(Collections.singletonList(servicioOpencableReturn));

        // when
        servicioOpencablePRBusiness.create(servicioOpencable);
    }
}
