package net.hasagj.backend.services;

import net.hasagj.backend.dto.CardDto;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.exceptions.card.CardNotFoundException;
import net.hasagj.backend.exceptions.collection.CollectionNotFoundException;
import net.hasagj.backend.exceptions.photo.PhotoAddingException;
import net.hasagj.backend.exceptions.photo.PhotoBadPositionException;
import net.hasagj.backend.exceptions.photo.PhotoNotFoundException;
import net.hasagj.backend.exceptions.placement.BadElementMovingException;
import net.hasagj.backend.exceptions.placement.BadElementResizingException;
import net.hasagj.backend.exceptions.shelf.ShelfNotFoundException;
import net.hasagj.backend.models.Card;
import net.hasagj.backend.models.Collection;
import net.hasagj.backend.models.Photo;
import net.hasagj.backend.models.Shelf;
import net.hasagj.backend.repositories.CardRepository;
import net.hasagj.backend.repositories.CollectionRepository;
import net.hasagj.backend.repositories.PhotoRepository;
import net.hasagj.backend.repositories.ShelfRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CardService {
    private final CardRepository cardRepository;
    private final ShelfRepository shelfRepository;
    private final CollectionRepository collectionRepository;
    private final PhotoRepository photoRepository;
    private final ElementPlacementService elementPlacementService;

    public CardService(
            CardRepository cardRepository,
            ShelfRepository shelfRepository,
            CollectionRepository collectionRepository,
            PhotoRepository photoRepository,
            ElementPlacementService elementPlacementService) {
        this.cardRepository = cardRepository;
        this.shelfRepository = shelfRepository;
        this.collectionRepository = collectionRepository;
        this.photoRepository = photoRepository;
        this.elementPlacementService = elementPlacementService;
    }

    @Transactional
    public CardDto.Response create(Long collectionId, Long userId, CardDto.CreateRequest createRequest) {
        Collection collection = collectionRepository
                .findByIdAndOwnerId(collectionId, userId)
                .orElseThrow(() -> new CollectionNotFoundException(collectionId));
        Shelf shelf = createRequest.shelfId() == null
                ? collection.getRootShelf()
                : shelfRepository
                        .findByIdAndCollectionIdAndCollectionOwnerId(createRequest.shelfId(), collectionId, userId)
                        .orElseThrow(() -> new ShelfNotFoundException(createRequest.shelfId(), collectionId));

        if (!shelf.isRoot() && createRequest.dimensions() != null && createRequest.coordinates() != null) {
            if (createRequest.dimensions().isWiderThan(shelf.getPlacement().getDimensions())
                    || createRequest
                            .dimensions()
                            .isHigherThan(shelf.getPlacement().getDimensions())) {
                throw new BadElementResizingException(createRequest.dimensions());
            }
            if (createRequest.dimensions().width() + createRequest.coordinates().x()
                            > shelf.getPlacement().getDimensions().width()
                    || createRequest.dimensions().height()
                                    + createRequest.coordinates().y()
                            > shelf.getPlacement().getDimensions().height()) {
                throw new BadElementMovingException(
                        createRequest.coordinates(), shelf.getPlacement().getDimensions());
            }
        }

        Card card = new Card(
                createRequest.name(),
                createRequest.description(),
                collection,
                shelf,
                createRequest.coordinates(),
                createRequest.dimensions());
        return CardDto.Response.from(cardRepository.save(card));
    }

    public Page<CardDto.SimpleResponse> getAll(Long collectionId, Long userId, Pageable pageable) {
        return cardRepository
                .findAllByCollectionIdAndCollectionOwnerId(collectionId, userId, pageable)
                .map(CardDto.SimpleResponse::from);
    }

    public CardDto.Response get(Long id, Long collectionId, Long userId) {
        return CardDto.Response.from(cardRepository
                .findWithPhotosByIdAndCollectionIdAndCollectionOwnerId(id, collectionId, userId)
                .orElseThrow(() -> new CardNotFoundException(id, collectionId)));
    }

    @Transactional
    public CardDto.Response update(Long id, Long collectionId, Long userId, CardDto.UpdateRequest updateRequest) {
        Shelf shelf = updateRequest.shelfId() != null
                ? shelfRepository
                        .findByIdAndCollectionIdAndCollectionOwnerId(updateRequest.shelfId(), collectionId, userId)
                        .orElseThrow(() -> new ShelfNotFoundException(updateRequest.shelfId(), collectionId))
                : null;
        Card card = this.find(id, collectionId, userId);
        if (updateRequest.name() != null) card.setName(updateRequest.name());
        if (updateRequest.description() != null) {
            card.setDescription(updateRequest.description().isEmpty() ? null : updateRequest.description());
        }
        elementPlacementService.update(card, shelf, updateRequest.coordinates(), updateRequest.dimensions());
        return CardDto.Response.from(card);
    }

    @Transactional
    public CardDto.SimpleResponse delete(Long id, Long collectionId, Long userId) {
        Card card = this.find(id, collectionId, userId);
        cardRepository.delete(card);
        return CardDto.SimpleResponse.from(card);
    }

    @Transactional
    public PhotoDto.Response addPhoto(Long id, Long collectionId, Long userId, Long photoId, Integer position) {
        if (position == null || position < 0) throw new PhotoBadPositionException(position);
        Card card = this.find(id, collectionId, userId);
        Photo photo = photoRepository
                .findByIdAndCollectionIdAndCollectionOwnerId(photoId, collectionId, userId)
                .orElseThrow(() -> new PhotoNotFoundException(photoId));
        if (photo.getCard() != null)
            throw new PhotoAddingException(photoId, photo.getCard().getId());
        position = Math.min(position, card.getPhotos().size());
        if (!card.addPhoto(photo, position)) throw new PhotoBadPositionException(position);
        return PhotoDto.Response.from(photo);
    }

    @Transactional
    public PhotoDto.SimpleResponse removePhoto(Long id, Long collectionId, Long userId, Long photoId) {
        Card card = this.find(id, collectionId, userId);
        Photo photo = card.getPhotos().stream()
                .filter(cardPhoto -> cardPhoto.getId().equals(photoId))
                .findFirst()
                .orElseThrow(() -> new PhotoNotFoundException(photoId));
        card.removePhoto(photo);
        return PhotoDto.SimpleResponse.from(photo);
    }

    @Transactional
    public PhotoDto.Response movePhoto(Long id, Long collectionId, Long userId, Long photoId, Integer position) {
        if (position == null || position < 0) throw new PhotoBadPositionException(position);
        Card card = this.find(id, collectionId, userId);
        Photo photo = card.getPhotos().stream()
                .filter(cardPhoto -> cardPhoto.getId().equals(photoId))
                .findFirst()
                .orElseThrow(() -> new PhotoNotFoundException(photoId));
        card.removePhoto(photo);
        position = Math.min(position, card.getPhotos().size());
        if (!card.addPhoto(photo, position)) throw new PhotoBadPositionException(position);
        return PhotoDto.Response.from(photo);
    }

    private Card find(Long id, Long collectionId, Long userId) {
        return cardRepository
                .findByIdAndCollectionIdAndCollectionOwnerId(id, collectionId, userId)
                .orElseThrow(() -> new CardNotFoundException(id, collectionId));
    }
}
