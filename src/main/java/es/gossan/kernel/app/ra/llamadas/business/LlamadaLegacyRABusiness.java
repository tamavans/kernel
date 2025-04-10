package es.gossan.kernel.app.ra.llamadas.business;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.GZIPInputStream;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.llamadas.AcumuladoRADTO;
import es.gossan.common.dto.app.ra.llamadas.DesFranHorAsocRADTO;
import es.gossan.common.dto.app.ra.llamadas.LlamadaRADTO;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

public class LlamadaLegacyRABusiness implements ILlamadaLegacyRABusiness {

    private static Logger logger = LoggerFactory.getLogger(LlamadaLegacyRABusiness.class);

    private static final String SQL_CONSULTA_LLAMADAS = """
            SELECT NUM_LLAMANTE,
                   NUM_LLAMADO,
                   FEC_INILLAMADA,
                   TIE_INILLAMADA,
                   DUR_LLAMADA,
                   DUR_LLAMADA2,
                   COD_PERIODO,
                   COD_PROVINCIAORI,
                   COD_DISTRITORI,
                   FEC_HASTALLAM,
                   COD_ABONADO,
                   COD_CLIENTE,
                   COD_TARIFA,
                   COD_PROVINCIADES,
                   COD_DISTRITODES,
                   DES_DESTINO,
                   IMP_VENTA,
                   IMP_COSTE,
                   IMP_NETO,
                   COD_CARRIER,
                   FEC_TASACION,
                   COD_TIPLLAMADA,
                   NUM_BLOQUE,
                   COD_FRANJAHORARIA,
                   IMP_TARIFA,
                   COD_NRN
              FROM RA_LLAMADA
             WHERE COD_PERIODO = ? AND COD_CLIENTE = ?
             """;

    private static final String SQL_FILTRO_ABONADO = " AND COD_ABONADO = ? ";
    private static final String SQL_ORDER_BY = " ORDER BY FEC_INILLAMADA ";

    private IAcumuladoRABusiness acumuladoRABusiness;
    private IParamGSBusiness paramGSBusiness;

    public synchronized List<LlamadaRADTO> search(LlamadaRADTO dto) throws BusinessException, RuleException, ApiException {
        List<LlamadaRADTO> list = Collections.emptyList();

        try {
            list = obtenerLlamadasDisco(dto);

            if (list == null || list.isEmpty())
                list = obtenerLlamadasBD(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return list;
    }

    private List<LlamadaRADTO> obtenerLlamadasDisco(LlamadaRADTO dto) throws BusinessException, RuleException, ApiException {
        List<LlamadaRADTO> list = null;

        if (dto != null && dto.getCodCliente() != null && dto.getCodPeriodo() != null) {

            if (dto.getCodAbonado() == null) {

                AcumuladoRADTO acumulado = new AcumuladoRADTO();
                acumulado.setCodPeriodo(dto.getCodPeriodo());
                acumulado.setCodCliente(dto.getCodCliente());

                List<AcumuladoRADTO> listAcumulado = acumuladoRABusiness.find(acumulado);

                for (AcumuladoRADTO iAcumulado : listAcumulado) {
                    List<LlamadaRADTO> listAbonado = this.obtenerLlamadasDiscoAbonado(new AbonadosCCDTO(iAcumulado.getCodAbonado()),
                            dto.getCodPeriodo());

                    if (listAbonado != null && !listAbonado.isEmpty()) {
                        if (list == null)
                            list = new ArrayList<>();

                        list.addAll(listAbonado);
                    }
                }
            } else {
                list = this.obtenerLlamadasDiscoAbonado(new AbonadosCCDTO(dto.getCodAbonado()), dto.getCodPeriodo());
            }
        }

        if (list != null && !list.isEmpty())
            Collections.sort(list,
                    (LlamadaRADTO llamada1, LlamadaRADTO llamada2) -> llamada1.getFecInillamada().compareTo(llamada2.getFecInillamada()));

        return list;
    }

    private List<LlamadaRADTO> obtenerLlamadasDiscoAbonado(AbonadosCCDTO dto, long periodo) throws BusinessException {
        List<LlamadaRADTO> list = Collections.emptyList();

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_LLAMADAS_DISCO);

        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                list = getCdr(dto, periodo, param.getValor());
            } catch (IOException | ParseException e) {
                logger.error(e.getMessage(), e);
            }
        }

