package catalog_service.infrastructure.adapter.out.persistence.adapter;

import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Title;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;
import catalog_service.infrastructure.adapter.out.persistence.entity.TitleJpaEntity;
import catalog_service.infrastructure.adapter.out.persistence.mapper.TitlePersistenceMapper;
import catalog_service.infrastructure.adapter.out.persistence.repository.SpringTitleRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TitlePersistenceAdapter implements TitleRepositoryPort {

    private final SpringTitleRepository repository;
    private final TitlePersistenceMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    public TitlePersistenceAdapter(SpringTitleRepository repository, TitlePersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Title save(Title title) {
        TitleJpaEntity entity = mapper.toEntity(title, entityManager);
        repository.save(entity);
        return title;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Title> findActiveById(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Title> findAllActive(MediaType type, MediaStatus status, String genreSlug, String search, PageQuery query) {
        PageRequest pageable = PageRequest.of(query.page(), query.size(), Sort.by(Sort.Direction.DESC, "releaseDate"));

        Specification<TitleJpaEntity> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isNull(root.get("deletedAt")));

            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (genreSlug != null && !genreSlug.isBlank()) {
                var genreJoin = root.join("genres", JoinType.INNER);
                predicates.add(cb.equal(genreJoin.get("slug"), genreSlug.trim().toLowerCase()));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("originalTitle")), pattern),
                        cb.like(cb.lower(root.get("localizedTitle")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<TitleJpaEntity> page = repository.findAll(spec, pageable);

        return new PageResult<>(
                page.getContent().stream().map(mapper::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
