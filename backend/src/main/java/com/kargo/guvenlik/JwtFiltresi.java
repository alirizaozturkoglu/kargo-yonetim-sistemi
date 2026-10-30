package com.kargo.guvenlik;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtFiltresi extends OncePerRequestFilter {

    private static final String BEARER_ONEKI = "Bearer ";
    private static final int EN_UZUN_TOKEN = 2048;

    private final JwtServisi jwtServisi;
    private final OturumDogrulayici oturumDogrulayici;

    public JwtFiltresi(JwtServisi jwtServisi, OturumDogrulayici oturumDogrulayici) {
        this.jwtServisi = jwtServisi;
        this.oturumDogrulayici = oturumDogrulayici;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest istek,
                                    HttpServletResponse cevap,
                                    FilterChain zincir) throws ServletException, IOException {
        String baslik = istek.getHeader(HttpHeaders.AUTHORIZATION);
        if (baslik != null && baslik.startsWith(BEARER_ONEKI) && baslik.length() <= EN_UZUN_TOKEN) {
            String token = baslik.substring(BEARER_ONEKI.length()).strip();
            jwtServisi.dogrula(token)
                    .flatMap(bilgi -> oturumDogrulayici.oturumuDogrula(bilgi.personelId(), bilgi.tokenSurumu()))
                    .ifPresent(this::oturumuBaslat);
        }
        zincir.doFilter(istek, cevap);
    }

    private void oturumuBaslat(OturumdakiPersonel personel) {
        UsernamePasswordAuthenticationToken kimlik =
                UsernamePasswordAuthenticationToken.authenticated(personel, null, personel.yetkiListesi());
        SecurityContext baglam = SecurityContextHolder.createEmptyContext();
        baglam.setAuthentication(kimlik);
        SecurityContextHolder.setContext(baglam);
    }
}
