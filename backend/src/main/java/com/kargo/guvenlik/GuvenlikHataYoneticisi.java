package com.kargo.guvenlik;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Component
public class GuvenlikHataYoneticisi implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final HandlerExceptionResolver hataCozucu;

    public GuvenlikHataYoneticisi(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver hataCozucu) {
        this.hataCozucu = hataCozucu;
    }

    @Override
    public void commence(HttpServletRequest istek, HttpServletResponse cevap, AuthenticationException hata) {
        hataCozucu.resolveException(istek, cevap, null, hata);
    }

    @Override
    public void handle(HttpServletRequest istek, HttpServletResponse cevap, AccessDeniedException hata) {
        hataCozucu.resolveException(istek, cevap, null, hata);
    }
}
