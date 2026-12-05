package search.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import search.model.TitleDocument;

@Repository
public interface TitleRepository extends ReactiveMongoRepository<TitleDocument, String> {
}
