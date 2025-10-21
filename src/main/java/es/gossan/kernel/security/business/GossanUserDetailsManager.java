package es.gossan.kernel.security.business;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.ArgumentPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Service;

import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.dto.security.GroupDTO;
import es.gossan.common.dto.security.UserNodeData;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ConnectionProfileEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.security.dto.GosUserDTO;

@Service
public class GossanUserDetailsManager extends JdbcUserDetailsManager implements IGossanUserDetailsManager {

    private static final long serialVersionUID = 6036548228947503412L;

    /*
     * Evitamos usar el logger de la clase padre ya que usan org.apache.commons.logging.Log
     */
    private static final Logger logger_ = LoggerFactory.getLogger(GossanUserDetailsManager.class);

    private static final String DF = "DF";
    private static final String DOMAIN_ID = "DOMAIN_ID";
    private static final String NAME = "NAME";
    private static final String ID = "ID";
    private static final String AUTHORITY = "AUTHORITY";
    private static final String GROUP_NAME = "GROUP_NAME";
    private static final String SYSTEM = "SYSTEM";
    private static final String AUTH_AZURE_ACTIVE_DIRECTORY = "AUTH_AZURE_ACTIVE_DIRECTORY";
    private static final String PERSONALNAME = "PERSONALNAME";
    private static final String DATASOURCE = "DATASOURCE";
    private static final String ACCOUNT_NON_LOCKED = "ACCOUNT_NON_LOCKED";
    private static final String ENABLED = "ENABLED";
    private static final String PASSWORD = "PASSWORD";
    private static final String USERNAME = "USERNAME";
    private static final String GOSSAN_USERNAME = "GOSSAN";

    private static final String COMODIN_SQL = "%";

    private static final String FIND_FILTER_AUTH_GOSUSER_SQL = """
            SELECT U.USERNAME,
                   NULL AS GROUP_NAME,
                   A.AUTHORITY,
                   U.ENABLED,
                   U.DATASOURCE,
                   U.PERSONALNAME,
                   U.AUTH_AZURE_ACTIVE_DIRECTORY,
                   U.SYSTEM,
                   U.ACCOUNT_NON_LOCKED
              FROM USERS U
                   LEFT JOIN AUTHORITIES A ON UPPER (U.USERNAME) = UPPER (A.USERNAME)
                        """;

    private static final String FIND_FILTER_GROUP_GOSUSER_SQL = """
            SELECT U.USERNAME,
                   G.GROUP_NAME,
                   GA.AUTHORITY,
                   U.ENABLED,
                   U.DATASOURCE,
                   U.PERSONALNAME,
                   U.AUTH_AZURE_ACTIVE_DIRECTORY,
                   U.SYSTEM,
                   U.ACCOUNT_NON_LOCKED
              FROM USERS  U
                   INNER JOIN GROUP_MEMBERS GM ON UPPER (U.USERNAME) = UPPER (GM.USERNAME)
                   INNER JOIN GROUPS G ON G.ID = GM.GROUP_ID
                   LEFT JOIN GROUP_AUTHORITIES GA ON GA.GROUP_ID = GM.GROUP_ID
                        """;

    private static final String WHERE_FILTER_AUTH_GRP_GOSUSER_SQL = """
            WHERE UPPER (U.USERNAME) LIKE UPPER (?)
              AND U.DATASOURCE LIKE ?
            """;

    private static final String ADD_FILTER_ENABLE_GOSUSER_SQL = """
            AND U.ENABLED = ?
            """;

    private static final String DEF_CREATE_GOSUSER_SQL = """
            INSERT INTO USERS (USERNAME,
                               PASSWORD,
                               ENABLED,
                               DATASOURCE,
                               PERSONALNAME,
                               AUTH_AZURE_ACTIVE_DIRECTORY,
                               SYSTEM,
                               ACCOUNT_NON_LOCKED)
                 VALUES (?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?,
                         ?)
                        """;

