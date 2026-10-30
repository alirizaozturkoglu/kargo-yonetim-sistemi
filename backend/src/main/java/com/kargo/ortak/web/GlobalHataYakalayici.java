package com.kargo.ortak.web;

import com.kargo.ortak.istisna.HataKodu;
import com.kargo.ortak.istisna.KargoSistemiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalHataYakalayici extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalHataYakalayici.class);

    private final Clock saat;

    public GlobalHataYakalayici(Clock saat) {
        this.saat = saat;
    }

    @ExceptionHandler(KargoSistemiException.class)
    public ResponseEntity<ProblemDetail> kargoSistemiHatasi(KargoSistemiException hata) {
        return cevap(durumKodu(hata.hataKodu()), hata.hataKodu(), hata.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> kimlikDogrulamaHatasi(AuthenticationException hata) {
        return cevap(HttpStatus.UNAUTHORIZED, HataKodu.KIMLIK_DOGRULAMA_GEREKLI, "Bu işlem için giriş yapmalısınız.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> erisimHatasi(AccessDeniedException hata) {
        return cevap(HttpStatus.FORBIDDEN, HataKodu.ERISIM_REDDEDILDI, "Bu işlem için yetkiniz yok.");
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> eszamanliGuncelleme(ObjectOptimisticLockingFailureException hata) {
        return cevap(HttpStatus.CONFLICT, HataKodu.ESZAMANLI_GUNCELLEME,
                "Kayıt başka biri tarafından güncellendi. Sayfayı yenileyip tekrar deneyin.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> veriCakismasi(DataIntegrityViolationException hata) {
        LOG.warn("Veri bütünlüğü ihlali: {}", hata.getMostSpecificCause().getClass().getSimpleName());
        return cevap(HttpStatus.CONFLICT, HataKodu.VERI_CAKISMASI, "Kayıt mevcut verilerle çakışıyor.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> beklenmeyenHata(Exception hata) {
        LOG.error("Beklenmeyen hata", hata);
        return cevap(HttpStatus.INTERNAL_SERVER_ERROR, HataKodu.BEKLENMEYEN_HATA,
                "Beklenmeyen bir hata oluştu. Lütfen daha sonra tekrar deneyin.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException hata,
                                                                  HttpHeaders basliklar,
                                                                  HttpStatusCode durum,
                                                                  WebRequest istek) {
        List<AlanHatasi> alanHatalari = new ArrayList<>();
        for (FieldError alanHatasi : hata.getBindingResult().getFieldErrors()) {
            alanHatalari.add(new AlanHatasi(alanHatasi.getField(), alanHatasi.getDefaultMessage()));
        }
        hata.getBindingResult().getGlobalErrors()
                .forEach(genelHata -> alanHatalari.add(new AlanHatasi(genelHata.getObjectName(), genelHata.getDefaultMessage())));
        return dogrulamaCevabi(alanHatalari);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException hata,
                                                                            HttpHeaders basliklar,
                                                                            HttpStatusCode durum,
                                                                            WebRequest istek) {
        List<AlanHatasi> alanHatalari = new ArrayList<>();
        hata.getParameterValidationResults().forEach(sonuc -> sonuc.getResolvableErrors().forEach(hataMesaji ->
                alanHatalari.add(new AlanHatasi(sonuc.getMethodParameter().getParameterName(), hataMesaji.getDefaultMessage()))));
        return dogrulamaCevabi(alanHatalari);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception hata,
                                                             Object govde,
                                                             HttpHeaders basliklar,
                                                             HttpStatusCode durum,
                                                             WebRequest istek) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(durum, cerceveMesaji(durum));
        problem.setProperty("hataKodu", cerceveHataKodu(durum));
        problem.setProperty("zaman", Instant.now(saat));
        return ResponseEntity.status(durum).headers(basliklar).body(problem);
    }

    private ResponseEntity<Object> dogrulamaCevabi(List<AlanHatasi> alanHatalari) {
        ProblemDetail problem = problemOlustur(HttpStatus.BAD_REQUEST, HataKodu.DOGRULAMA_HATASI,
                "Gönderilen bilgilerde hata var.");
        problem.setProperty("alanHatalari", alanHatalari);
        return ResponseEntity.badRequest().body(problem);
    }

    private ResponseEntity<ProblemDetail> cevap(HttpStatus durum, HataKodu hataKodu, String mesaj) {
        return ResponseEntity.status(durum).body(problemOlustur(durum, hataKodu, mesaj));
    }

    private ProblemDetail problemOlustur(HttpStatus durum, HataKodu hataKodu, String mesaj) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(durum, mesaj);
        problem.setProperty("hataKodu", hataKodu);
        problem.setProperty("zaman", Instant.now(saat));
        return problem;
    }

    private static HttpStatus durumKodu(HataKodu hataKodu) {
        return switch (hataKodu) {
            case DOGRULAMA_HATASI, GECERSIZ_ISTEK -> HttpStatus.BAD_REQUEST;
            case KIMLIK_DOGRULAMA_GEREKLI, GIRIS_HATALI -> HttpStatus.UNAUTHORIZED;
            case ERISIM_REDDEDILDI, YETKISIZ_ISLEM -> HttpStatus.FORBIDDEN;
            case KAYNAK_BULUNAMADI -> HttpStatus.NOT_FOUND;
            case ZATEN_VAR, ESZAMANLI_GUNCELLEME, VERI_CAKISMASI -> HttpStatus.CONFLICT;
            case IS_KURALI_IHLALI, GECERSIZ_DURUM_GECISI, KAPASITE_ASILDI, ARAC_UYGUN_DEGIL ->
                    HttpStatus.UNPROCESSABLE_CONTENT;
            case COK_FAZLA_ISTEK -> HttpStatus.TOO_MANY_REQUESTS;
            case BEKLENMEYEN_HATA -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static HataKodu cerceveHataKodu(HttpStatusCode durum) {
        if (durum.value() == HttpStatus.NOT_FOUND.value()) {
            return HataKodu.KAYNAK_BULUNAMADI;
        }
        if (durum.is4xxClientError()) {
            return HataKodu.GECERSIZ_ISTEK;
        }
        return HataKodu.BEKLENMEYEN_HATA;
    }

    private static String cerceveMesaji(HttpStatusCode durum) {
        return switch (durum.value()) {
            case 404 -> "İstenen adres bulunamadı.";
            case 405 -> "Bu adres için istek yöntemi desteklenmiyor.";
            case 406, 415 -> "İstek biçimi desteklenmiyor.";
            default -> durum.is4xxClientError()
                    ? "İstek okunamadı. Gönderilen bilgileri kontrol edin."
                    : "Beklenmeyen bir hata oluştu. Lütfen daha sonra tekrar deneyin.";
        };
    }

    public record AlanHatasi(String alan, String mesaj) {
    }
}
