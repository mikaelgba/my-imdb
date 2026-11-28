package catalog_service.infrastructure.adapter.out.persistence.entity;

import catalog_service.domain.enums.CreditRole;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "credits")
public class CreditJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private PersonJpaEntity person;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "title_id")
    private TitleJpaEntity title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "episode_id")
    private EpisodeJpaEntity episode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CreditRole role;

    @Column(name = "character_name", length = 150)
    private String characterName;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    public CreditJpaEntity() {}

    // Getters e Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public PersonJpaEntity getPerson() { return person; }
    public void setPerson(PersonJpaEntity person) { this.person = person; }
    public TitleJpaEntity getTitle() { return title; }
    public void setTitle(TitleJpaEntity title) { this.title = title; }
    public EpisodeJpaEntity getEpisode() { return episode; }
    public void setEpisode(EpisodeJpaEntity episode) { this.episode = episode; }
    public CreditRole getRole() { return role; }
    public void setRole(CreditRole role) { this.role = role; }
    public String getCharacterName() { return characterName; }
    public void setCharacterName(String characterName) { this.characterName = characterName; }
    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CreditJpaEntity that = (CreditJpaEntity) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
