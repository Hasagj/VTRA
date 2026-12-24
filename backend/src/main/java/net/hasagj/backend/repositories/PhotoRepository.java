package net.hasagj.backend.repositories;

import java.util.Optional;
import net.hasagj.backend.models.Photo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotoRepository extends JpaRepository<Photo, Long> {
    Page<Photo> findAllByUserId(Long userId, Pageable pageable);

    Optional<Photo> findByIdAndUserId(Long id, Long userId);
}
