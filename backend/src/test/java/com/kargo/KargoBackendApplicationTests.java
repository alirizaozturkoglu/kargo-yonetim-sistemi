package com.kargo;

import com.kargo.personel.repository.PersonelRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class KargoBackendApplicationTests {

	@Autowired
	private PersonelRepository personelRepository;

	@Test
	void uygulamaAcilirkenHicbirKullaniciOlusturulmaz() {
		assertThat(personelRepository.count()).isZero();
	}

}
