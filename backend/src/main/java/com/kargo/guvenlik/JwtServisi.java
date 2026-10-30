package com.kargo.guvenlik;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtServisi {

    private static final Logger LOG = LoggerFactory.getLogger(JwtServisi.class);
    private static final String YAYINCI = "kargo-backend";
    private static final String TOKEN_SURUMU = "tsv";
    private static final int EN_KISA_ANAHTAR_BAYT = 32;

    private final SecretKey anahtar;
    private final Duration gecerlilik;
    private final Clock saat;

    public JwtServisi(GuvenlikOzellikleri ozellikler, Clock saat) {
        this.anahtar = anahtarOlustur(ozellikler.jwt().gizliAnahtar());
        this.gecerlilik = ozellikler.jwt().gecerlilik();
        this.saat = saat;
    }

    public String tokenUret(Long personelId, int tokenSurumu) {
        Instant simdi = Instant.now(saat);
        return Jwts.builder()
                .issuer(YAYINCI)
                .subject(String.valueOf(personelId))
                .claim(TOKEN_SURUMU, tokenSurumu)
                .issuedAt(Date.from(simdi))
                .expiration(Date.from(simdi.plus(gecerlilik)))
                .signWith(anahtar, Jwts.SIG.HS256)
                .compact();
    }

    public Optional<TokenBilgisi> dogrula(String token) {
        try {
            Claims icerik = Jwts.parser()
                    .verifyWith(anahtar)
                    .requireIssuer(YAYINCI)
                    .clock(() -> Date.from(Instant.now(saat)))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Integer tokenSurumu = icerik.get(TOKEN_SURUMU, Integer.class);
            if (icerik.getSubject() == null || tokenSurumu == null) {
                return Optional.empty();
            }
            return Optional.of(new TokenBilgisi(Long.valueOf(icerik.getSubject()), tokenSurumu));
        } catch (JwtException | IllegalArgumentException hata) {
            return Optional.empty();
        }
    }

    public long gecerlilikSaniye() {
        return gecerlilik.toSeconds();
    }

    private static SecretKey anahtarOlustur(String gizliAnahtar) {
        if (gizliAnahtar == null || gizliAnahtar.isBlank()) {
            LOG.warn("KARGO_JWT_GIZLI_ANAHTAR tanımlı değil. Geçici anahtar üretildi; uygulama yeniden başlayınca oturumlar kapanır.");
            return Jwts.SIG.HS256.key().build();
        }
        byte[] baytlar;
        try {
            baytlar = Decoders.BASE64.decode(gizliAnahtar.strip());
        } catch (RuntimeException hata) {
            throw new IllegalStateException("KARGO_JWT_GIZLI_ANAHTAR geçerli bir Base64 metni olmalı.");
        }
        if (baytlar.length < EN_KISA_ANAHTAR_BAYT) {
            throw new IllegalStateException("KARGO_JWT_GIZLI_ANAHTAR en az 256 bit (32 bayt) olmalı.");
        }
        return Keys.hmacShaKeyFor(baytlar);
    }

    public record TokenBilgisi(Long personelId, int tokenSurumu) {
    }
}
