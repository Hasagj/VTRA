package net.hasagj.backend.repositories;

import java.util.Optional;
import net.hasagj.backend.models.Note;
import org.springframework.data.jpa.repository.EntityGraph;

public interface NoteRepository extends CollectionScopedRepository<Note> {
    @EntityGraph(attributePaths = "elements")
    Optional<Note> findWithElementsByIdAndCollectionIdAndCollectionOwnerId(
            Long id, Long collectionId, Long collectionOwnerId);
}
