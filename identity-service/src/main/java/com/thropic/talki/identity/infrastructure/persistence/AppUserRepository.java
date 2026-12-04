package com.thropic.talki.identity.infrastructure.persistence;

import com.thropic.talki.identity.domain.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);

    /** Cuentas cuyo correo coincide sin distinguir mayúsculas (puede haber más de una en datos antiguos). */
    List<AppUser> findAllByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
