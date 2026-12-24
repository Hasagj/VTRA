package net.hasagj.backend.repositories;

import java.util.Optional;
import net.hasagj.backend.models.Group;
import org.springframework.data.jpa.repository.EntityGraph;

public interface GroupRepository extends CollectionScopedRepository<Group> {
    @EntityGraph(attributePaths = "cards")
    Optional<Group> findWithCardsByIdAndCollectionIdAndCollectionOwnerId(
            Long id, Long collectionId, Long collectionOwnerId);
}
