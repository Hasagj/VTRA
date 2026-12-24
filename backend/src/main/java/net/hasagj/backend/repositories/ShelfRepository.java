package net.hasagj.backend.repositories;

import java.util.Optional;
import net.hasagj.backend.models.Shelf;
import org.springframework.data.jpa.repository.EntityGraph;

public interface ShelfRepository extends CollectionScopedRepository<Shelf> {
    @EntityGraph(attributePaths = {"innerPlacements"})
    Optional<Shelf> findWithInnerPlacementsByIdAndCollectionIdAndCollectionOwnerId(
            Long id, Long collectionId, Long collectionOwnerId);
}
