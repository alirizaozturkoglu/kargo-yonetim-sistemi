package com.kargo.ortak.web;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record SayfaCevabi<T>(List<T> icerik, int sayfa, int boyut, long toplamEleman, int toplamSayfa) {

    public static <E, T> SayfaCevabi<T> olustur(Page<E> sayfa, Function<E, T> donusturucu) {
        return new SayfaCevabi<>(
                sayfa.getContent().stream().map(donusturucu).toList(),
                sayfa.getNumber(),
                sayfa.getSize(),
                sayfa.getTotalElements(),
                sayfa.getTotalPages());
    }
}
