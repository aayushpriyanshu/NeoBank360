package com.neobank.service;

import com.neobank.dto.RegisterRequest;
import com.neobank.dto.UserResponse;
import com.neobank.entity.User;
import com.neobank.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private RegisterRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new RegisterRequest(
            "John Doe",
            "john@neobank.in",
            "SecurePass@123",
            "SecurePass@123"
        );
    }

    @Test
    void testRegisterSuccessfully() {
        // Arrange
        when(userRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(validRequest.getPassword())).thenReturn("hashed_password");
        
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(validRequest.getEmail());
        savedUser.setFullName(validRequest.getFullName());
        savedUser.setPasswordHash("hashed_password");
        savedUser.setRole(User.Role.CUSTOMER);
        savedUser.setIsActive(true);
        
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        UserResponse response = userService.register(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(validRequest.getEmail(), response.getEmail());
        assertEquals(validRequest.getFullName(), response.getFullName());
        assertEquals("CUSTOMER", response.getRole());
//        assertTrue(response.getIsActive());
        
        // Verify interactions
        verify(userRepository, times(1)).existsByEmail(validRequest.getEmail());
        verify(passwordEncoder, times(1)).encode(validRequest.getPassword());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterWithDuplicateEmail() {
        // Arrange
        when(userRepository.existsByEmail(validRequest.getEmail())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> userService.register(validRequest)
        );
        
        assertTrue(exception.getMessage().contains("already registered"));
        verify(userRepository, times(1)).existsByEmail(validRequest.getEmail());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testRegisterWithPasswordMismatch() {
        // Arrange
        RegisterRequest mismatchRequest = new RegisterRequest(
            "John Doe",
            "john@neobank.in",
            "SecurePass@123",
            "DifferentPass@456"
        );

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> userService.register(mismatchRequest)
        );
        
        assertTrue(exception.getMessage().contains("do not match"));
        verify(userRepository, never()).existsByEmail(any());
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testFindByEmailSuccessfully() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setEmail("john@neobank.in");
        user.setFullName("John Doe");
        
        when(userRepository.findByEmail("john@neobank.in")).thenReturn(java.util.Optional.of(user));

        // Act
        User foundUser = userService.findByEmail("john@neobank.in");

        // Assert
        assertNotNull(foundUser);
        assertEquals(1L, foundUser.getId());
        assertEquals("john@neobank.in", foundUser.getEmail());
        verify(userRepository, times(1)).findByEmail("john@neobank.in");
    }

    @Test
    void testFindByEmailNotFound() {
        // Arrange
        when(userRepository.findByEmail("notfound@neobank.in")).thenReturn(java.util.Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> userService.findByEmail("notfound@neobank.in")
        );
        
        assertTrue(exception.getMessage().contains("not found"));
        verify(userRepository, times(1)).findByEmail("notfound@neobank.in");
    }
}
