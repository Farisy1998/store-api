package com.springboot.controllers;

import com.springboot.dtos.*;
import com.springboot.exceptions.DuplicateUserFoundException;
import com.springboot.services.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterUserRequest data,
            UriComponentsBuilder uriBuilder
    ) {
        var userDto = userService.createUser(data);

        uriBuilder
                .path("/users/{id}")
                .buildAndExpand(userDto.getId())
                .toUri();
        return ResponseEntity.created(uriBuilder.build().toUri())
                .body(userDto);
    }

    @GetMapping
    public ResponseEntity<Iterable<UserDto>> getAllUsers(
            @RequestParam(required = false, defaultValue = "", name = "sort") String sortBy
    ) {
        var sortedUsers = userService.getAllUsersAndSortBy(sortBy);
        return ResponseEntity.ok(sortedUsers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable(name = "id") Long id) {
        var userDto = userService.getUser(id);
        return ResponseEntity.ok(userDto);
    }


    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @RequestBody UpdateUserRequest request,
            @PathVariable(name = "id") Long id
    ) {
        var userDto = userService.updateUser(id, request);
        return ResponseEntity.ok(userDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> updatePassword(
            @PathVariable Long id,
            @RequestBody ChangePasswordDto updateRequest
    ) {
        userService.updatePassword(id, updateRequest);
        return ResponseEntity.noContent().build();
    }


    @ExceptionHandler(DuplicateUserFoundException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateUserFound() {
        return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(
                Map.of("error", "User with this email already exists")
        );
    }
}
