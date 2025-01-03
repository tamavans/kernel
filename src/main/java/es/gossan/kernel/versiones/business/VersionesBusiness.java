package es.gossan.kernel.versiones.business;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;

import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.versiones.dto.VersionesDTO;
import es.gossan.kernel.versiones.mapper.VersionesMapper;

public class VersionesBusiness implements IVersionesBusiness, Serializable {

    private static final long serialVersionUID = -2784280629212981825L;
    private VersionesMapper versionesMapper;

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    @Override
    public VersionesDTO getLastVersion() throws BusinessInternalException {
        try {
            return versionesMapper.getLastVersion();
        } catch (GossanMapperException | DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        }
    }

    @Override
    public VersionesDTO getByVersion(VersionesDTO criteria) throws BusinessInternalException {
        try {
            return versionesMapper.getByVersion(criteria);
        } catch (GossanMapperException | DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        }
    }

    @Override
    public VersionesDTO getByFecDesde(VersionesDTO criteria) throws BusinessInternalException {
        try {
            return versionesMapper.getByFecDesde(criteria);
        } catch (GossanMapperException | DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        }
    }

    @Override
    public List<VersionesDTO> getAll() throws BusinessInternalException {
        try {
            return versionesMapper.getAll();
        } catch (GossanMapperException | DataAccessException daoe) {
            throw new BusinessInternalException(daoe.getMessage(), daoe);
        } catch (SQLException sqle) {
            throw new BusinessInternalException(sqle.getMessage(), sqle);
        }
    }

    public void setDao(VersionesMapper versionesMapper) {
        this.versionesMapper = versionesMapper;
    }
}
