package com.kargo.guvenlik;

import java.util.Optional;

public interface OturumDogrulayici {

    Optional<OturumdakiPersonel> oturumuDogrula(Long personelId, int tokenSurumu);
}
