package es.gossan.kernel.security.business;

import es.gossan.common.dto.security.DomainDTO;

public class GossanUserOracleDetailsManagerImpl extends GossanUserBaseDetailsManagerImpl {

    private static final long serialVersionUID = 7176100789441790306L;

    private static final String DEF_DOMAINS = "INSERT INTO DOMAINS (ID,NAME) VALUES (GSUSER_SEQ_DOMAIN.nextVal, ?)";
    private static final String INSERT_GROUP_MEMBER_SQL = "insert into group_members (id,group_id, username) values (GSUSER_SEQ_GROUP_MEMBERS.nextVal,?,?)";
    private static final String INSERT_GROUP_SQL = "insert into groups (id, group_name) values (GSUSER_SEQ_GROUP.nextVal,?)";
    private static final String GROUP_AUTHORITIES_BY_USERNAME_QUERY = "SELECT g.id, g.group_name, ga.authority FROM groups g, group_members gm, group_authorities ga WHERE gm.username = ? AND g.id = ga.group_id AND g.id = gm.group_id ";
    private static final String AUTHORITIES_BY_USERNAME_QUERY = "SELECT ua.USERNAME, ua.AUTHORITY  FROM AUTHORITIES ua WHERE ua.username = ? ";
    private static final String ORA_USERS_BY_USERNAME_QUERY = "SELECT username, password, enabled, datasource, personalname, AUTH_AZURE_ACTIVE_DIRECTORY, SYSTEM FROM users WHERE UPPER(username) = ? ";

    public GossanUserOracleDetailsManagerImpl() {
        setInsertGroupMemberSql(INSERT_GROUP_MEMBER_SQL);
        setInsertGroupSql(INSERT_GROUP_SQL);
        setGroupAuthoritiesByUsernameQuery(GROUP_AUTHORITIES_BY_USERNAME_QUERY);
        setAuthoritiesByUsernameQuery(AUTHORITIES_BY_USERNAME_QUERY);
        setUsersByUsernameQuery(ORA_USERS_BY_USERNAME_QUERY);
    }

    @Override
    public void crearDominio(final DomainDTO domain) {
        getJdbcTemplateException().update(DEF_DOMAINS, domain.getName());
    }
}
