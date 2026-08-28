package slayboiy.Task_Management.System.user;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import slayboiy.Task_Management.System.user.dto.UpdateProfileRequest;
import slayboiy.Task_Management.System.user.dto.UserDto;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserRepository userRepository;
    private final UserService userService;
    private static final Logger log =  LoggerFactory.getLogger(UserController.class);

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping
    public List<UserDto> getAllUsers() {
        log.info("Called getAllUsers");
        return userRepository.findAll().stream()
                .map(UserDto::from)
                .collect(Collectors.toList());
    }

    @GetMapping("/me")
    public UserDto getCurrentUser(@AuthenticationPrincipal UserEntity currentUser) {
        return UserDto.from(currentUser);
    }

    @PutMapping("/me")
    public UserDto updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called updateProfile by user={}", currentUser.getEmail());
        return UserDto.from(userService.updateProfile(currentUser.getId(), request));
    }

    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserDto uploadAvatar(
            @RequestPart("avatar") MultipartFile avatar,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        log.info("Called uploadAvatar by user={}", currentUser.getEmail());
        return UserDto.from(userService.updateAvatar(currentUser.getId(), avatar));
    }

    @DeleteMapping("/me/avatar")
    public UserDto deleteAvatar(@AuthenticationPrincipal UserEntity currentUser) {
        log.info("Called deleteAvatar by user={}", currentUser.getEmail());
        return UserDto.from(userService.deleteAvatar(currentUser.getId()));
    }

    @GetMapping("/{id}/avatar")
    public ResponseEntity<byte[]> getAvatar(@PathVariable Long id) {
        log.info("Called getAvatar");
        UserEntity user = userService.getUserWithAvatar(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(user.getAvatarContentType()))
                .cacheControl(CacheControl.noCache())
                .body(user.getAvatar());
    }
}
