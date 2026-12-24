package net.hasagj.backend.controllers;

import net.hasagj.backend.dto.ElementResponse;
import net.hasagj.backend.services.ElementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/collections/{collectionId}/elements")
public class ElementController {
    private final ElementService elementService;

    public ElementController(ElementService elementService) {
        this.elementService = elementService;
    }

    @GetMapping
    public Page<ElementResponse> getElements(
            @PathVariable Long collectionId,
            @AuthenticationPrincipal Long userId,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return elementService.getAll(collectionId, userId, pageable);
    }
}
