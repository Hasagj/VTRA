package net.hasagj.backend.services;

import net.hasagj.backend.dto.ElementResponse;
import net.hasagj.backend.repositories.ElementRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ElementService {
    private final ElementRepository repository;

    public ElementService(ElementRepository repository) {
        this.repository = repository;
    }

    public Page<ElementResponse> getAll(Long collectionId, Long userId, Pageable pageable) {
        return repository
                .findAllByCollectionIdAndCollectionOwnerId(collectionId, userId, pageable)
                .map(ElementResponse::from);
    }
}
