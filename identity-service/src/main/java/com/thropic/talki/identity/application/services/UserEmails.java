package com.thropic.talki.identity.application.services;

import com.thropic.talki.identity.domain.model.AppUser;
import com.thropic.talki.identity.infrastructure.persistence.AppUserRepository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Hallazgo de la validación VAL-01: el login fallaba si el usuario escribía el
 * correo con otras mayúsculas ({@code U20241C134@…} frente a {@code u20241c134@…}).
 * El correo se compara sin distinguir mayúsculas y las cuentas nuevas se guardan
 * en minúsculas.
 */
final class UserEmails {

    private UserEmails() {
    }

    /** Correo sin espacios alrededor y en minúsculas; null queda null. */
    static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Busca primero la coincidencia exacta y luego sin distinguir mayúsculas.
     * Si en datos antiguos hay dos cuentas que solo difieren en mayúsculas, no
     * se elige ninguna por adivinanza: solo la coincidencia exacta las separa.
     */
    static Optional<AppUser> find(AppUserRepository repository, String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String trimmed = email.trim();
        Optional<AppUser> exact = repository.findByEmail(trimmed);
        if (exact.isPresent()) {
            return exact;
        }
        List<AppUser> matches = repository.findAllByEmailIgnoreCase(trimmed);
        return matches.size() == 1 ? Optional.of(matches.get(0)) : Optional.empty();
    }

    static boolean exists(AppUserRepository repository, String email) {
        String normalized = normalize(email);
        return repository.existsByEmail(normalized) || repository.existsByEmailIgnoreCase(normalized);
    }
}
