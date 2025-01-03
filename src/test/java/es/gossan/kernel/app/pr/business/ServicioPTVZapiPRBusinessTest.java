package es.gossan.kernel.app.pr.business;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.kernel.app.pr.business.ServicioPTVZapiPRBusiness;
import es.gossan.kernel.app.pr.mapper.ServicioPTVZapiPRMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.common.dto.app.pr.ServicioPTVZapiPRDTO;

@RunWith(MockitoJUnitRunner.class)
public class ServicioPTVZapiPRBusinessTest {

    @InjectMocks
    private ServicioPTVZapiPRBusiness servicioPTVZapiPRBusiness;

    @Mock
    private ServicioPTVZapiPRMapper servicioPTVZapiPRMapper;

    @Mock
    private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = RuleException.class)
    public void shouldRuleExceptionWhenNoService() throws RuleException, BusinessException, ApiException {
        // given
        final ServicioPTVZapiPRDTO servicioZapi = new ServicioPTVZapiPRDTO(null, "TV VX");
        // when
        servicioPTVZapiPRBusiness.create(servicioZapi);

    }

    @Test(expected = RuleException.class)
    public void shouldRuleExceptionWhenNoTempalte() throws RuleException, BusinessException, ApiException {
        // given
        final ServicioPTVZapiPRDTO servicioZapi = new ServicioPTVZapiPRDTO(6548l, null);
        // when
        servicioPTVZapiPRBusiness.create(servicioZapi);

    }

    @Test(expected = RuleException.class)
    public void shouldRuleExceptionWhenExists() throws RuleException, BusinessException, GossanMapperException, SQLException, ApiException {
        // given
        final ServicioPTVZapiPRDTO servicioZapi = new ServicioPTVZapiPRDTO(6548l, "TV_SERVICE");
        given(servicioPTVZapiPRMapper.find(servicioZapi)).willReturn(Collections.singletonList(servicioZapi));
        // when
        servicioPTVZapiPRBusiness.create(servicioZapi);
    }

    @Test
    public void shouldSaveWhenZapiService() throws RuleException, BusinessException, GossanMapperException, SQLException, ApiException {

        // given
        final ServicioPTVZapiPRDTO servicioZapi = new ServicioPTVZapiPRDTO(6548l, "TV_SERVICE");
        given(servicioPTVZapiPRMapper.find(servicioZapi)).willReturn(Collections.emptyList());

        // when
        ServicioPTVZapiPRDTO result = servicioPTVZapiPRBusiness.create(servicioZapi);

        assertNotNull(result);
        assertNotNull(result.getCodServicio());
        assertTrue(StringUtils.isNotBlank(result.getZapiTemplate()));

        verify(servicioPTVZapiPRMapper, atLeastOnce()).save(argThat(
                dto -> dto.getCodServicio().equals(servicioZapi.getCodServicio()) && dto.getZapiTemplate().equals(servicioZapi.getZapiTemplate())));
    }

    @Test
    public void shouldListWhenGetAll() throws RuleException, BusinessException, GossanMapperException, SQLException, ApiException {

        // given
        final ServicioPTVZapiPRDTO servicioZapi = new ServicioPTVZapiPRDTO(6548l, "TV_SERVICE");
        given(servicioPTVZapiPRMapper.getAll()).willReturn(Collections.singletonList(servicioZapi));

        // when
        List<ServicioPTVZapiPRDTO> list = servicioPTVZapiPRBusiness.findAll(null);

        assertNotNull(list);
        assertFalse(list.isEmpty());

        verify(servicioPTVZapiPRMapper, atLeastOnce()).getAll();
    }

    @Test
    public void shouldListWhenFindField() throws RuleException, BusinessException, GossanMapperException, SQLException, ApiException {

        // given
        final ServicioPTVZapiPRDTO filter = new ServicioPTVZapiPRDTO(null, "TV_SERVICE");
        final ServicioPTVZapiPRDTO itemResult = new ServicioPTVZapiPRDTO(6548l, "TV_SERVICE");
        given(servicioPTVZapiPRMapper.find(filter)).willReturn(Collections.singletonList(itemResult));

        // when
        List<ServicioPTVZapiPRDTO> list = servicioPTVZapiPRBusiness.find(filter);

        assertNotNull(list);
        assertFalse(list.isEmpty());

        for (ServicioPTVZapiPRDTO item : list)
            Assertions.assertThat(filter.getZapiTemplate()).isEqualTo(item.getZapiTemplate());
        verify(servicioPTVZapiPRMapper, atLeastOnce()).find(filter);

    }
}
