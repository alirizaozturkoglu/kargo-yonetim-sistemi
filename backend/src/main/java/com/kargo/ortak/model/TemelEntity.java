package com.kargo.ortak.model;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import org.hibernate.Hibernate;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class TemelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "olusturulma_zamani", nullable = false, updatable = false)
    private Instant olusturulmaZamani;

    @LastModifiedDate
    @Column(name = "guncellenme_zamani", nullable = false)
    private Instant guncellenmeZamani;

    @Version
    @Column(name = "surum", nullable = false)
    private long surum;

    public Long id() {
        return id;
    }

    public Instant olusturulmaZamani() {
        return olusturulmaZamani;
    }

    public Instant guncellenmeZamani() {
        return guncellenmeZamani;
    }

    @Override
    public boolean equals(Object diger) {
        if (this == diger) {
            return true;
        }
        if (!(diger instanceof TemelEntity digerEntity) || Hibernate.getClass(this) != Hibernate.getClass(diger)) {
            return false;
        }
        return id() != null && Objects.equals(id(), digerEntity.id());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
