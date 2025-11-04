package com.example.mobileFix.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.mobileFix.dto.UserDTO;
import com.example.mobileFix.exception.BusinessException;
import com.example.mobileFix.exception.ResourceNotFoundException;
import com.example.mobileFix.model.User;
import com.example.mobileFix.model.enums.Role;
import com.example.mobileFix.repository.UserRepository;

/**
 * Service layer for User management.
 * Contains business logic for user operations.
 */
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Get all users with pagination.
     */
    public Page<UserDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    /**
     * Get users by role.
     */
    public Page<UserDTO> getUsersByRole(Role role, Pageable pageable) {
        // For simplicity, fetch all and filter - in production use query with pagination
        java.util.List<UserDTO> userDTOs = userRepository.findByRole(role).stream()
                .map(this::convertToDTO)
                .toList();
        
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), userDTOs.size());
        
        return new org.springframework.data.domain.PageImpl<>(
                userDTOs.subList(start, end),
                pageable,
                userDTOs.size()
        );
    }

    /**
     * Get user by ID.
     */
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        return convertToDTO(user);
    }

    /**
     * Get user by username.
     */
    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        return convertToDTO(user);
    }

    /**
     * Create a new user.
     * 
     * @param userDTO User data
     * @return Created UserDTO
     * @throws BusinessException if username already exists
     */
    public UserDTO createUser(UserDTO userDTO) {
        // Check for duplicate username
        if (userRepository.findByUsername(userDTO.getUsername()).isPresent()) {
            throw new BusinessException("Username already exists: " + userDTO.getUsername());
        }

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setRole(Role.valueOf(userDTO.getRole()));
        user.setFullName(userDTO.getFullName());
        user.setEmail(userDTO.getEmail());
        user.setEnabled(true);

        User savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }

    /**
     * Update an existing user.
     */
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        user.setFullName(userDTO.getFullName());
        user.setEmail(userDTO.getEmail());
        user.setEnabled(userDTO.getEnabled() != null ? userDTO.getEnabled() : true);

        User updatedUser = userRepository.save(user);
        return convertToDTO(updatedUser);
    }

    /**
     * Delete a user.
     */
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        userRepository.delete(user);
    }

    /**
     * Convert User entity to UserDTO (without password).
     */
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getRole().toString(),
                user.getFullName(),
                user.getEmail(),
                user.getEnabled()
        );
    }
}
