package com.springboot.controllers;

import com.springboot.dtos.ChangePasswordDto;
import com.springboot.dtos.RegisterUserRequest;
import com.springboot.dtos.UpdateUserRequest;
import com.springboot.dtos.UserDto;
import com.springboot.mappers.UserMapper;
import com.springboot.repositories.UserRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @GetMapping
    public Iterable<UserDto> getAllUsers(
            @RequestParam(required = false, defaultValue = "", name = "sort") String sortBy
    ) {
        if(!Set.of("name", "email").contains(sortBy))
            sortBy = "name";

        return userRepository
                .findAll(Sort.by(sortBy))
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable(name = "id") Long id) {
        var user = userRepository
                .findById(id)
                .orElse(null);

        if(user == null)
            return ResponseEntity
                    .notFound()
                    .build();

        return ResponseEntity
                .ok(userMapper.toDto(user));
    }

    @PostMapping
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterUserRequest data,
            UriComponentsBuilder uriBuilder
    ) {
        if(userRepository.existsByEmail(data.getEmail())) {
            return ResponseEntity.badRequest().body(
                    Map.of("email", "Email already registered")
            );
        }

        var user = userMapper.toEntity(data);
        userRepository.save(user);

        uriBuilder
                .path("/users/{id}")
                .buildAndExpand(user.getId())
                .toUri();

        return ResponseEntity.created(uriBuilder.build().toUri())
                .body(userMapper.toDto(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @RequestBody UpdateUserRequest request,
            @PathVariable(name = "id") Long id
    ) {
        var user = userRepository.findById(id).orElse(null);
        if(user == null)
            return ResponseEntity.notFound().build();

        userMapper.update(request, user);
        userRepository.save(user);

        return ResponseEntity.ok(userMapper.toDto(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        var user = userRepository.findById(id).orElse(null);
        if(user == null)
            return ResponseEntity.notFound().build();

        userRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> updatePassword(
            @PathVariable Long id,
            @RequestBody ChangePasswordDto updateRequest
    ) {
        var user = userRepository.findById(id).orElse(null);
        if(user == null)
            return ResponseEntity.notFound().build();

        if(!user.getPassword().equals(updateRequest.getOldPassword()))
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

        user.setPassword(updateRequest.getNewPassword());
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }
}
