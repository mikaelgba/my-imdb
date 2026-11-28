package catalog_service.domain.vo;

import catalog_service.domain.exception.DomainException;
import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

public record Genre(UUID id, String name, String slug) {

    public Genre {
        if (id == null || name == null || name.isBlank() || slug == null || slug.isBlank()) {
            throw new DomainException("Gênero deve possuir id, nome e slug válidos.");
        }
    }

    public static Genre create(UUID id, String name) {
        if (name == null || name.isBlank()) throw new DomainException("Nome do gênero é obrigatório.");
        String normalized = Normalizer.normalize(name.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return new Genre(id, name.trim(), normalized);
    }
}
