package net.hasagj.backend.services;

import net.hasagj.backend.dto.PendingRegistration;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.dto.UserDto;
import net.hasagj.backend.exceptions.photo.PhotoNotFoundException;
import net.hasagj.backend.exceptions.user.PasswordIsSameException;
import net.hasagj.backend.exceptions.user.UserAlreadyExistsException;
import net.hasagj.backend.exceptions.user.UserNotFoundException;
import net.hasagj.backend.models.Photo;
import net.hasagj.backend.models.User;
import net.hasagj.backend.repositories.PhotoRepository;
import net.hasagj.backend.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final PhotoRepository photoRepository;
    private final PasswordEncoder passwordEncoder;


    public UserService(
            UserRepository userRepository, PhotoRepository photoRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.photoRepository = photoRepository;
        this.passwordEncoder = passwordEncoder;
    }

//    @Transactional
//    public UserDto.SimpleResponse create(UserDto.CreateRequest createRequest) {
//        if (userRepository.existsByUsername(createRequest.username())) {
//            throw new UserAlreadyExistsException("Username must be unique");
//        }
//        if (userRepository.existsByEmail(createRequest.email())) {
//            throw new UserAlreadyExistsException("This email is already in use");
//        }
//        User user = new User(
//                createRequest.username(),
//                createRequest.displayName(),
//                createRequest.email(),
//                passwordEncoder.encode(createRequest.rawPassword()));
//        return UserDto.SimpleResponse.from(userRepository.save(user));
//    }

    @Transactional
    public UserDto.SimpleResponse createFromPending(PendingRegistration pendingRegistration) {
        User user = new User(
                pendingRegistration.username(),
                pendingRegistration.displayName(),
                pendingRegistration.email(),
                pendingRegistration.passwordHash());
        return UserDto.SimpleResponse.from(userRepository.save(user));
    }

    public Page<UserDto.SimpleResponse> getAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserDto.SimpleResponse::from);
    }

    public UserDto.Response get(Long id) {
        return UserDto.Response.from(this.find(id));
    }

    @Transactional
    public UserDto.SimpleResponse update(Long id, UserDto.UpdateRequest updateRequest) {
        User user = this.find(id);
        if (updateRequest.username() != null && !updateRequest.username().equals(user.getUsername())) {
            if (userRepository.existsByUsername(updateRequest.username())) {
                throw new UserAlreadyExistsException("Username must be unique");
            }
            user.setUsername(updateRequest.username());
        }
        if (updateRequest.displayName() != null) user.setDisplayName(updateRequest.displayName());
        if (updateRequest.email() != null && !updateRequest.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updateRequest.email())) {
                throw new UserAlreadyExistsException("This email is already in use");
            }
            user.setEmail(updateRequest.email());
        }
        if (updateRequest.rawPassword() != null) {
            if (passwordEncoder.matches(updateRequest.rawPassword(), user.getPasswordHash())) {
                throw new PasswordIsSameException();
            }
            user.setPasswordHash(passwordEncoder.encode(updateRequest.rawPassword()));
        }
        return UserDto.SimpleResponse.from(user);
    }

    @Transactional
    public UserDto.SimpleResponse delete(Long id) {
        User user = this.find(id);
        userRepository.delete(user);
        return UserDto.SimpleResponse.from(user);
    }

    @Transactional
    public PhotoDto.SimpleResponse addProfileImage(Long id, Long photoId) {
        User user = this.find(id);
        Photo photo =
                photoRepository.findByIdAndUserId(photoId, id).orElseThrow(() -> new PhotoNotFoundException(photoId));
        if (user.getProfileImage() != null && !user.removeProfileImage(photo))
            throw new PhotoNotFoundException(photoId);
        user.addProfileImage(photo);
        return PhotoDto.SimpleResponse.from(photo);
    }

    @Transactional
    public PhotoDto.SimpleResponse removeProfileImage(Long id, Long photoId) {
        User user = this.find(id);
        Photo photo =
                photoRepository.findByIdAndUserId(photoId, id).orElseThrow(() -> new PhotoNotFoundException(photoId));
        if (!user.removeProfileImage(photo)) throw new PhotoNotFoundException(photoId);
        return PhotoDto.SimpleResponse.from(photo);
    }

    private User find(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }
}
