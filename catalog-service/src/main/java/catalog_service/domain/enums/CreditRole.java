package catalog_service.domain.enums;

public enum CreditRole {
    ACTOR(true),
    VOICE_ACTOR(true),
    DIRECTOR(false),
    WRITER(false),
    PRODUCER(false),
    CREATOR(false);

    private final boolean requiresCharacter;

    CreditRole(boolean requiresCharacter) {
        this.requiresCharacter = requiresCharacter;
    }

    public boolean requiresCharacterName() {
        return requiresCharacter;
    }
}