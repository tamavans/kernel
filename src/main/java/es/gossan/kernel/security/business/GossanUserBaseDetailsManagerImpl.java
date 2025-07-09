package es.gossan.kernel.security.business;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.ArgumentPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.common.utils.security.DigestUtilsEnum;
import es.gossan.common.utils.security.DigestUtilsEnum.AlgorithmDigest;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;

abstract class GossanUserBaseDetailsManagerImpl extends JdbcUserDetailsManager implements GossanUserDetailsManager {

    private static final long serialVersionUID = 6036548228947503412L;

    private static final String COMODIN_SQL = "%";

    private static final String FIND_FILTER_AUTH_GOSUSER_SQL = "SELECT u.USERNAME, null as GROUP_NAME, a.AUTHORITY, u.ENABLED, u.DATASOURCE, u.personalname, u.AUTH_AZURE_ACTIVE_DIRECTORY, u.SYSTEM FROM users u LEFT JOIN  authorities a ON (u.USERNAME = a.USERNAME) ";
    private static final String FIND_FILTER_GROUP_GOSUSER_SQL = "SELECT u.USERNAME, g.GROUP_NAME, ga.AUTHORITY, u.ENABLED, u.DATASOURCE, u.personalname, u.AUTH_AZURE_ACTIVE_DIRECTORY, u.SYSTEM FROM users u INNER JOIN  GROUP_MEMBERS gm ON (u.USERNAME = gm.USERNAME) INNER JOIN GROUPS g ON (g.ID = gm.GROUP_ID) LEFT JOIN GROUP_AUTHORITIES ga ON (ga.GROUP_ID = gm.GROUP_ID) ";
    private static final String WHERE_FILTER_AUTH_GRP_GOSUSER_SQL = " WHERE  u.USERNAME like ? and u.DATASOURCE like ? ";
    private static final String ADD_FILTER_ENABLE_GOSUSER_SQL = "and u.ENABLED = ? ";

    private static final String DEF_CREATE_GOSUSER_SQL = "insert into users (username, password, enabled, datasource, personalname, AUTH_AZURE_ACTIVE_DIRECTORY, SYSTEM) values (?,?,?,?,?,?,?)";
    private static final String UPDATE_EXTENDS_USER_SQL = "update users set password =?, enabled = ?, datasource = ?, personalname = ?, AUTH_AZURE_ACTIVE_DIRECTORY = ?, SYSTEM = ? where username = ?";

    private static final String FIND_ALL_AUTHORITIES = "SELECT DISTINCT AUTHORITY FROM (( SELECT DISTINCT auth.AUTHORITY FROM AUTHORITIES auth ) UNION ( SELECT DISTINCT auth.AUTHORITY FROM GROUP_AUTHORITIES auth )) ORDER BY AUTHORITY";
    private static final String ADD_AUTORIZATION = "INSERT INTO AUTHORITIES (USERNAME,AUTHORITY) VALUES (?,?)";
    private static final String REMOVE_AUTORIZATION = "DELETE FROM AUTHORITIES auth where auth.USERNAME = ? and auth.AUTHORITY = ? ";
    private static final String UPDATE_PERSONAL_USER_USER_SQL = "update users set personalname = ? where username = ?";

    private static final String UPDATE_DOMAINS = "UPDATE DOMAINS SET NAME = ? WHERE ID = ?";
    private static final String DELETE_DOMAINS = "DELETE FROM DOMAINS WHERE ID = ? ";
    private static final String SELECT_DOMAINS = "SELECT ID, NAME FROM DOMAINS ";
    private static final String DEF_USERDOMAINS = "INSERT INTO USERS_DOMAINS (DOMAIN_ID,USERNAME,DF) VALUES (?,?,?)";
    private static final String UPDATE_USERDOMAINS = "UPDATE USERS_DOMAINS SET DF= ? WHERE DOMAIN_ID = ? AND USERNAME = ? ";
    private static final String DELETE_USERDOMAINS = "DELETE FROM USERS_DOMAINS WHERE DOMAIN_ID = ? AND USERNAME = ? ";
    private static final String SELECT_USERDOMAINS = "SELECT DU.DOMAIN_ID,DU.USERNAME,DU.DF, D.NAME FROM USERS_DOMAINS DU INNER JOIN DOMAINS D ON (DU.DOMAIN_ID = D.ID) WHERE DU.USERNAME = ? ";
    private static final String DELETE_USERDOMAINS_USER = "DELETE FROM USERS_DOMAINS WHERE USERNAME = ? ";