    private static final String UPDATE_EXTENDS_USER_SQL = """
            UPDATE USERS
               SET PASSWORD = ?,
                   ENABLED = ?,
                   DATASOURCE = ?,
                   PERSONALNAME = ?,
                   AUTH_AZURE_ACTIVE_DIRECTORY = ?,
                   SYSTEM = ?,
                   ACCOUNT_NON_LOCKED = ?
             WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String FIND_ALL_AUTHORITIES = """
              SELECT DISTINCT AUTHORITY
                FROM ((SELECT DISTINCT AUTH.AUTHORITY
                         FROM AUTHORITIES AUTH)
                      UNION
                      (SELECT DISTINCT AUTH.AUTHORITY
                         FROM GROUP_AUTHORITIES AUTH))
            ORDER BY AUTHORITY
                        """;

    private static final String ADD_AUTORIZATION = """
            INSERT INTO AUTHORITIES (USERNAME, AUTHORITY)
                 VALUES (?, ?)
                        """;

    private static final String REMOVE_AUTORIZATION = """
            DELETE FROM AUTHORITIES AUTH
                  WHERE UPPER (AUTH.USERNAME) = UPPER (?)
                    AND AUTH.AUTHORITY = ?
                        """;

    private static final String UPDATE_PERSONAL_USER_USER_SQL = """
            UPDATE USERS
               SET PERSONALNAME = ?
             WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String UPDATE_DOMAINS = """
            UPDATE DOMAINS
               SET NAME = ?
             WHERE ID = ?
                        """;

    private static final String DELETE_DOMAINS = """
            DELETE FROM DOMAINS
                  WHERE ID = ?
                        """;

    private static final String SELECT_DOMAINS = """
            SELECT ID, NAME
              FROM DOMAINS
                        """;

    private static final String DEF_USERDOMAINS = """
            INSERT INTO USERS_DOMAINS (DOMAIN_ID, USERNAME, DF)
                 VALUES (?, ?, ?)
                        """;

    private static final String UPDATE_USERDOMAINS = """
            UPDATE USERS_DOMAINS
               SET DF = ?
             WHERE DOMAIN_ID = ?
               AND UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String DELETE_USERDOMAINS = """
            DELETE FROM USERS_DOMAINS
                  WHERE DOMAIN_ID = ?
                    AND UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String SELECT_USERDOMAINS = """
            SELECT DU.DOMAIN_ID,
                   DU.USERNAME,
                   DU.DF,
                   D.NAME
              FROM USERS_DOMAINS DU
                   INNER JOIN DOMAINS D ON DU.DOMAIN_ID = D.ID
             WHERE UPPER (DU.USERNAME) = UPPER (?)
                        """;

    private static final String DELETE_USERDOMAINS_USER = """
            DELETE FROM USERS_DOMAINS
                  WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String FIND_ALL_ENABLED_USERNAMES = """
            SELECT U.USERNAME,
                   U.PERSONALNAME,
                   U.DATASOURCE,
                   U.AUTH_AZURE_ACTIVE_DIRECTORY,
                   U.SYSTEM,
                   U.ACCOUNT_NON_LOCKED
              FROM USERS U
             WHERE U.ENABLED = 1
                        """;

    private static final String FIND_GROUPS_WITH_AUTH_SQL = """
              SELECT GRP.ID, GRP.GROUP_NAME, AUTH.AUTHORITY
                FROM GROUPS GRP
                     LEFT JOIN GROUP_AUTHORITIES AUTH ON GRP.ID = AUTH.GROUP_ID
            ORDER BY GRP.GROUP_NAME, AUTH.AUTHORITY
                        """;

    private static final String DEF_DEL_USER_GROUP_MEMBERS = """
            DELETE FROM GROUP_MEMBERS
                  WHERE UPPER (USERNAME) = UPPER (?)
                        """;
    private static final String DEF_DEL_USER_AUTHORITIES = """
            DELETE FROM AUTHORITIES
                  WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String INCREMENT_FAILED_ATTEMPTS = """
            UPDATE USERS
               SET FAILED_ATTEMPTS = FAILED_ATTEMPTS + 1
             WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String RESET_FAILED_ATTEMPTS = """
            UPDATE USERS
               SET FAILED_ATTEMPTS = 0
             WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String GET_FAILED_ATTEMPTS = """
            SELECT FAILED_ATTEMPTS
              FROM USERS
             WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String LOCK_USER = """
            UPDATE USERS
               SET ACCOUNT_NON_LOCKED = 0
             WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private static final String DEF_DOMAINS = """
            INSERT INTO DOMAINS (ID, NAME)
                 VALUES (GSUSER_SEQ_DOMAIN.NEXTVAL, ?)
                        """;

