package com.springboot.services;

import com.springboot.dtos.ChangePasswordDto;
import com.springboot.dtos.RegisterUserRequest;
import com.springboot.dtos.UpdateUserRequest;
import com.springboot.dtos.UserDto;
import com.springboot.entities.Role;
import com.springboot.exceptions.DuplicateUserFoundException;
import com.springboot.mappers.UserMapper;
import com.springboot.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@AllArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserDto createUser(RegisterUserRequest data) {
        if(userRepository.existsByEmail(data.getEmail())) {
            throw new DuplicateUserFoundException();
        }

        var user = userMapper.toEntity(data);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);

        return userMapper.toDto(user);
    }

    public Iterable<UserDto> getAllUsersAndSortBy(String sortBy) {
        if(!Set.of("name", "email").contains(sortBy))
            sortBy = "name";

        return userRepository
                .findAll(Sort.by(sortBy))
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    public UserDto getUser(Long userId) {
        var user = userRepository
                .findById(userId)
                .orElse(null);

        if(user == null)
            throw new UsernameNotFoundException("User not found with ID: " + userId);

        return userMapper.toDto(user);
    }

    public UserDto updateUser(Long userId, UpdateUserRequest request) {
        var user = userRepository.findById(userId).orElse(null);
        if(user == null)
            throw new UsernameNotFoundException("User not found with ID: " + userId);

        userMapper.update(request, user);
        userRepository.save(user);

        return userMapper.toDto(user);
    }

    public void deleteUser(Long userId) {
        var user = userRepository.findById(userId).orElse(null);
        if(user == null)
            throw new UsernameNotFoundException("User not found with ID: " + userId);

        userRepository.deleteById(userId);
    }

    public void updatePassword(Long userId, ChangePasswordDto passwordRequest) {
        var user = userRepository.findById(userId).orElse(null);
        if(user == null)
            throw new UsernameNotFoundException("User not found with ID: " + userId);

        if(!user.getPassword().equals(passwordRequest.getOldPassword()))
            throw new BadCredentialsException("Old password is incorrect");

        user.setPassword(passwordRequest.getNewPassword());
        userRepository.save(user);
    }

    public UserDto getUserByEmail(String email) {
        var user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        return userMapper.toDto(user);
    }
}
