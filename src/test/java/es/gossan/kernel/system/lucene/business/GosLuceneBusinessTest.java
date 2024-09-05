package es.gossan.kernel.system.lucene.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.assertj.core.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.kernel.system.lucene.mapper.IndexClienteCCMapper;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.kernel.test.utils.ClienteTestHelper;

//@RunWith(MockitoJUnitRunner.class)
public class GosLuceneBusinessTest {

    @InjectMocks
    private GosLuceneBusiness lucene;

    @Mock
    private IParamGSBusiness paramGSBusiness;
    @Mock
    private IndexClienteCCMapper dao;

    // @Test
    public void updateCustomer() throws Exception {
        final ClienteCCDTO cliente = ClienteTestHelper.build.createValid();
        cliente.setId(1002l);

        ParamGSDTO indexDir = new ParamGSDTO(FinalParamGSEnum.LUCENE_URL.getKey());
        indexDir.setValor("/Users/gossan/app/resources/lucene/DEFAULT");
        given(paramGSBusiness.obtenerValor(FinalParamGSEnum.LUCENE_URL)).willReturn(indexDir.getValor());
        given(paramGSBusiness.obtenerParametro(FinalParamGSEnum.LUCENE_URL)).willReturn(indexDir);

        given(dao.getForIndex(argThat(c -> c.getId().equals(cliente.getId())))).willReturn(Collections.singletonList(cliente));
        given(dao.findToIndex(any())).willReturn(cliente.getDirecciones());
        given(dao.findArtiCliAttIndex(any())).willReturn(Collections.emptyList());
        given(dao.getAbonadoForIndex(any())).willReturn(Collections.emptyList());
        given(dao.getRefSerieForIndex(any())).willReturn(Collections.emptyList());

        ExecutorService executor = Executors.newFixedThreadPool(50);

        for (int i = 0; i < 800000; i++) {
            executor.submit(createTask(cliente, i));
        }
        executor.shutdown();

        do {
            Thread.sleep(1000);
        } while (!executor.isTerminated());

        List<GosLuceneDataDTO> result = lucene.search(new GosLuceneQueryDTO(String.valueOf(cliente.getId())));

        Assertions.assertThat(result).isNotEmpty().hasSize(1);
        Assertions.assertThat(result.get(0).getCliente().getCodCliente()).isEqualTo(cliente.getId());
    }

    private Runnable createTask(final ClienteCCDTO cliente, int i) {
        return new Runnable() {

            private int index = i;

            @Override
            public void run() {
                lucene.indexarClienteModificado(new ClienteCCDTO(cliente.getId()));
                // System.out.println(index);

            }
        };
    }

}
