package net.hasagj.backend.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.services.PhotoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/user/photos")
public class PhotoController {
    private final PhotoService photoService;

    private static final Logger LOGGER = LoggerFactory.getLogger(PhotoController.class);

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping
    public Page<PhotoDto.SimpleResponse> getPhotos(
            @AuthenticationPrincipal Long userId, @PageableDefault(sort = "id") Pageable pageable) {
        return photoService.getAll(userId, pageable);
    }

    @GetMapping("/{id}")
    public PhotoDto.Response getPhoto(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return photoService.get(id, userId);
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<Resource> getPhotoContent(@PathVariable Long id, @AuthenticationPrincipal Long userId)
            throws IOException {

        Path filePath = photoService.getFilePath(id, userId);
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            LOGGER.warn("Photo ID={} exists in DB, but not found on disk: {}", id, filePath);
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(filePath);
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
                .body(resource);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PhotoDto.SimpleResponse uploadPhoto(
            @AuthenticationPrincipal Long userId, @RequestPart("file") MultipartFile file) {
        return photoService.upload(userId, file);
    }

    @DeleteMapping("/{id}")
    public PhotoDto.SimpleResponse deletePhoto(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
        return photoService.delete(id, userId);
    }
}
