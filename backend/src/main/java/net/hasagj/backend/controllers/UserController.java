package net.hasagj.backend.controllers;

import jakarta.validation.Valid;
import net.hasagj.backend.dto.PhotoDto;
import net.hasagj.backend.dto.UserDto;
import net.hasagj.backend.services.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserDto.Response getUser(@AuthenticationPrincipal Long userId) {
        return userService.get(userId);
    }

    @PatchMapping
    public UserDto.SimpleResponse updateUser(
            @AuthenticationPrincipal Long userId, @Valid @RequestBody UserDto.UpdateRequest updateRequest) {
        return userService.update(userId, updateRequest);
    }

    @DeleteMapping
    public UserDto.SimpleResponse deleteUser(@AuthenticationPrincipal Long userId) {
        return userService.delete(userId);
    }

    @PostMapping("/avatar/{photoId}")
    public PhotoDto.SimpleResponse addProfileImage(@AuthenticationPrincipal Long userId, @PathVariable Long photoId) {
        return userService.addProfileImage(userId, photoId);
    }

    @DeleteMapping("/avatar/{photoId}")
    public PhotoDto.SimpleResponse deleteProfileImage(@AuthenticationPrincipal Long userId, @PathVariable Long photoId) {
        return userService.removeProfileImage(userId, photoId);
    }
}
