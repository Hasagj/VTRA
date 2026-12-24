package net.hasagj.backend.controllers;

import jakarta.validation.Valid;
import net.hasagj.backend.dto.CardDto;
import net.hasagj.backend.dto.GroupDto;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.services.GroupService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collections/{collectionId}/groups")
public class GroupController {
    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public Page<GroupDto.SimpleResponse> getGroups(
            @PathVariable Long collectionId, @AuthenticationPrincipal Long userId, @PageableDefault Pageable pageable) {
        return groupService.getAll(collectionId, userId, pageable);
    }

    @GetMapping("/{id}")
    public GroupDto.Response getGroup(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return groupService.get(id, collectionId, userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupDto.Response createGroup(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody GroupDto.CreateRequest createRequest) {
        return groupService.create(collectionId, userId, createRequest);
    }

    @PatchMapping("/{id}")
    public GroupDto.Response updateGroup(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody GroupDto.UpdateRequest updateRequest) {
        return groupService.update(id, collectionId, userId, updateRequest);
    }

    @DeleteMapping("/{id}")
    public GroupDto.SimpleResponse deleteGroup(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return groupService.delete(id, collectionId, userId);
    }

    @PostMapping("/{id}/photos/{photoId}")
    public PhotoDto.Response addPhotoToGroup(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long photoId) {
        return groupService.addPhoto(id, collectionId, userId, photoId);
    }

    @DeleteMapping("/{id}/photos")
    public PhotoDto.Response removePhotoFromGroup(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return groupService.removePhoto(id, collectionId, userId);
    }

    @PostMapping("/{id}/cards/{cardId}")
    public CardDto.SimpleResponse addCardToGroup(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long cardId,
            @RequestParam(required = false, defaultValue = "0") Integer position) {
        return groupService.addCard(id, collectionId, userId, cardId, position);
    }

    @PutMapping("/{id}/cards/{cardId}")
    public CardDto.SimpleResponse moveCardInsideGroup(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long cardId,
            @RequestParam(required = false, defaultValue = "0") Integer position) {
        return groupService.moveCard(id, collectionId, userId, cardId, position);
    }

    @DeleteMapping("/{id}/cards/{cardId}")
    public CardDto.SimpleResponse removeCardFromGroup(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long cardId) {
        return groupService.removeCard(id, collectionId, userId, cardId);
    }
}
