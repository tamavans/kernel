package es.gossan.kernel.app.ra.tarificacion.business;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.function.TriConsumer;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.common.dto.app.ra.llamadas.CarrierRADTO;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.ra.tarificacion.VigenciaImportesRADTO;
import es.gossan.common.dto.app.re.informes.PlanTarifExportDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.kernel.app.ra.llamadas.business.ICarrierRABusiness;
import es.gossan.kernel.app.ra.tarificacion.mapper.PlanTarifRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;

@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlanTarifRABusiness extends AdapterBasicBusiness<PlanTarifRADTO, PlanTarifRAMapper> implements IPlanTarifRABusiness {

    private static final long serialVersionUID = -4651888488893899951L;

    private ICarrierRABusiness carrierRABusiness;
    private IAsigImportesRABusiness asigImportesRABusiness;
    private IVigenciaImportesRABusiness vigenciaImportesRABusiness;

    Long tipo = null;
    String[] listCodigos = null;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeFindById(PlanTarifRADTO dto) throws RuleException, BusinessException {

        if (dto.getCodPlantarif() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    public List<PlanTarifExportDTO> exportarPlanTarifario(PlanTarifRADTO dto) throws BusinessException, ApiException {
        List<PlanTarifExportDTO> response = new ArrayList<>();

        procesarExportacionPlanTarifario(dto, (codigo, item, fecha) -> response.add(PlanTarifExportDTO.crearItem(codigo, item, fecha)));

        return response;
    }

    private void procesarExportacionPlanTarifario(PlanTarifRADTO dto, TriConsumer<String, AsigImportesRADTO, Date> consumidorDatos)
            throws BusinessException, ApiException {

        dto = validar(dto);
        getListaCodigos(dto);

        if (listCodigos != null) {
            AsigImportesRADTO asignacion = new AsigImportesRADTO();
            try {
                asignacion.setCodTipImporte(tipo);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
            VigenciaImportesRADTO vigencia = new VigenciaImportesRADTO();

            for (String codigo : listCodigos) {
                List<AsigImportesRADTO> list = null;

                asignacion.setPlantarif(new PlanTarifRADTO(codigo));

                asignacion.setFiltrarTipoLlamada(false);
                list = asigImportesRABusiness.findExportar(asignacion);
                procesarItems(list, vigencia, codigo, consumidorDatos);

                asignacion.setFiltrarTipoLlamada(true);
                list = asigImportesRABusiness.findExportar(asignacion);
                procesarItems(list, vigencia, codigo, consumidorDatos);
            }
        }
    }

    private PlanTarifRADTO validar(PlanTarifRADTO dto) throws BusinessException {

        if (dto == null || StringUtils.isBlank(dto.getCodPlantarif())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception("Faltan parámetros"));
        }

        if (dto.getIndTarificacion() != null) {
            tipo = dto.getIndTarificacion().longValue();
        }

        if (tipo == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception("Faltan parámetros"));
        }

        if (dto.getIndTarificacion() == null) {
            try {
                dto = getDao().getById(dto);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
        }
        return dto;
    }

    private void getListaCodigos(PlanTarifRADTO dto) throws BusinessException, ApiException {

        if (dto.getIndTarificacion() != null && dto.getIndTarificacion().intValue() == 3 && tipo.intValue() != 0) {
            // Venta sobre carrier
            List<CarrierRADTO> list;
            try {
                list = carrierRABusiness.findAll(null);
            } catch (RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            }
            if (list != null && !list.isEmpty()) {
                listCodigos = new String[list.size()];
                for (int x = 0, max = listCodigos.length; x < max; x++) {
                    listCodigos[x] = String.valueOf(list.get(x).getId());
                }
            }
        } else {
            listCodigos = new String[] { dto.getCodPlantarif() };
        }
    }

    private void procesarItems(List<AsigImportesRADTO> list, VigenciaImportesRADTO vigencia, String codigo,
            TriConsumer<String, AsigImportesRADTO, Date> consumidorDatos) throws BusinessException {

        if (list != null && !list.isEmpty()) {
            for (AsigImportesRADTO item : list) {
                vigencia.setCodPlanTarif(item.getPlantarif().getCodPlantarif());
                vigencia.setCodTipLlamada(item.getTipollamada().getId());
                vigencia.setCodVigencia(item.getCodVigencia());
                Date fecha = vigenciaImportesRABusiness.findExportar(vigencia);
                consumidorDatos.accept(codigo, item, fecha);
            }
        }
    }

    @Override
    public byte[] exportarPlanTarifarioToByteArray(PlanTarifRADTO dto) throws BusinessException, ApiException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter pwriter = new PrintWriter(baos);
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);
        DecimalFormat df = new DecimalFormat("#,###,##0.0000");

        procesarExportacionPlanTarifario(dto, (codigo, item, fecha) -> volcarDatos(pwriter, codigo, item, fecha, sdf, df));

        return baos.toByteArray();
    }

    private void volcarDatos(PrintWriter pwriter, String codigo, AsigImportesRADTO importe, Date vigencia, SimpleDateFormat sdf, DecimalFormat df) {
        pwriter.println(codigo + ";" //
                + importe.getTipollamada().getId() + ";" //
                + importe.getPlantarif().getCodPlantarif() + "; ;" //
                + importe.getFranHorariaAsociada().getId() + ";" //
                + importe.getFranHorariaAsociada().getName() + ";" //
                + (vigencia != null ? sdf.format(vigencia) : "") + ";" //
                + (importe.getImpFraccion() != null ? df.format(importe.getImpFraccion()) : "") + ";" //
                + (importe.getNumPorcentVenta() != null ? df.format(importe.getNumPorcentVenta()) : "") + ";" + ";" + ";" + ";" //
                + importe.getCodVigencia() + ";" //
                + importe.getCodTipImporte() + ";");
    }

    public void setCarrierRABusiness(ICarrierRABusiness carrierRABusiness) {
        this.carrierRABusiness = carrierRABusiness;
    }

    public void setAsigImportesRABusiness(IAsigImportesRABusiness asigImportesRABusiness) {
        this.asigImportesRABusiness = asigImportesRABusiness;
    }

    public void setVigenciaImportesRABusiness(IVigenciaImportesRABusiness vigenciaImportesRABusiness) {
        this.vigenciaImportesRABusiness = vigenciaImportesRABusiness;
    }
}
