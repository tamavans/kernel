package es.gossan.kernel.security.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.stereotype.Component;

import es.gossan.common.utils.Constantes;
import es.gossan.kernel.security.business.IGossanUserDetailsManager;
import es.gossan.kernel.security.dto.GosUserDTO;

@Component
public class AuthenticationFailureListener implements ApplicationListener<AuthenticationFailureBadCredentialsEvent> {

    private static Logger logger = LoggerFactory.getLogger(AuthenticationFailureListener.class);

    private final IGossanUserDetailsManager gossanUserBaseDetailsManagerImpl;

    @Autowired
    public AuthenticationFailureListener(IGossanUserDetailsManager gossanUserBaseDetailsManagerImpl) {
        this.gossanUserBaseDetailsManagerImpl = gossanUserBaseDetailsManagerImpl;
    }

    public void onApplicationEvent(AuthenticationFailureBadCredentialsEvent e) {
        logger.info("{}", e);

        String username = null;

        if (e.getAuthentication().getPrincipal() instanceof GosUserDTO authenticationPrincipal)
            username = authenticationPrincipal.getUsername();
        else if (e.getAuthentication().getPrincipal() instanceof String authenticationPrincipal)
            username = authenticationPrincipal;

        gossanUserBaseDetailsManagerImpl.incrementFailedAttempts(username);

        int attempts = gossanUserBaseDetailsManagerImpl.getFailedAttempts(username);

        if (attempts >= Constantes.Security.MAX_INTENTOS_LOGIN)
            gossanUserBaseDetailsManagerImpl.lockUser(username);
    }
}
