package com.kargo.ortak.zaman;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "denetimZamanSaglayici")
public class ZamanAyarlari {

    @Bean
    public Clock saat() {
        return Clock.systemUTC();
    }

    @Bean
    public DateTimeProvider denetimZamanSaglayici(Clock saat) {
        return () -> Optional.of(Instant.now(saat));
    }
}
