package net.hasagj.backend.services;

import java.nio.file.Path;
import java.util.UUID;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.exceptions.photo.PhotoNotFoundException;
import net.hasagj.backend.exceptions.storage.StorageException;
import net.hasagj.backend.exceptions.user.UserNotFoundException;
import net.hasagj.backend.models.Photo;
import net.hasagj.backend.models.User;
import net.hasagj.backend.repositories.PhotoRepository;
import net.hasagj.backend.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional(readOnly = true)
public class PhotoService {
    private final PhotoRepository photoRepository;
    private final UserRepository userRepository;
    private final FileStorageService storageService;
    private final TransactionTemplate transactionTemplate;

    private static final Logger LOGGER = LoggerFactory.getLogger(PhotoService.class);

    public PhotoService(
            PhotoRepository photoRepository,
            UserRepository userRepository,
            FileStorageService storageService,
            TransactionTemplate transactionTemplate) {
        this.photoRepository = photoRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.transactionTemplate = transactionTemplate;
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public PhotoDto.SimpleResponse upload(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new StorageException("File must not be empty");
        }

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }

        Path stagingFilePath = storageService.saveToStaging(file);
        Path[] movedFileHolder = new Path[1];

        try {
            String validExtension = storageService.validateAndGetExtension(stagingFilePath);

            Photo savedPhoto = transactionTemplate.execute(status -> {
                User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

                Photo photo = new Photo("pending/" + UUID.randomUUID(), user);
                photo = photoRepository.saveAndFlush(photo);

                String relativePath = storageService.buildRelativePhotoPath(
                        userId, file.getOriginalFilename(), photo.getId(), validExtension);

                movedFileHolder[0] = storageService.moveAtomically(stagingFilePath, relativePath);

                photo.setPath(relativePath);
                return photo;
            });

            LOGGER.info("Photo id={} successfully uploaded to collection id={}", savedPhoto.getId(), userId);
            return PhotoDto.SimpleResponse.from(savedPhoto);

        } catch (Exception ex) {
            LOGGER.error("Error due uploading photo id={}, rollback", userId, ex);
            storageService.deleteQuietly(stagingFilePath);
            storageService.deleteQuietly(movedFileHolder[0]);
            throw ex;
        }
    }

    public Page<PhotoDto.SimpleResponse> getAll(Long userId, Pageable pageable) {
        return photoRepository.findAllByUserId(userId, pageable).map(PhotoDto.SimpleResponse::from);
    }

    public PhotoDto.Response get(Long id, Long userId) {
        return PhotoDto.Response.from(this.find(id, userId));
    }

    public Path getFilePath(Long id, Long userId) {
        Photo photo = this.find(id, userId);

        return storageService.resolveSafePath(photo.getPath());
    }

    @Transactional
    public PhotoDto.SimpleResponse delete(Long id, Long userId) {
        Photo photo = this.find(id, userId);

        Path fileToDelete = storageService.resolveSafePath(photo.getPath());

        PhotoDto.SimpleResponse response = PhotoDto.SimpleResponse.from(photo);

        photoRepository.delete(photo);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                storageService.deleteQuietly(fileToDelete);
                LOGGER.info("Photo ID={} and file {} successfully deleted", id, fileToDelete);
            }
        });

        return response;
    }

    private Photo find(Long id, Long userId) {
        return photoRepository.findByIdAndUserId(id, userId).orElseThrow(() -> new PhotoNotFoundException(id));
    }
}
