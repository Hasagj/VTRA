package net.hasagj.backend.repositories;

import java.util.Optional;
import net.hasagj.backend.models.Card;
import org.springframework.data.jpa.repository.EntityGraph;

public interface CardRepository extends CollectionScopedRepository<Card> {
    @EntityGraph(attributePaths = {"photos"})
    Optional<Card> findWithPhotosByIdAndCollectionIdAndCollectionOwnerId(
            Long id, Long collectionId, Long collectionOwnerId);
}
