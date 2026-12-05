package search.model;

public record CreditItem(
        String id,
        String personId,
        String personName,
        String role,
        String characterName,
        Integer displayOrder
) {
}