        return list;
    }

    private List<LlamadaRADTO> csvToDtos(InputStream cdrFile) throws IOException, ParseException {
        List<LlamadaRADTO> list;
        String lineCdr;
        String[] splitLineCdr;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

        try (BufferedReader vBrCdr = new BufferedReader(new InputStreamReader(cdrFile))) {

            list = new ArrayList<>();

            while ((lineCdr = vBrCdr.readLine()) != null) {
                splitLineCdr = lineCdr.split(";");

                LlamadaRADTO llamada = new LlamadaRADTO();

                llamada.setNumLlamante(splitLineCdr[0]);
                llamada.setNumLlamado(splitLineCdr[1]);
                llamada.setFecInillamada(sdf.parse(splitLineCdr[2]));
                llamada.setTieInillamada(splitLineCdr[3]);
                llamada.setDurLlamada(splitLineCdr[4]);
                llamada.setCodPeriodo(Long.parseLong(splitLineCdr[5]));
                llamada.setCodProvinciaori(splitLineCdr[6].equalsIgnoreCase("null") ? null : splitLineCdr[6]);
                llamada.setCodDistritori(splitLineCdr[7].equalsIgnoreCase("null") ? null : splitLineCdr[7]);
                llamada.setFecHastallam(sdf.parse(splitLineCdr[8]));
                llamada.setCodAbonado(Long.parseLong(splitLineCdr[9]));
                llamada.setCodCliente(Long.parseLong(splitLineCdr[10]));
                llamada.setCodTarifa(splitLineCdr[11]);
                llamada.setCodProvinciades(splitLineCdr[12].equalsIgnoreCase("null") ? null : splitLineCdr[12]);
                llamada.setCodDistritodes(splitLineCdr[13].equalsIgnoreCase("null") ? null : splitLineCdr[13]);
                llamada.setDesDestino(splitLineCdr[14]);
                llamada.setImpVenta(Double.valueOf(splitLineCdr[15]));
                llamada.setImpCoste(Double.valueOf(splitLineCdr[16]));
                llamada.setImpNeto(Double.valueOf(splitLineCdr[17]));
                llamada.setCodCarrier(Long.parseLong(splitLineCdr[18]));
                llamada.setFecTasacion(sdf.parse(splitLineCdr[19]));
                llamada.setTipoLlamada(new TipLlamadaRADTO(Long.parseLong(splitLineCdr[20])));
                llamada.setNumBloque(Long.parseLong(splitLineCdr[21]));
                llamada.setFranjaHoraria(new DesFranHorAsocRADTO(Long.parseLong(splitLineCdr[22])));
                llamada.setImpTarifa(Double.valueOf(splitLineCdr[23]));
                llamada.setCodNrn(splitLineCdr[24].equalsIgnoreCase("null") ? null : splitLineCdr[24]);
                // Posición 25 txt_origen, no está en el DTO
                // Posición 26 cod_bolsa, no está en el DTO
                llamada.setDurLlamada2(Double.valueOf(splitLineCdr[27]));
                // Posición 28 num_origen, no está en el DTO

                list.add(llamada);
            }
        }
        return list;
    }

    private List<LlamadaRADTO> getCdr(AbonadosCCDTO dto, long periodo, String path) throws IOException, ParseException {
        File cdrFile = new File(path + File.separatorChar + periodo + File.separatorChar + dto.getId().toString() + ".gz");

        if (cdrFile.exists()) {
            try (InputStream in = new FileInputStream(cdrFile)) {
                return csvToDtos(new GZIPInputStream(in));
            }
        } else {
            try (InputStream in = new FileInputStream(new File(path + File.separatorChar + periodo + File.separatorChar + dto.getId().toString()))) {
                return csvToDtos(in);
            }
        }
    }

    private List<LlamadaRADTO> obtenerLlamadasBD(LlamadaRADTO dto) throws BusinessException, SQLException {
        List<LlamadaRADTO> list = Collections.emptyList();

        if (dto != null && dto.getCodCliente() != null && dto.getCodPeriodo() != null) {
            String urlConn = null;
            String driverConn = null;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_DRIVE_CONN);
            if (param != null)
                driverConn = param.getValor();
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LEGACY_URL_CONN);
            if (param != null)
                urlConn = param.getValor();

            if (!StringUtils.isBlank(urlConn) && !StringUtils.isBlank(driverConn)) {

                try (Connection conn = getConnection(driverConn, urlConn)) {

                    if (conn != null) {
                        list = new ArrayList<>();
                        LlamadaRADTO item = null;

                        try (PreparedStatement ps = conn.prepareStatement(
                                SQL_CONSULTA_LLAMADAS + (dto.getCodAbonado() == null ? SQL_ORDER_BY : SQL_FILTRO_ABONADO + SQL_ORDER_BY))) {
                            ps.setLong(1, dto.getCodPeriodo());
                            ps.setLong(2, dto.getCodCliente());
                            if (dto.getCodAbonado() != null)
                                ps.setLong(3, dto.getCodAbonado());

                            try (ResultSet rs = ps.executeQuery()) {
                                while (rs.next()) {
                                    item = new LlamadaRADTO();

                                    item.setNumLlamante(rs.getString("NUM_LLAMANTE"));
                                    item.setNumLlamado(rs.getString("NUM_LLAMADO"));

                                    item.setFecInillamada(rs.getDate("FEC_INILLAMADA"));
                                    item.setTieInillamada(rs.getString("TIE_INILLAMADA"));
                                    item.setDurLlamada(rs.getString("DUR_LLAMADA"));
                                    item.setDurLlamada2(rs.getDouble("DUR_LLAMADA2"));
                                    if (rs.wasNull()) {
                                        item.setDurLlamada2(null);
                                    }
                                    item.setCodPeriodo(rs.getLong("COD_PERIODO"));
                                    if (rs.wasNull()) {
                                        item.setCodPeriodo(null);
                                    }
                                    item.setCodProvinciaori(rs.getString("COD_PROVINCIAORI"));
                                    item.setCodDistritori(rs.getString("COD_DISTRITORI"));
                                    item.setFecHastallam(rs.getDate("FEC_HASTALLAM"));
                                    item.setCodAbonado(rs.getLong("COD_ABONADO"));
                                    if (rs.wasNull()) {
                                        item.setCodAbonado(null);
                                    }
                                    item.setCodCliente(rs.getLong("COD_CLIENTE"));
                                    if (rs.wasNull()) {
                                        item.setCodCliente(null);
                                    }
                                    item.setCodTarifa(rs.getString("COD_TARIFA"));
                                    item.setCodProvinciades(rs.getString("COD_PROVINCIADES"));
                                    item.setCodDistritodes(rs.getString("COD_DISTRITODES"));
                                    item.setDesDestino(rs.getString("DES_DESTINO"));
                                    item.setImpVenta(rs.getDouble("IMP_VENTA"));
                                    if (rs.wasNull()) {
                                        item.setImpVenta(null);
                                    }
                                    item.setImpCoste(rs.getDouble("IMP_COSTE"));
                                    if (rs.wasNull()) {
                                        item.setImpCoste(null);
                                    }
                                    item.setImpNeto(rs.getDouble("IMP_NETO"));
                                    if (rs.wasNull()) {
                                        item.setImpNeto(null);
                                    }
                                    item.setCodCarrier(rs.getLong("COD_CARRIER"));
                                    if (rs.wasNull()) {
                                        item.setCodCarrier(null);
                                    }
                                    item.setFecTasacion(rs.getDate("FEC_TASACION"));
                                    item.setTipoLlamada(new TipLlamadaRADTO(rs.getLong("COD_TIPLLAMADA")));
                                    item.setNumBloque(rs.getLong("NUM_BLOQUE"));
                                    if (rs.wasNull()) {
                                        item.setNumBloque(null);
                                    }
                                    item.setFranjaHoraria(new DesFranHorAsocRADTO());
                                    item.getFranjaHoraria().setId(rs.getLong("COD_FRANJAHORARIA"));
                                    item.setImpTarifa(rs.getDouble("IMP_TARIFA"));
                                    if (rs.wasNull()) {
                                        item.setImpTarifa(null);
                                    }
                                    item.setCodNrn(rs.getString("COD_NRN"));
                                    list.add(item);
                                }
                            }
                        }
                    }
                }
            }
        }

        return list;
    }

    private Connection getConnection(String driverConn, String urlConn) {
        Connection conn = null;
        try {
            DriverManager.registerDriver((java.sql.Driver) Class.forName(driverConn).getDeclaredConstructor().newInstance());
            conn = DriverManager.getConnection(urlConn);
            conn.setAutoCommit(false);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }

        return conn;
    }

    public void setAcumuladoRABusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        this.acumuladoRABusiness = acumuladoRABusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }
}
