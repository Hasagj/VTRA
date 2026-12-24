package net.hasagj.backend.repositories;

import java.util.Optional;
import net.hasagj.backend.models.Element;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface CollectionScopedRepository<T extends Element> extends JpaRepository<T, Long> {
    @EntityGraph(attributePaths = {"placement"})
    Page<T> findAllByCollectionIdAndCollectionOwnerId(Long collectionId, Long collectionOwnerId, Pageable pageable);

    Optional<T> findByIdAndCollectionIdAndCollectionOwnerId(Long id, Long collectionId, Long collectionOwnerId);
}
