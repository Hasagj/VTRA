package net.hasagj.backend.controllers;

import jakarta.validation.Valid;
import java.util.List;
import net.hasagj.backend.dto.CardDto;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.services.CardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collections/{collectionId}/cards")
public class CardController {
    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public Page<CardDto.SimpleResponse> getCards(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return cardService.getAll(collectionId, userId, pageable);
    }

    @GetMapping("/{id}")
    public CardDto.Response getCard(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return cardService.get(id, collectionId, userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardDto.Response createCard(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CardDto.CreateRequest createRequest) {
        return cardService.create(collectionId, userId, createRequest);
    }

    @PatchMapping("/{id}")
    public CardDto.Response updateCard(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CardDto.UpdateRequest updateRequest) {
        return cardService.update(id, collectionId, userId, updateRequest);
    }

    @DeleteMapping("/{id}")
    public CardDto.SimpleResponse deleteCard(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return cardService.delete(id, collectionId, userId);
    }

    @PostMapping("/{id}/photos/{photoId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PhotoDto.Response addPhotoToCard(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long photoId,
            @RequestParam(required = false, defaultValue = "0") Integer position) {
        return cardService.addPhoto(id, collectionId, userId, photoId, position);
    }

    @PutMapping("/{id}/photos/{photoId}")
    public PhotoDto.Response movePhotoInsideCard(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long photoId,
            @RequestParam(required = false, defaultValue = "0") Integer position) {
        return cardService.movePhoto(id, collectionId, userId, photoId, position);
    }

    @DeleteMapping("/{id}/photos/{photoId}")
    public PhotoDto.SimpleResponse removePhotoFromCard(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long photoId) {
        return cardService.removePhoto(id, collectionId, userId, photoId);
    }
}
