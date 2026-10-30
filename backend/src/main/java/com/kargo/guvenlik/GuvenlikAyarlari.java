package com.kargo.guvenlik;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.web.servlet.HandlerExceptionResolver;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class GuvenlikAyarlari {

    private static final int BCRYPT_GUCU = 12;

    @Bean
    public SecurityFilterChain guvenlikZinciri(HttpSecurity yapilandirma,
                                               JwtServisi jwtServisi,
                                               OturumDogrulayici oturumDogrulayici,
                                               GuvenlikHataYoneticisi hataYoneticisi,
                                               CorsConfigurationSource corsAyarKaynagi,
                                               GuvenlikOzellikleri ozellikler,
                                               Clock saat,
                                               @Qualifier("handlerExceptionResolver") HandlerExceptionResolver hataCozucu)
            throws Exception {
        IstekHizSiniri hizSiniri = new IstekHizSiniri(Map.of(
                "/api/auth/giris", ozellikler.guvenlik().dakikalikGirisSiniri(),
                "/api/takip/", ozellikler.takip().dakikalikSorguSiniri()), saat, hataCozucu);
        return yapilandirma
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsAyarKaynagi))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .anonymous(Customizer.withDefaults())
                .sessionManagement(oturum -> oturum.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(basliklar -> basliklar
                        .contentTypeOptions(Customizer.withDefaults())
                        .frameOptions(cerceve -> cerceve.deny())
                        .referrerPolicy(politika -> politika.policy(ReferrerPolicy.NO_REFERRER)))
                .authorizeHttpRequests(yetki -> yetki
                        .requestMatchers(HttpMethod.POST, "/api/auth/giris").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/takip/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(hata -> hata
                        .authenticationEntryPoint(hataYoneticisi)
                        .accessDeniedHandler(hataYoneticisi))
                .addFilterBefore(hizSiniri, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(new JwtFiltresi(jwtServisi, oturumDogrulayici), IstekHizSiniri.class)
                .build();
    }

    @Bean
    public PasswordEncoder sifreKodlayici() {
        return new BCryptPasswordEncoder(BCRYPT_GUCU);
    }

    @Bean
    public CorsConfigurationSource corsAyarKaynagi(GuvenlikOzellikleri ozellikler) {
        CorsConfiguration ayar = new CorsConfiguration();
        ayar.setAllowedOrigins(ozellikler.cors().izinliAdresler());
        ayar.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        ayar.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        ayar.setExposedHeaders(List.of("Location"));
        ayar.setAllowCredentials(false);
        ayar.setMaxAge(Duration.ofHours(1));
        UrlBasedCorsConfigurationSource kaynak = new UrlBasedCorsConfigurationSource();
        kaynak.registerCorsConfiguration("/api/**", ayar);
        return kaynak;
    }
}
