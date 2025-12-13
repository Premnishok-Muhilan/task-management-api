package com.taskmanager.service;

import com.taskmanager.dto.UserDto;
import com.taskmanager.dto.UserSearchDto;
import com.taskmanager.dto.UserUpdateRequest;
import com.taskmanager.entity.User;
import com.taskmanager.enums.Role;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.exception.UnauthorizedException;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findByUsername(userPrincipal.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public UserDto getCurrentUserDto() {
        User user = getCurrentUser();
        return mapToDto(user);
    }

    @Cacheable(value = "users", key = "#id")
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToDto(user);
    }

    public UserDto getCurrentUserProfile() {
        User user = getCurrentUser();
        return mapToDto(user);
    }

    /**
     * Get all users - ADMIN ONLY
     */
    public List<UserDto> getAllUsers() {
        User currentUser = getCurrentUser();

        // Double-check admin role (controller already has @PreAuthorize)
        if (currentUser.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Admin access required");
        }

        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Search users by username or email - returns lightweight DTO
     */
    public List<UserSearchDto> searchUsers(String searchTerm) {
        return userRepository.findAll().stream()
                .filter(u -> u.getUsername().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        (u.getEmail() != null && u.getEmail().toLowerCase().contains(searchTerm.toLowerCase())))
                .map(this::mapToSearchDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "users", key = "#result.id")
    public UserDto updateProfile(UserUpdateRequest request) {
        User user = getCurrentUser();

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            if (!user.getEmail().equals(request.getEmail()) &&
                    userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Email already in use");
            }
            user.setEmail(request.getEmail());
        }
        if (request.getProfilePicture() != null) {
            user.setProfilePicture(request.getProfilePicture());
        }

        user = userRepository.save(user);
        return mapToDto(user);
    }

    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .profilePicture(user.getProfilePicture())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private UserSearchDto mapToSearchDto(User user) {
        return UserSearchDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .build();
    }
}