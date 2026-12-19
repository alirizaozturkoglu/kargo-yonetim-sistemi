package com.kargo.guvenlik;

import com.kargo.ortak.istisna.CokFazlaIstekException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.util.UriUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class IstekHizSiniri extends OncePerRequestFilter {

    private static final Duration PENCERE = Duration.ofMinutes(1);
    private static final int TEMIZLIK_ESIGI = 10_000;

    private final Map<String, Integer> yolSinirlari;
    private final Clock saat;
    private final HandlerExceptionResolver hataCozucu;
    private final Map<String, Pencere> pencereler = new ConcurrentHashMap<>();

    public IstekHizSiniri(Map<String, Integer> yolSinirlari, Clock saat, HandlerExceptionResolver hataCozucu) {
        this.yolSinirlari = Map.copyOf(yolSinirlari);
        this.saat = saat;
        this.hataCozucu = hataCozucu;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest istek) {
        return sinirliYol(istek).isEmpty();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest istek,
                                    HttpServletResponse cevap,
                                    FilterChain zincir) throws ServletException, IOException {
        String yol = sinirliYol(istek).orElseThrow();
        Instant simdi = Instant.now(saat);
        if (pencereler.size() > TEMIZLIK_ESIGI) {
            pencereler.entrySet().removeIf(kayit -> kayit.getValue().bittiMi(simdi));
        }
        Pencere pencere = pencereler.compute(yol + "|" + istek.getRemoteAddr(), (anahtar, mevcut) ->
                mevcut == null || mevcut.bittiMi(simdi) ? new Pencere(simdi.plus(PENCERE), 1) : mevcut.artir());
        if (pencere.sayi() > yolSinirlari.get(yol)) {
            cevap.setHeader("Retry-After", String.valueOf(PENCERE.toSeconds()));
            hataCozucu.resolveException(istek, cevap, null, new CokFazlaIstekException());
            return;
        }
        zincir.doFilter(istek, cevap);
    }

    private Optional<String> sinirliYol(HttpServletRequest istek) {
        String istekYolu = UriUtils.decode(istek.getRequestURI(), StandardCharsets.UTF_8);
        return yolSinirlari.keySet().stream().filter(istekYolu::startsWith).findFirst();
    }

    private record Pencere(Instant bitis, int sayi) {

        boolean bittiMi(Instant simdi) {
            return !simdi.isBefore(bitis);
        }

        Pencere artir() {
            return new Pencere(bitis, sayi + 1);
        }
    }
}
