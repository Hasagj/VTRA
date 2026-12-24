package net.hasagj.backend.services;

import net.hasagj.backend.dto.CardDto;
import net.hasagj.backend.dto.GroupDto;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.exceptions.card.CardAddingException;
import net.hasagj.backend.exceptions.card.CardBadPositionException;
import net.hasagj.backend.exceptions.card.CardNotFoundException;
import net.hasagj.backend.exceptions.collection.CollectionNotFoundException;
import net.hasagj.backend.exceptions.group.GroupNotFoundException;
import net.hasagj.backend.exceptions.photo.PhotoAddingException;
import net.hasagj.backend.exceptions.photo.PhotoNotFoundException;
import net.hasagj.backend.exceptions.placement.BadElementMovingException;
import net.hasagj.backend.exceptions.placement.BadElementResizingException;
import net.hasagj.backend.exceptions.shelf.ShelfNotFoundException;
import net.hasagj.backend.models.*;
import net.hasagj.backend.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GroupService {
    private final GroupRepository groupRepository;
    private final CollectionRepository collectionRepository;
    private final ShelfRepository shelfRepository;
    private final CardRepository cardRepository;
    private final PhotoRepository photoRepository;
    private final ElementPlacementService elementPlacementService;

    public GroupService(
            GroupRepository groupRepository,
            CollectionRepository collectionRepository,
            ShelfRepository shelfRepository,
            CardRepository cardRepository,
            PhotoRepository photoRepository,
            ElementPlacementService elementPlacementService) {
        this.groupRepository = groupRepository;
        this.collectionRepository = collectionRepository;
        this.shelfRepository = shelfRepository;
        this.cardRepository = cardRepository;
        this.photoRepository = photoRepository;
        this.elementPlacementService = elementPlacementService;
    }

    @Transactional
    public GroupDto.Response create(Long collectionId, Long userId, GroupDto.CreateRequest createRequest) {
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

        Group group = new Group(
                createRequest.name(),
                createRequest.description(),
                collection,
                shelf,
                createRequest.coordinates(),
                createRequest.dimensions());
        return GroupDto.Response.from(groupRepository.save(group));
    }

    public Page<GroupDto.SimpleResponse> getAll(Long collectionId, Long userId, Pageable pageable) {
        return groupRepository
                .findAllByCollectionIdAndCollectionOwnerId(collectionId, userId, pageable)
                .map(GroupDto.SimpleResponse::from);
    }

    public GroupDto.Response get(Long id, Long collectionId, Long userId) {
        return GroupDto.Response.from(groupRepository
                .findWithCardsByIdAndCollectionIdAndCollectionOwnerId(id, collectionId, userId)
                .orElseThrow(() -> new GroupNotFoundException(id, collectionId)));
    }

    @Transactional
    public GroupDto.Response update(Long id, Long collectionId, Long userId, GroupDto.UpdateRequest updateRequest) {
        Shelf shelf = updateRequest.shelfId() != null
                ? shelfRepository
                        .findByIdAndCollectionIdAndCollectionOwnerId(updateRequest.shelfId(), collectionId, userId)
                        .orElseThrow(() -> new ShelfNotFoundException(updateRequest.shelfId(), collectionId))
                : null;
        Group group = this.find(id, collectionId, userId);
        if (updateRequest.name() != null) group.setName(updateRequest.name());
        if (updateRequest.description() != null) {
            group.setDescription(updateRequest.description().isEmpty() ? null : updateRequest.description());
        }
        elementPlacementService.update(group, shelf, updateRequest.coordinates(), updateRequest.dimensions());
        return GroupDto.Response.from(group);
    }

    @Transactional
    public GroupDto.SimpleResponse delete(Long id, Long collectionId, Long userId) {
        Group group = this.find(id, collectionId, userId);
        groupRepository.delete(group);
        return GroupDto.SimpleResponse.from(group);
    }

    @Transactional
    public PhotoDto.Response addPhoto(Long id, Long collectionId, Long userId, Long photoId) {
        Group group = this.find(id, collectionId, userId);
        Photo photo = photoRepository
                .findByIdAndCollectionIdAndCollectionOwnerId(photoId, collectionId, userId)
                .orElseThrow(() -> new PhotoNotFoundException(photoId));
        if (photo.getGroup() != null) throw new PhotoAddingException(photoId, photo.getId());
        group.addPhoto(photo);
        return PhotoDto.Response.from(photo);
    }

    @Transactional
    public PhotoDto.Response removePhoto(Long id, Long collectionId, Long userId) {
        Group group = groupRepository
                .findByIdAndCollectionIdAndCollectionOwnerId(id, collectionId, userId)
                .orElseThrow(() -> new GroupNotFoundException(id, collectionId));
        Photo photo = group.getPhoto();
        if (!group.removePhoto()) throw new PhotoNotFoundException(id);
        return PhotoDto.Response.from(photo);
    }

    @Transactional
    public CardDto.SimpleResponse addCard(Long id, Long collectionId, Long userId, Long cardId, Integer position) {
        Group group = this.find(id, collectionId, userId);
        Card card = cardRepository
                .findByIdAndCollectionIdAndCollectionOwnerId(cardId, collectionId, userId)
                .orElseThrow(() -> new CardNotFoundException(cardId, collectionId));
        if (card.getGroup() != null)
            throw new CardAddingException(cardId, card.getGroup().getId());
        position = Math.min(position, group.getCards().size());
        if (!group.addCard(card, position)) throw new CardBadPositionException(position);
        return CardDto.SimpleResponse.from(card);
    }

    @Transactional
    public CardDto.SimpleResponse removeCard(Long id, Long collectionId, Long userId, Long cardId) {
        Group group = this.find(id, collectionId, userId);
        Card card = group.getCards().stream()
                .filter(cardGroup -> cardGroup.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException(cardId, collectionId));
        if (!group.removeCard(card)) throw new CardNotFoundException(cardId, collectionId, id);
        return CardDto.SimpleResponse.from(card);
    }

    @Transactional
    public CardDto.SimpleResponse moveCard(Long id, Long collectionId, Long userId, Long cardId, Integer position) {
        if (position == null || position < 0) throw new CardBadPositionException(position);
        Group group = this.find(id, collectionId, userId);
        Card card = group.getCards().stream()
                .filter(cardGroup -> cardGroup.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException(cardId, collectionId));
        group.removeCard(card);
        position = Math.min(position, group.getCards().size());
        if (!group.addCard(card, position)) throw new CardBadPositionException(position);
        return CardDto.SimpleResponse.from(card);
    }

    private Group find(Long id, Long collectionId, Long userId) {
        return groupRepository
                .findByIdAndCollectionIdAndCollectionOwnerId(id, collectionId, userId)
                .orElseThrow(() -> new GroupNotFoundException(id, collectionId));
    }
}
