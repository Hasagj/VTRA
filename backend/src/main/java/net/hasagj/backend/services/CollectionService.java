package net.hasagj.backend.services;

import net.hasagj.backend.dto.CollectionDto;
import net.hasagj.backend.exceptions.collection.CollectionNotFoundException;
import net.hasagj.backend.exceptions.user.UserNotFoundException;
import net.hasagj.backend.models.Collection;
import net.hasagj.backend.models.Shelf;
import net.hasagj.backend.models.User;
import net.hasagj.backend.repositories.CollectionRepository;
import net.hasagj.backend.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CollectionService {
    private final CollectionRepository collectionRepository;
    private final UserRepository userRepository;

    public CollectionService(CollectionRepository collectionRepository, UserRepository userRepository) {
        this.collectionRepository = collectionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CollectionDto.Response create(Long userId, CollectionDto.CreateRequest createRequest) {
        User owner = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Collection collection = new Collection(createRequest.name(), createRequest.description(), owner);
        Shelf.createRoot(collection);
        return CollectionDto.Response.from(collectionRepository.save(collection));
    }

    public Page<CollectionDto.SimpleResponse> getAll(Long userId, Pageable pageable) {
        return collectionRepository.findAllByOwnerId(userId, pageable).map(CollectionDto.SimpleResponse::from);
    }

    public CollectionDto.Response get(Long id, Long userId) {
        return CollectionDto.Response.from(this.find(id, userId));
    }

    @Transactional
    public CollectionDto.Response update(Long id, Long userId, CollectionDto.UpdateRequest updateRequest) {
        Collection collection = this.find(id, userId);
        if (updateRequest.name() != null) collection.setName(updateRequest.name());
        if (updateRequest.description() != null) {
            collection.setDescription(updateRequest.description().isEmpty() ? null : updateRequest.description());
        }
        return CollectionDto.Response.from(collection);
    }

    @Transactional
    public CollectionDto.SimpleResponse delete(Long id, Long userId) {
        Collection collection = this.find(id, userId);
        collectionRepository.delete(collection);
        return CollectionDto.SimpleResponse.from(collection);
    }

    private Collection find(Long id, Long userId) {
        return collectionRepository
                .findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> new CollectionNotFoundException(id));
    }
}
