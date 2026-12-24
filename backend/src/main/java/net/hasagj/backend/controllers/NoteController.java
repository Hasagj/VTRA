package net.hasagj.backend.controllers;

import jakarta.validation.Valid;
import net.hasagj.backend.dto.ElementResponse;
import net.hasagj.backend.dto.NoteDto;
import net.hasagj.backend.services.NoteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collections/{collectionId}/notes")
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public Page<NoteDto.SimpleResponse> getNotes(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return noteService.getAll(collectionId, userId, pageable);
    }

    @GetMapping("/{id}")
    public NoteDto.Response getNote(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return noteService.get(id, collectionId, userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteDto.Response createNote(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody NoteDto.CreateRequest createRequest) {
        return noteService.create(collectionId, userId, createRequest);
    }

    @PatchMapping("/{id}")
    public NoteDto.Response updateNote(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody NoteDto.UpdateRequest updateRequest) {
        return noteService.update(id, collectionId, userId, updateRequest);
    }

    @DeleteMapping("/{id}")
    public NoteDto.SimpleResponse deleteNote(
            @PathVariable Long id, @PathVariable Long collectionId, @AuthenticationPrincipal Long userId) {
        return noteService.delete(id, collectionId, userId);
    }

    @PostMapping("/{id}/elements/{elementId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ElementResponse addElementToNote(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long elementId) {
        return noteService.addElement(id, collectionId, userId, elementId);
    }

    @DeleteMapping("/{id}/elements/{elementId}")
    public ElementResponse removeElementFromNote(
            @PathVariable Long id,
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PathVariable Long elementId) {
        return noteService.removeElement(id, collectionId, userId, elementId);
    }
}
