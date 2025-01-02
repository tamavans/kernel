package es.gossan.kernel.app.co.cobros.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IPayLogCOBusiness;
import es.gossan.kernel.app.co.cobros.business.RedSysBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.PayLogCODTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;

@RunWith(MockitoJUnitRunner.class)
public class RedSysBusinessTest {
    @InjectMocks
    private RedSysBusiness redSysBusiness;

    @Mock
    private IPayLogCOBusiness payLogCOBusiness;

    @Mock
    private IUtilsMessages UtilsMessagesEnum;

    @Mock
    private IParamGSBusiness paramGSBusiness;

    @Mock
    private ICarteraCOBusiness carteraCOBusiness;

    @Mock
    private ICollectionCOBusiness collectionCOBusiness;

    @Test
    public void processPaySignValidRedSysResponse() throws BusinessException, RuleException, ApiException {
        RedSysResponseDTO redSysResponse = new RedSysResponseDTO();
        redSysResponse.setParams(
                "eyJEc19EYXRlIjoiMjlcLzEwXC8yMDIwIiwiRHNfSG91ciI6IjAwOjI5IiwiRHNfU2VjdXJlUGF5bWVudCI6IjEiLCJEc19DYXJkX0NvdW50cnkiOiI3MjQiLCJEc19BbW91bnQiOiIxNDUyIiwiRHNfQ3VycmVuY3kiOiI5NzgiLCJEc19PcmRlciI6IjAwMDAwMDAxMjIyMyIsIkRzX01lcmNoYW50Q29kZSI6IjM1MDU5NTg0OSIsIkRzX1Rlcm1pbmFsIjoiMDAxIiwiRHNfUmVzcG9uc2UiOiIwMDAwIiwiRHNfTWVyY2hhbnREYXRhIjoiIiwiRHNfVHJhbnNhY3Rpb25UeXBlIjoiMzgiLCJEc19Db25zdW1lckxhbmd1YWdlIjoiMSIsIkRzX0F1dGhvcmlzYXRpb25Db2RlIjoiMTAyMzI5IiwiRHNfQ2FyZF9CcmFuZCI6IjEifQ==");
        redSysResponse.setSignature("OJRSLPM0lwOmeK4TkzcF89HUwduhVNLCWM_J0rS9lQk=");

        given(paramGSBusiness.obtenerValor(FinalParamGSEnum.RED_SYS_KEYHASH.name() + "350595849" + "1"))
                .willReturn("sq7HjrUOBfKmC576ILgskD5srU870gJ7");

        given(payLogCOBusiness.getByOrder(any(PayLogCODTO.class))).willReturn(new PayLogCODTO(1l));

        CarteraCODTO carteraResponse = new CarteraCODTO();
        carteraResponse.setCodClienteObject(1l);
        carteraResponse.setImpSaldo(1d);
        carteraResponse.setId(1l);
        given(carteraCOBusiness.findById(new CarteraCODTO(1l))).willReturn(carteraResponse);

        given(collectionCOBusiness.vfnPagos(any(CollectionsCODTO.class))).willReturn((long) 0);

        CarteraCODTO cartera = redSysBusiness.processPaySign(redSysResponse);

        Assert.assertTrue(cartera.getId() == 1l);
        Assert.assertTrue(cartera.getCodCliente() == 1l);
        Assert.assertTrue(cartera.getImpSaldo() == 1);
    }
}
