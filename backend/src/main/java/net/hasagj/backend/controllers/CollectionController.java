package net.hasagj.backend.controllers;

import jakarta.validation.Valid;
import net.hasagj.backend.dto.CollectionDto;
import net.hasagj.backend.services.CollectionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionService collectionService;

    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @GetMapping
    public Page<CollectionDto.SimpleResponse> getCollections(
            @AuthenticationPrincipal Long userId, @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return collectionService.getAll(userId, pageable);
    }

    @GetMapping("/{id}")
    public CollectionDto.Response getCollectionById(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return collectionService.get(id, userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionDto.Response createCollection(
            @AuthenticationPrincipal Long userId, @Valid @RequestBody CollectionDto.CreateRequest createRequest) {
        return collectionService.create(userId, createRequest);
    }

    @PatchMapping("/{id}")
    public CollectionDto.Response updateCollection(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CollectionDto.UpdateRequest updateRequest) {
        return collectionService.update(id, userId, updateRequest);
    }

    @DeleteMapping("/{id}")
    public CollectionDto.SimpleResponse deleteCollection(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return collectionService.delete(id, userId);
    }
}
