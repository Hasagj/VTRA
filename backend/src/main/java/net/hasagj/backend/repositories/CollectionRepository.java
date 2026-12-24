package net.hasagj.backend.repositories;

import java.util.Optional;
import net.hasagj.backend.models.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollectionRepository extends JpaRepository<Collection, Long> {
    Page<Collection> findAllByOwnerId(Long ownerId, Pageable pageable);

    Optional<Collection> findByIdAndOwnerId(Long id, Long ownerId);
}
