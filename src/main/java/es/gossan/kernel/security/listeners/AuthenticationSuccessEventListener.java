package es.gossan.kernel.security.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import es.gossan.kernel.security.business.IGossanUserDetailsManager;
import es.gossan.kernel.security.dto.GosUserDTO;

@Component
public class AuthenticationSuccessEventListener implements ApplicationListener<AuthenticationSuccessEvent> {

    private static Logger logger = LoggerFactory.getLogger(AuthenticationSuccessEventListener.class);

    private final IGossanUserDetailsManager gossanUserBaseDetailsManagerImpl;

    @Autowired
    public AuthenticationSuccessEventListener(IGossanUserDetailsManager gossanUserBaseDetailsManagerImpl) {
        this.gossanUserBaseDetailsManagerImpl = gossanUserBaseDetailsManagerImpl;
    }

    public void onApplicationEvent(AuthenticationSuccessEvent e) {
        logger.info("{}", e);

        GosUserDTO gosUser = (GosUserDTO) e.getAuthentication().getPrincipal();

        gossanUserBaseDetailsManagerImpl.resetFailedAttempts(gosUser.getUsername());
    }

}
