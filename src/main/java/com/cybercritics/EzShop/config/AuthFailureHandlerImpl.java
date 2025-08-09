package com.cybercritics.EzShop.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.cybercritics.EzShop.model.UserDtls;
import com.cybercritics.EzShop.repository.UserRepository;
import com.cybercritics.EzShop.service.UserService;
import com.cybercritics.EzShop.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthFailureHandlerImpl extends SimpleUrlAuthenticationFailureHandler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        String email = request.getParameter("username");

        UserDtls userDtls = userRepository.findByEmail(email);

        if (userDtls != null) {

            if (Boolean.TRUE.equals(userDtls.getIsEnable())) {

                if (Boolean.TRUE.equals(userDtls.getAccountNonLocked())) {

                    Integer failedAttempts = userDtls.getFailedAttempt();
                    if (failedAttempts == null) failedAttempts = 0;

                    if (failedAttempts < AppConstant.ATTEMPT_TIME) {
                        userService.increaseFailedAttempt(userDtls);
                    } else {
                        userService.userAccountLock(userDtls);
                        exception = new LockedException("Your account is locked!! Failed attempt limit reached.");
                    }

                } else {

                    if (userService.unlockAccountTimeExpired(userDtls)) {
                        exception = new LockedException("Your account is unlocked! Please try to login again.");
                    } else {
                        exception = new LockedException("Your account is locked! Please try again later.");
                    }
                }

            } else {
                exception = new LockedException("Your account is inactive.");
            }

        } else {
            exception = new LockedException("Email or password is invalid.");
        }

        super.setDefaultFailureUrl("/signin?error");
        super.onAuthenticationFailure(request, response, exception);
    }
}
