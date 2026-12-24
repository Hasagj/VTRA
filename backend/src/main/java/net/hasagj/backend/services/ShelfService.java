package net.hasagj.backend.services;

import net.hasagj.backend.dto.ShelfDto;
import net.hasagj.backend.exceptions.collection.CollectionNotFoundException;
import net.hasagj.backend.exceptions.placement.BadElementMovingException;
import net.hasagj.backend.exceptions.placement.BadElementResizingException;
import net.hasagj.backend.exceptions.shelf.RootShelfDeletionException;
import net.hasagj.backend.exceptions.shelf.RootShelfUpdateException;
import net.hasagj.backend.exceptions.shelf.ShelfNotFoundException;
import net.hasagj.backend.models.Collection;
import net.hasagj.backend.models.Shelf;
import net.hasagj.backend.repositories.CollectionRepository;
import net.hasagj.backend.repositories.ShelfRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ShelfService {

    private final ElementPlacementService elementPlacementService;
    private final CollectionRepository collectionRepository;
    private final ShelfRepository shelfRepository;

    public ShelfService(
            ElementPlacementService elementPlacementService,
            CollectionRepository collectionRepository,
            ShelfRepository shelfRepository) {
        this.elementPlacementService = elementPlacementService;
        this.collectionRepository = collectionRepository;
        this.shelfRepository = shelfRepository;
    }

    @Transactional
    public ShelfDto.Response create(Long collectionId, Long userId, ShelfDto.CreateRequest createRequest) {
        Collection collection = collectionRepository
                .findById(collectionId)
                .orElseThrow(() -> new CollectionNotFoundException(collectionId));
        Shelf parentShelf = createRequest.shelfId() == null
                ? collection.getRootShelf()
                : this.find(createRequest.shelfId(), collectionId, userId);

        if (!parentShelf.isRoot() && createRequest.dimensions() != null && createRequest.coordinates() != null) {
            if (createRequest
                            .dimensions()
                            .isWiderThan(parentShelf.getPlacement().getDimensions())
                    || createRequest
                            .dimensions()
                            .isHigherThan(parentShelf.getPlacement().getDimensions())) {
                throw new BadElementResizingException(createRequest.dimensions());
            }
            if (createRequest.dimensions().width() + createRequest.coordinates().x()
                            > parentShelf.getPlacement().getDimensions().width()
                    || createRequest.dimensions().height()
                                    + createRequest.coordinates().y()
                            > parentShelf.getPlacement().getDimensions().height()) {
                throw new BadElementMovingException(
                        createRequest.coordinates(), parentShelf.getPlacement().getDimensions());
            }
        }

        Shelf shelf = new Shelf(
                createRequest.name(),
                createRequest.description(),
                collection,
                parentShelf,
                createRequest.coordinates(),
                createRequest.dimensions());
        return ShelfDto.Response.from(shelfRepository.save(shelf));
    }

    public Page<ShelfDto.SimpleResponse> getAll(Long collectionId, Long userId, Pageable pageable) {
        return shelfRepository
                .findAllByCollectionIdAndCollectionOwnerId(collectionId, userId, pageable)
                .map(ShelfDto.SimpleResponse::from);
    }

    public ShelfDto.Response get(Long id, Long collectionId, Long userId) {
        return ShelfDto.Response.from(shelfRepository
                .findWithInnerPlacementsByIdAndCollectionIdAndCollectionOwnerId(id, collectionId, userId)
                .orElseThrow(() -> new ShelfNotFoundException(id, collectionId)));
    }

    @Transactional
    public ShelfDto.Response update(Long id, Long collectionId, Long userId, ShelfDto.UpdateRequest updateRequest) {
        Shelf shelf = this.find(id, collectionId, userId);
        if (shelf.isRoot()) throw new RootShelfUpdateException(id, collectionId);
        Shelf parentShelf =
                updateRequest.shelfId() != null ? this.find(updateRequest.shelfId(), collectionId, userId) : null;
        if (updateRequest.name() != null) shelf.setName(updateRequest.name());
        if (updateRequest.description() != null) {
            shelf.setDescription(updateRequest.description().isEmpty() ? null : updateRequest.description());
        }
        elementPlacementService.update(shelf, parentShelf, updateRequest.coordinates(), updateRequest.dimensions());
        return ShelfDto.Response.from(shelf);
    }

    @Transactional
    public ShelfDto.SimpleResponse delete(Long id, Long collectionId, Long userId) {
        Shelf shelf = this.find(id, collectionId, userId);
        if (shelf.isRoot()) throw new RootShelfDeletionException(id, collectionId);
        shelfRepository.delete(shelf);
        return ShelfDto.SimpleResponse.from(shelf);
    }

    private Shelf find(Long id, Long collectionId, Long userId) {
        return shelfRepository
                .findByIdAndCollectionIdAndCollectionOwnerId(id, collectionId, userId)
                .orElseThrow(() -> new ShelfNotFoundException(id, collectionId));
    }
}
