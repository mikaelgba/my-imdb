package catalog_service.infrastructure.adapter.in.web.dto.person;

import catalog_service.domain.model.Person;
import java.time.LocalDate;
import java.util.UUID;

public record PersonResponse(
        UUID id,
        String name,
        String bio,
        LocalDate birthDate,
        String photoUrl
) {
    public static PersonResponse from(Person p) {
        return new PersonResponse(p.getId(), p.getName(), p.getBio(), p.getBirthDate(), p.getPhotoUrl());
    }
}
