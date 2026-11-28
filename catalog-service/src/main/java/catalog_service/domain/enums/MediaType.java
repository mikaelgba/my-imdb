package catalog_service.domain.enums;

public enum MediaType {
    MOVIE(false),
    SERIES(true),
    ANIME(true);

    private final boolean episodic;

    MediaType(boolean episodic) {
        this.episodic = episodic;
    }

    public boolean supportsSeasons() {
        return episodic;
    }
}
