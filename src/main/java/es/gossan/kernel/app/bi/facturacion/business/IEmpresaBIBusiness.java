package es.gossan.kernel.app.bi.facturacion.business;

import java.io.InputStream;
import java.nio.file.Path;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.kernel.app.bi.facturacion.mapper.EmpresaBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IEmpresaBIBusiness extends IBasicBusiness<EmpresaBIDTO, EmpresaBIMapper> {

    EmpresaBIDTO create(EmpresaBIDTO dto, InputStream certificado) throws BusinessException, RuleException, ApiException;

    EmpresaBIDTO modify(EmpresaBIDTO dto, InputStream certificado) throws BusinessException, RuleException, ApiException;

    Path getCertificadoRuta(EmpresaBIDTO dto) throws BusinessException;

}