    private static final String INSERT_GROUP_MEMBER_SQL = """
            INSERT INTO GROUP_MEMBERS (ID, GROUP_ID, USERNAME)
                 VALUES (GSUSER_SEQ_GROUP_MEMBERS.NEXTVAL, ?, ?)
                        """;

    private static final String INSERT_GROUP_SQL = """
            INSERT INTO GROUPS (ID, GROUP_NAME)
                 VALUES (GSUSER_SEQ_GROUP.NEXTVAL, ?)
                        """;

    private static final String GROUP_AUTHORITIES_BY_USERNAME_QUERY = """
            SELECT G.ID, G.GROUP_NAME, GA.AUTHORITY
              FROM GROUPS G,
                   GROUP_MEMBERS GM,
                   GROUP_AUTHORITIES GA
             WHERE UPPER (GM.USERNAME) = UPPER (?)
               AND G.ID = GA.GROUP_ID
               AND G.ID = GM.GROUP_ID
                        """;

    private static final String AUTHORITIES_BY_USERNAME_QUERY = """
            SELECT UA.USERNAME, UA.AUTHORITY
              FROM AUTHORITIES UA
             WHERE UPPER (UA.USERNAME) = UPPER (?)
                        """;

    private static final String ORA_USERS_BY_USERNAME_QUERY = """
            SELECT USERNAME,
                   PASSWORD,
                   ENABLED,
                   DATASOURCE,
                   PERSONALNAME,
                   AUTH_AZURE_ACTIVE_DIRECTORY,
                   SYSTEM,
                   ACCOUNT_NON_LOCKED
              FROM USERS
             WHERE UPPER (USERNAME) = UPPER (?)
                        """;

    private final transient PasswordEncoder passwordEncoder;

    @Autowired
    protected GossanUserDetailsManager(//
            @Qualifier("securityDataSource") DataSource dataSource, //
            PasswordEncoder passwordEncoder //
    ) {
        super();

        setDataSource(dataSource);

        this.passwordEncoder = passwordEncoder;

        setInsertGroupMemberSql(INSERT_GROUP_MEMBER_SQL);
        setInsertGroupSql(INSERT_GROUP_SQL);
        setGroupAuthoritiesByUsernameQuery(GROUP_AUTHORITIES_BY_USERNAME_QUERY);
        setAuthoritiesByUsernameQuery(AUTHORITIES_BY_USERNAME_QUERY);
        setUsersByUsernameQuery(ORA_USERS_BY_USERNAME_QUERY);
    }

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

        addCustomAuthorities(gosUser, dbAuths);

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

                        GosUserDTO gosUser = new GosUserDTO(rs.getString(USERNAME), //
                                rs.getString(PASSWORD), //
                                rs.getBoolean(ENABLED), //
                                true, //
                                true, //
                                rs.getBoolean(ACCOUNT_NON_LOCKED), //
                                AuthorityUtils.NO_AUTHORITIES, //
                                ConnectionProfileEnum.inverse(rs.getString(DATASOURCE)), //
                                rs.getString(PERSONALNAME));

                        gosUser.setAuthAzureActiveDirectory(rs.getBoolean(AUTH_AZURE_ACTIVE_DIRECTORY));
                        gosUser.setSystemUser(rs.getBoolean(SYSTEM));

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

        addCustomAuthorities(userWithoutAuthorities, dbAuths);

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
        String query = "(" + FIND_FILTER_AUTH_GOSUSER_SQL + where + " ) UNION ( " + FIND_FILTER_GROUP_GOSUSER_SQL + where + " ) ORDER BY " + USERNAME
                + ", " + GROUP_NAME + " DESC, " + AUTHORITY;

