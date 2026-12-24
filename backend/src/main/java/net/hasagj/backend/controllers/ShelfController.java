package net.hasagj.backend.controllers;

import jakarta.validation.Valid;
import net.hasagj.backend.dto.ShelfDto;
import net.hasagj.backend.services.ShelfService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collections/{collectionId}/shelves")
public class ShelfController {

    private final ShelfService shelfService;

    public ShelfController(ShelfService shelfService) {
        this.shelfService = shelfService;
    }

    @GetMapping
    public Page<ShelfDto.SimpleResponse> getShelves(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return shelfService.getAll(collectionId, userId, pageable);
    }

    @GetMapping("/{id}")
    public ShelfDto.Response getShelf(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return shelfService.get(id, collectionId, userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShelfDto.Response createShelf(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ShelfDto.CreateRequest createRequest) {
        return shelfService.create(collectionId, userId, createRequest);
    }

    @PatchMapping("/{id}")
    public ShelfDto.Response updateShelf(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ShelfDto.UpdateRequest updateRequest) {
        return shelfService.update(id, collectionId, userId, updateRequest);
    }

    @DeleteMapping("/{id}")
    public ShelfDto.SimpleResponse deleteShelf(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return shelfService.delete(id, collectionId, userId);
    }
}
