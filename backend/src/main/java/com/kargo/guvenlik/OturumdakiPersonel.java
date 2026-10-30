package com.kargo.guvenlik;

import com.kargo.personel.model.Rol;
import com.kargo.personel.model.Yetki;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record OturumdakiPersonel(
        Long id,
        String kullaniciAdi,
        Rol rol,
        Long subeId,
        Set<Yetki> yetkiler
) {

    public OturumdakiPersonel {
        yetkiler = Set.copyOf(yetkiler);
    }

    public boolean yetkisiVarMi(Yetki yetki) {
        return yetkiler.contains(yetki);
    }

    public List<GrantedAuthority> yetkiListesi() {
        List<GrantedAuthority> liste = new ArrayList<>();
        liste.add(new SimpleGrantedAuthority("ROLE_" + rol.name()));
        yetkiler.forEach(yetki -> liste.add(new SimpleGrantedAuthority(yetki.name())));
        return liste;
    }
}
