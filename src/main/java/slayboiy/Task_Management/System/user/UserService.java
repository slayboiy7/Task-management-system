package slayboiy.Task_Management.System.user;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import slayboiy.Task_Management.System.user.dto.UpdateProfileRequest;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;

@Service
public class UserService {

    private static final long MAX_AVATAR_SIZE = 5 * 1024 * 1024;
    private static final Set<String> ALLOWED_AVATAR_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserEntity updateProfile(Long userId, UpdateProfileRequest request) {
        UserEntity user = getUser(userId);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        return userRepository.save(user);
    }

    @Transactional
    public UserEntity updateAvatar(Long userId, MultipartFile avatar) {
        validateAvatar(avatar);
        UserEntity user = getUser(userId);

        try {
            user.setAvatar(avatar.getBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the uploaded image.", e);
        }

        user.setAvatarContentType(avatar.getContentType());
        user.setAvatarUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Transactional
    public UserEntity deleteAvatar(Long userId) {
        UserEntity user = getUser(userId);
        user.setAvatar(null);
        user.setAvatarContentType(null);
        user.setAvatarUpdatedAt(null);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserEntity getUserWithAvatar(Long userId) {
        UserEntity user = getUser(userId);
        if (user.getAvatar() == null || user.getAvatarContentType() == null) {
            throw new EntityNotFoundException("Avatar not found for user: " + userId);
        }
        return user;
    }

    private UserEntity getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
    }

    private void validateAvatar(MultipartFile avatar) {
        if (avatar.isEmpty()) {
            throw new IllegalArgumentException("Avatar file must not be empty.");
        }
        if (avatar.getSize() > MAX_AVATAR_SIZE) {
            throw new IllegalArgumentException("Avatar file must be 5 MB or smaller.");
        }
        if (!ALLOWED_AVATAR_TYPES.contains(avatar.getContentType())) {
            throw new IllegalArgumentException("Avatar must be a JPEG, PNG, or WebP image.");
        }
    }
}
