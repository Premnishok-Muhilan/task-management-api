package com.taskmanager.controller;

import com.taskmanager.dto.UserDto;
import com.taskmanager.dto.UserSearchDto;
import com.taskmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        UserDto user = userService.getCurrentUserDto();
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable String id) {
        // FIXED: Better null/invalid ID handling
        try {
            Long userId = Long.parseLong(id);
            if (userId == null || userId <= 0) {
                return ResponseEntity.badRequest().build();
            }
            UserDto user = userService.getUserById(userId);
            return ResponseEntity.ok(user);
        } catch (NumberFormatException e) {
            // Return 400 Bad Request for invalid ID format (including "null")
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserSearchDto>> searchUsers(@RequestParam String query) {
        List<UserSearchDto> users = userService.searchUsers(query);
        return ResponseEntity.ok(users);
    }
}