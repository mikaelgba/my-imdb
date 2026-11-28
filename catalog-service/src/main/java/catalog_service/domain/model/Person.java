package catalog_service.domain.model;

import catalog_service.domain.exception.DomainException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class Person {
    private final UUID id;
    private String name;
    private String bio;
    private LocalDate birthDate;
    private String photoUrl;
    private final Instant createdAt;
    private Instant updatedAt;

    private Person(UUID id, String name, String bio, LocalDate birthDate, String photoUrl,
                   Instant createdAt, Instant updatedAt) {
        if (id == null) throw new DomainException("ID da pessoa é obrigatório.");
        if (name == null || name.isBlank()) throw new DomainException("Nome da pessoa é obrigatório.");
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            throw new DomainException("Data de nascimento não pode ser futura.");
        }

        this.id = id;
        this.name = name.trim();
        this.bio = bio;
        this.birthDate = birthDate;
        this.photoUrl = photoUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Person create(UUID id, String name, String bio, LocalDate birthDate, String photoUrl) {
        Instant now = Instant.now();
        return new Person(id, name, bio, birthDate, photoUrl, now, now);
    }

    public static Person reconstitute(UUID id, String name, String bio, LocalDate birthDate,
                                      String photoUrl, Instant createdAt, Instant updatedAt) {
        return new Person(id, name, bio, birthDate, photoUrl, createdAt, updatedAt);
    }

    public void updateProfile(String name, String bio, LocalDate birthDate, String photoUrl) {
        if (name == null || name.isBlank()) throw new DomainException("Nome da pessoa é obrigatório.");
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            throw new DomainException("Data de nascimento não pode ser futura.");
        }
        this.name = name.trim();
        this.bio = bio;
        this.birthDate = birthDate;
        this.photoUrl = photoUrl;
        this.updatedAt = Instant.now();
    }

    // Getters
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getBio() { return bio; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getPhotoUrl() { return photoUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