    // Obtiene a todos los usuarios activos del sistema
    private static final String FIND_ALL_ENABLED_USERNAMES = "SELECT u.USERNAME, u.PERSONALNAME, u.DATASOURCE, u.AUTH_AZURE_ACTIVE_DIRECTORY, u.SYSTEM FROM users u WHERE u.ENABLED = 1";

    private static final String FIND_GROUPS_WITH_AUTH_SQL = "SELECT grp.ID, grp.GROUP_NAME, auth.AUTHORITY FROM GROUPS grp LEFT JOIN GROUP_AUTHORITIES auth ON (grp.ID = auth.GROUP_ID) ORDER BY grp.GROUP_NAME, auth.AUTHORITY";
    private static final String DEF_DEL_USER_GROUP_MEMBERS = "delete from GROUP_MEMBERS  where USERNAME = ?";
    private static final String DEF_DEL_USER_AUTHORITIES = "delete from AUTHORITIES  where username = ? ";

    /*
     * Evitamos usar el logger de la clase padre ya que usan org.apache.commons.logging.Log
     */
    private static final Logger logger_ = LoggerFactory.getLogger(GossanUserBaseDetailsManagerImpl.class);

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserDetails> users = loadUsersByUsername(StringUtils.upperCase(username));

        if (users.isEmpty()) {
            logger_.debug("Query returned no results for user '{}'", username);

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        GosUserDTO gosUser = (GosUserDTO) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<>();

        dbAuthsSet.addAll(loadUserAuthorities(gosUser.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(gosUser.getUsername()));

        List<GrantedAuthority> dbAuths = new ArrayList<>(dbAuthsSet);

        addCustomAuthorities(gosUser.getUsername(), dbAuths);

        if (dbAuths.isEmpty()) {
            logger_.debug("User '{}' has no authorities and will be treated as 'not found'", username);

            throw new UsernameNotFoundException(
                    messages.getMessage("JdbcDaoImpl.noAuthority", new Object[] { username }, "User {0} has no GrantedAuthority"));
        }

        String passWord = gosUser.getPassword();

        // Si la autenticación es a través de AAD, utilizamos la contraseña fake para evitar el acceso por la autenticación estándar y poder
        // realizar la autenticación desde el AAD
        if (gosUser.isAuthAzureActiveDirectory()) {
            passWord = Constantes.AzureActiveDirectory.PASS_FAKE;
        }

        GosUserDTO g = new GosUserDTO(gosUser.getUsername(), //
                passWord, //
                gosUser.isEnabled(), //
                gosUser.isAccountNonExpired(), //
                gosUser.isCredentialsNonExpired(), //
                gosUser.isAccountNonLocked(), //
                dbAuths, //
                gosUser.getConnectionProfile(), //
                gosUser.getPersonalName());

        g.setAuthAzureActiveDirectory(gosUser.isAuthAzureActiveDirectory());
        g.setDigestPasswd(DigestUtilsEnum.instance.getStringMessageDigest(passWord, AlgorithmDigest.SHA1));

        try {
            g.setDominios(this.dominiosDeUsuario(g));
        } catch (Exception ex) {
            logger_.error(ex.getMessage(), ex);

            g = new GosUserDTO(gosUser.getUsername(), //
                    passWord, //
                    false, //
                    false, //
                    false, //
                    gosUser.isAccountNonLocked(), //
                    AuthorityUtils.NO_AUTHORITIES, gosUser.getConnectionProfile(), //
                    gosUser.getPersonalName());
        }

        return g;
    }

    @Override
    protected List<UserDetails> loadUsersByUsername(String username) {
        return getJdbcTemplateException().query(super.getUsersByUsernameQuery(), new ArgumentPreparedStatementSetter(new String[] { username }),
                new RowMapper<UserDetails>() {
                    @Override
                    public UserDetails mapRow(ResultSet rs, int rowNum) throws SQLException {

                        GosUserDTO gosUser = new GosUserDTO(rs.getString("USERNAME"), //
                                rs.getString("PASSWORD"), //
                                rs.getBoolean("ENABLED"), //
                                true, //
                                true, //
                                true, AuthorityUtils.NO_AUTHORITIES, //
                                ConnectionProfileEnum.inverse(rs.getString("DATASOURCE")), //
                                rs.getString("PERSONALNAME"));

                        gosUser.setAuthAzureActiveDirectory(rs.getBoolean("AUTH_AZURE_ACTIVE_DIRECTORY"));
                        gosUser.setSystemUser(rs.getBoolean("SYSTEM"));

                        return gosUser;
                    }
                });
    }

    @Override
    public GosUserDTO findUserByUserName(String username) {
        List<UserDetails> users = loadUsersByUsername(username);
        GosUserDTO userWithoutAuthorities = null;

        if (users.isEmpty()) {
            logger_.debug("Query returned no results for user '{}'", username);

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        userWithoutAuthorities = (GosUserDTO) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<>();

        dbAuthsSet.addAll(loadUserAuthorities(userWithoutAuthorities.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(userWithoutAuthorities.getUsername()));
        List<GrantedAuthority> dbAuths = new ArrayList<>(dbAuthsSet);

        GosUserDTO gosUser = new GosUserDTO(userWithoutAuthorities.getUsername(), //
                userWithoutAuthorities.getPassword(), //
                userWithoutAuthorities.isEnabled(), //
                userWithoutAuthorities.isAccountNonExpired(), //
                userWithoutAuthorities.isCredentialsNonExpired(), //
                userWithoutAuthorities.isAccountNonLocked(), //
                dbAuths, //
                userWithoutAuthorities.getConnectionProfile(), //
                userWithoutAuthorities.getPersonalName());

        gosUser.setAuthAzureActiveDirectory(userWithoutAuthorities.isAuthAzureActiveDirectory());
        gosUser.setSystemUser(userWithoutAuthorities.isSystemUser());

        return gosUser;
    }

    @Override
    public List<UserNodeData> findUser(UserNodeData filtro) {

        // Nota: hay que doblar los parmámetros al usar un unión con las mismas entradas. Por tanto como tenemos dos filtros para el caso de no
        // informar el valor activo introducimos 4 valores uno por cada ? y en el otro caso 6.
        String paramName = StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL;
        String paramAccess = StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL
                : COMODIN_SQL + StringUtils.upperCase(filtro.getAccess()) + COMODIN_SQL;
        Object[] params = filtro.getEnable() == null //
                ? new Object[] { paramName, paramAccess, paramName, paramAccess } //
                : new Object[] { paramName, paramAccess, filtro.getEnable(), paramName, paramAccess, filtro.getEnable() };

        logger_.debug("Filtro Enabled: {}", filtro.getEnable());
        if (logger_.isDebugEnabled()) {
            StringBuilder values = new StringBuilder();
            for (int i = 0; i < params.length; i++) {
                values.append(String.valueOf(params[i]));
            }
            logger_.debug("Filtros:  [{}]", values.substring(0, values.length() - 2));
        }

        // Ha sido necesario usar un unición para devolver en una única consulta todos las autorizaciones del usuario.
        String where = filtro.getEnable() == null ? WHERE_FILTER_AUTH_GRP_GOSUSER_SQL
                : WHERE_FILTER_AUTH_GRP_GOSUSER_SQL + ADD_FILTER_ENABLE_GOSUSER_SQL;
        String query = "(" + FIND_FILTER_AUTH_GOSUSER_SQL + where + " ) UNION ( " + FIND_FILTER_GROUP_GOSUSER_SQL + where
                + " ) ORDER BY USERNAME, GROUP_NAME desc, AUTHORITY";

        return getJdbcTemplateException().query(query, new ArgumentPreparedStatementSetter(params), new RowMapper<UserNodeData>() {
            @Override
            public UserNodeData mapRow(ResultSet rs, int rowNum) throws SQLException {
                return new UserNodeData(StringUtils.upperCase(rs.getString(1)), //
                        StringUtils.upperCase(rs.getString(2)), //
                        StringUtils.upperCase(rs.getString(3)), //
                        rs.getBoolean(4), //
                        StringUtils.upperCase(rs.getString(5)), //
                        rs.getString(6), //
                        rs.getBoolean(7), //
                        rs.getBoolean(8));
            }
        });
    }

    @Override
    public List<GosUserDTO> findAllUserNames() {

        return getJdbcTemplateException().query(FIND_ALL_ENABLED_USERNAMES, new ArgumentPreparedStatementSetter(new Object[] {}),
                new RowMapper<GosUserDTO>() {
                    @Override
                    public GosUserDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                        GosUserDTO gosUser = new GosUserDTO(rs.getString(1), //
                                "", //
                                true, //
                                true, //
                                true, //
                                true, //
                                AuthorityUtils.NO_AUTHORITIES, //
                                ConnectionProfileEnum.inverse(rs.getString(3)), //
                                rs.getString(2));

                        gosUser.setAuthAzureActiveDirectory(rs.getBoolean(4));

                        return gosUser;
                    }
                });
    }

    @Override
    public void createUser(final UserDetails user) {
        if (user instanceof GosUserDTO gosUser) {
            try {
                validateUser((GosUserDTO) user);

                if (userExists(user.getUsername())) {
                    throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_USER_EXIST);
                } else {
                    getJdbcTemplateException().update(DEF_CREATE_GOSUSER_SQL, new PreparedStatementSetter() {
                        @Override
                        public void setValues(PreparedStatement ps) throws SQLException {
                            ps.setString(1, StringUtils.upperCase(gosUser.getUsername()));
                            ps.setString(2, gosUser.getPassword());
                            ps.setBoolean(3, gosUser.isEnabled());
                            ps.setString(4, StringUtils.upperCase(gosUser.getConnectionProfile().name()));
                            ps.setString(5, gosUser.getPersonalName());
                            ps.setBoolean(6, gosUser.isAuthAzureActiveDirectory());
                            ps.setBoolean(7, gosUser.isSystemUser());
                        }
                    });

                    for (GrantedAuthority auth : user.getAuthorities()) {
                        getJdbcTemplateException().update(DEF_INSERT_AUTHORITY_SQL, user.getUsername(), StringUtils.upperCase(auth.getAuthority()));
                    }
                }
            } catch (RuleException | ApiException e) {
                throw new DataIntegrityViolationException(e.getMessage(), e);
            }
        } else {
            super.createUser(user);
        }
    }

    @Override
    public void updateExtendsUser(final GosUserDTO user) {
        try {
            validateUser(user);

            getJdbcTemplateException().update(UPDATE_EXTENDS_USER_SQL, new PreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement ps) throws SQLException {
                    ps.setString(1, user.getPassword());
                    ps.setBoolean(2, user.isEnabled());
                    ps.setString(3, StringUtils.upperCase(user.getConnectionProfile().name()));
                    ps.setString(4, user.getPersonalName());
                    ps.setBoolean(5, user.isAuthAzureActiveDirectory());
                    ps.setBoolean(6, user.isSystemUser());
                    ps.setString(7, user.getUsername());
                }
            });
        } catch (RuleException | ApiException e) {
            throw new DataIntegrityViolationException(e.getMessage(), e);
        }
    }

    private void validateUser(GosUserDTO user) throws RuleException, ApiException {
        if (user == null)
            throw new ApiException(ClassIdEnum.CLASS_0013, GenericErrorEnum.ERROR_0001);

        if (StringUtils.isBlank(user.getUsername()))
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_NAME);

        if (!user.getUsername().matches("[\\w\\.@-]+"))
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_NAME_REGEX);

        if (user.getUsername().length() < 4)
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_NAME_LENGTH_MIN);

        if (user.getUsername().length() > 50)
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_NAME_LENGTH_MAX);

        if (StringUtils.isBlank(user.getPassword()))
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_PASS);

        if (!checkPasswordWithRegex(user.getPassword()))
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_PASS_REGEX);

        if (user.getPassword().length() > 50)
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_PASS_LENGTH_MAX);

        if (StringUtils.isBlank(user.getPersonalName()))
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_PERSONAL_NAME);

        if (user.getPersonalName().length() > 80)
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_VAL_PERSONAL_NAME_LENGTH_MAX);

        if (user.getConnectionProfile() == null)
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_SESSION_PROFILE);

        if (user.getConnectionProfile().equals(ConnectionProfileEnum.NOT_DEFINED))
            throw new RuleException(FinalKeyPropertiesEnum.CREATE_USER_SESSION_PROFILE_NOT_DEFINED);
    }

    private static boolean checkPasswordWithRegex(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
    }

    @Override
    public void actualizarDominio(final DomainDTO domain) {
        getJdbcTemplateException().update(UPDATE_DOMAINS, domain.getName(), domain.getId());
    }

    @Override
    public void eliminarDomino(final DomainDTO d) {
        getJdbcTemplateException().update(DELETE_DOMAINS, d.getId());
    }

    @Override
    public List<DomainDTO> obtenerDominios() {
        return getJdbcTemplateException().query(SELECT_DOMAINS, new RowMapper<DomainDTO>() {
            @Override
            public DomainDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                DomainDTO dto = new DomainDTO();
                dto.setId(rs.getLong("ID"));
                dto.setName(rs.getString("NAME"));
                return dto;
            }
        });
    }

    @Override
    public void anadirDominios(final GosUserDTO usuario) {
        if (usuario != null && usuario.getDominios() != null && !usuario.getDominios().isEmpty()) {
            for (DomainDTO d : usuario.getDominios()) {
                getJdbcTemplateException().update(DEF_USERDOMAINS, d.getId(), usuario.getUsername(),
                        (d.getDf() != null && d.getDf().intValue() == 1) ? 1 : 0);
            }
        }
    }

    @Override
    public void marcarDominioPorDefecto(final DomainDTO d, final GosUserDTO usuario) {
        getJdbcTemplateException().update(UPDATE_USERDOMAINS, (d.getDf() != null && d.getDf().intValue() == 1) ? 1 : 0, d.getId(),
                usuario.getUsername());
    }

    @Override
    public void eliminarDominoUsuario(final DomainDTO d, final GosUserDTO usuario) {
        getJdbcTemplateException().update(DELETE_USERDOMAINS, d.getId(), usuario.getUsername());
    }

    @Override
    public List<DomainDTO> dominiosDeUsuario(GosUserDTO user) {
        return getJdbcTemplateException().query(SELECT_USERDOMAINS, new ArgumentPreparedStatementSetter(new Object[] { user.getUsername() }),
                new RowMapper<DomainDTO>() {
                    @Override
                    public DomainDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                        DomainDTO dto = new DomainDTO();
                        dto.setId(rs.getLong("DOMAIN_ID"));
                        dto.setDf(rs.getInt("DF"));
                        if (rs.wasNull()) {
                            dto.setDf(null);
                        }
                        dto.setName(rs.getString("NAME"));
                        return dto;
                    }
                });
    }

    @Override
    public List<String> findAllAuthorization() {
        return getJdbcTemplateException().query(FIND_ALL_AUTHORITIES, new ArgumentPreparedStatementSetter(new Object[] {}), new RowMapper<String>() {
            @Override
            public String mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getString(1);
            }
        });
    }

    @Override
    public void addAutorization(String username, String authority) {
        getJdbcTemplateException().update(ADD_AUTORIZATION, username, authority);
    }

    @Override
    public void removeUserFromAutorization(String username, String authority) {
        getJdbcTemplateException().update(REMOVE_AUTORIZATION, username, authority);
    }

    @Override
    public void updatePersonalNameFormUser(String username, String name) {
        getJdbcTemplateException().update(UPDATE_PERSONAL_USER_USER_SQL, name, username);
    }

    @Override
    public List<GroupDTO> findAllGroupsWithAuthorization() {
        return getJdbcTemplateException().query(FIND_GROUPS_WITH_AUTH_SQL, new ArgumentPreparedStatementSetter(new Object[] {}),
                new RowMapper<GroupDTO>() {
                    @Override
                    public GroupDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                        return new GroupDTO(rs.getLong(1), StringUtils.upperCase(rs.getString(2)), StringUtils.upperCase(rs.getString(3)));
                    }
                });
    }

    @Override
    public void deleteUser(String username) {
        getJdbcTemplateException().update(DEF_DEL_USER_GROUP_MEMBERS, username);
        getJdbcTemplateException().update(DEF_DEL_USER_AUTHORITIES, username);
        getJdbcTemplateException().update(DELETE_USERDOMAINS_USER, username);
        super.deleteUser(username);
    }

    protected JdbcTemplate getJdbcTemplateException() {
        JdbcTemplate jdbcTemplate = getJdbcTemplate();

        Objects.requireNonNull(jdbcTemplate, "jdbcTemplate");

        return jdbcTemplate;
    }
}