        return getJdbcTemplateException().query(query, new ArgumentPreparedStatementSetter(params), new RowMapper<UserNodeData>() {
            @Override
            public UserNodeData mapRow(ResultSet rs, int rowNum) throws SQLException {
                return UserNodeData.builder()//
                        .name(rs.getString(USERNAME)) //
                        .groupName(rs.getString(GROUP_NAME)) //
                        .perm(rs.getString(AUTHORITY)) //
                        .enable(rs.getBoolean(ENABLED)) //
                        .access(rs.getString(DATASOURCE)) //
                        .personalName(rs.getString(PERSONALNAME)) //
                        .authAzureActiveDirectory(rs.getBoolean(AUTH_AZURE_ACTIVE_DIRECTORY)) //
                        .systemUser(rs.getBoolean(SYSTEM)) //
                        .accountNonLocked(rs.getBoolean(ACCOUNT_NON_LOCKED)).build();
            }
        });
    }

    @Override
    public List<GosUserDTO> findAllUserNames() {

        return getJdbcTemplateException().query(FIND_ALL_ENABLED_USERNAMES, new ArgumentPreparedStatementSetter(new Object[] {}),
                new RowMapper<GosUserDTO>() {
                    @Override
                    public GosUserDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                        GosUserDTO gosUser = new GosUserDTO(rs.getString(USERNAME), //
                                "", //
                                true, //
                                true, //
                                true, //
                                rs.getBoolean(ACCOUNT_NON_LOCKED), //
                                AuthorityUtils.NO_AUTHORITIES, //
                                ConnectionProfileEnum.inverse(rs.getString(DATASOURCE)), //
                                rs.getString(PERSONALNAME));

                        gosUser.setAuthAzureActiveDirectory(rs.getBoolean(AUTH_AZURE_ACTIVE_DIRECTORY));

                        return gosUser;
                    }
                });
    }

    @Override
    public void createUser(final UserDetails user) {
        if (user instanceof GosUserDTO gosUser) {
            try {
                validateUser(gosUser);

                if (userExists(gosUser.getUsername())) {
                    throw new RuleException(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE);
                } else {
                    getJdbcTemplateException().update(DEF_CREATE_GOSUSER_SQL, new PreparedStatementSetter() {
                        @Override
                        public void setValues(PreparedStatement ps) throws SQLException {
                            ps.setString(1, StringUtils.upperCase(gosUser.getUsername()));
                            ps.setString(2, passwordEncoder.encode(gosUser.getPassword()));
                            ps.setBoolean(3, gosUser.isEnabled());
                            ps.setString(4, StringUtils.upperCase(gosUser.getConnectionProfile().name()));
                            ps.setString(5, gosUser.getPersonalName());
                            ps.setBoolean(6, gosUser.isAuthAzureActiveDirectory());
                            ps.setBoolean(7, gosUser.isSystemUser());
                            ps.setBoolean(8, gosUser.isAccountNonLocked());
                        }
                    });

                    for (GrantedAuthority auth : gosUser.getAuthorities()) {
                        getJdbcTemplateException().update(DEF_INSERT_AUTHORITY_SQL, StringUtils.upperCase(gosUser.getUsername()),
                                StringUtils.upperCase(auth.getAuthority()));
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
                    ps.setString(1, passwordEncoder.encode(user.getPassword()));
                    ps.setBoolean(2, user.isEnabled());
                    ps.setString(3, StringUtils.upperCase(user.getConnectionProfile().name()));
                    ps.setString(4, user.getPersonalName());
                    ps.setBoolean(5, user.isAuthAzureActiveDirectory());
                    ps.setBoolean(6, user.isSystemUser());
                    ps.setBoolean(7, user.isAccountNonLocked());
                    ps.setString(8, user.getUsername());
                }
            });
        } catch (RuleException | ApiException e) {
            throw new DataIntegrityViolationException(e.getMessage(), e);
        }
    }

    private void validateUser(GosUserDTO user) throws RuleException, ApiException {
        if (user == null)
            throw new ApiException(ClassIdEnum.CLASS_GOSSAN_USER_DETAILS_MANAGER, GenericErrorEnum.ERROR_0001);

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

        if (!UtilsEnum.instance.validPassword(user.getPassword(), true, true, true, false, 8))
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
                dto.setId(rs.getLong(ID));
                dto.setName(rs.getString(NAME));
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
                        dto.setId(rs.getLong(DOMAIN_ID));
                        dto.setDf(rs.getInt(DF));
                        if (rs.wasNull()) {
                            dto.setDf(null);
                        }
                        dto.setName(rs.getString(NAME));
                        return dto;
                    }
                });
    }

    @Override
    public List<String> findAllAuthorization() {
        return getJdbcTemplateException().query(FIND_ALL_AUTHORITIES, new ArgumentPreparedStatementSetter(new Object[] {}), new RowMapper<String>() {
            @Override
            public String mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getString(AUTHORITY);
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
                        return new GroupDTO(rs.getLong(ID), rs.getString(GROUP_NAME), rs.getString(AUTHORITY));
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

    private JdbcTemplate getJdbcTemplateException() {
        JdbcTemplate jdbcTemplate = getJdbcTemplate();

        Objects.requireNonNull(jdbcTemplate, "jdbcTemplate");

        return jdbcTemplate;
    }

    @Override
    public void incrementFailedAttempts(String username) {
        getJdbcTemplateException().update(INCREMENT_FAILED_ATTEMPTS, username);
    }

    @Override
    public void resetFailedAttempts(String username) {
        getJdbcTemplateException().update(RESET_FAILED_ATTEMPTS, username);
    }

    @Override
    public int getFailedAttempts(String username) {
        Integer failedAttempts = getJdbcTemplateException().queryForObject(GET_FAILED_ATTEMPTS, Integer.class, username);

        if (failedAttempts == null)
            return 0;
        else
            return failedAttempts;
    }

    @Override
    public void lockUser(String username) {
        getJdbcTemplateException().update(LOCK_USER, username);
    }

    @Override
    public void crearDominio(final DomainDTO domain) {
        getJdbcTemplateException().update(DEF_DOMAINS, domain.getName());
    }

    @Override
    public boolean checkIfUserCanBeEdited(GosUserDTO a, GosUserDTO b) {
        boolean userEditedIsSystemUser = a.isSystemUser();
        boolean userEditedIsGossanUser = StringUtils.equalsIgnoreCase(a.getUsername(), GOSSAN_USERNAME);
        boolean userEditedIsSameAsSessionUser = StringUtils.equalsIgnoreCase(a.getUsername(), b.getUsername());
        boolean userEditedProfileIsSameAsSessionUserProfile = StringUtils.equalsIgnoreCase(a.getConnectionProfile().name(),
                b.getConnectionProfile().name());
        boolean userLoggedIsGossanUser = StringUtils.equalsIgnoreCase(b.getUsername(), GOSSAN_USERNAME);

        // Solo el usuario gossan puede editar usuarios de otros perfiles
        if (!userLoggedIsGossanUser && !userEditedProfileIsSameAsSessionUserProfile) {
            return false;
        }
        // Solo el usuario gossan puede editarse a sí mismo
        if (!userLoggedIsGossanUser && userEditedIsGossanUser) {
            return false;
        }
        // Solo el usuario gossan puede editar usuarios de sistema
        if (!userLoggedIsGossanUser && userEditedIsSystemUser) {
            return false;
        }
        // Solo los usuarios que no sean de sistemas pueden editarse a sí mismos excepto Gossan
        return !(!userLoggedIsGossanUser && b.isSystemUser() && userEditedIsSameAsSessionUser);
    }

    @Override
    public boolean validatePasswordForAuthenticatedUser(String rawPassword) {
        return passwordEncoder.matches(rawPassword,
                loadUserByUsername(SecurityContextHolder.getContext().getAuthentication().getName()).getPassword());
    }

    @Override
    @Deprecated(since = "3.1", forRemoval = true)
    public void updateForEncodePassword(final GosUserDTO user) {
        getJdbcTemplateException().update(UPDATE_EXTENDS_USER_SQL, new PreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, passwordEncoder.encode(user.getPassword()));
                ps.setBoolean(2, user.isEnabled());
                ps.setString(3, StringUtils.upperCase(user.getConnectionProfile().name()));
                ps.setString(4, user.getPersonalName());
                ps.setBoolean(5, user.isAuthAzureActiveDirectory());
                ps.setBoolean(6, user.isSystemUser());
                ps.setBoolean(7, user.isAccountNonLocked());
                ps.setString(8, user.getUsername());
            }
        });
    }

    @Override
    @Deprecated(since = "3.1", forRemoval = true)
    public UserDetails loadUserByUsernameForEncodePassword(String username) throws UsernameNotFoundException {
        List<UserDetails> users = loadUsersByUsername(StringUtils.upperCase(username));

        if (users.isEmpty()) {
            logger_.debug("Query returned no results for user '{}'", username);

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        return users.get(0);
    }

    protected void addCustomAuthorities(GosUserDTO gosUser, List<GrantedAuthority> authorities) {
        addCustomAuthorities(gosUser.getUsername(), authorities);

        if (gosUser.isSystemUser()) {
            authorities.add(new SimpleGrantedAuthority(getRolePrefix() + Constantes.Security.SYSTEM_USER_AUTHORITY));
        }
    }
}
