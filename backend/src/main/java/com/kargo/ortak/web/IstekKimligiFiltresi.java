package com.kargo.ortak.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class IstekKimligiFiltresi extends OncePerRequestFilter {

    public static final String BASLIK = "X-Istek-Id";
    private static final String MDC_ANAHTARI = "istekId";

    @Override
    protected void doFilterInternal(HttpServletRequest istek,
                                    HttpServletResponse cevap,
                                    FilterChain zincir) throws ServletException, IOException {
        String istekId = UUID.randomUUID().toString();
        MDC.put(MDC_ANAHTARI, istekId);
        cevap.setHeader(BASLIK, istekId);
        try {
            zincir.doFilter(istek, cevap);
        } finally {
            MDC.remove(MDC_ANAHTARI);
        }
    }
}
