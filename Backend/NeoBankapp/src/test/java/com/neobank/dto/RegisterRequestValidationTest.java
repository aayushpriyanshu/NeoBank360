package com.neobank.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RegisterRequestValidationTest {

    @Autowired
    private Validator validator;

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
    void testValidRegistrationRequest() {
        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testBlankFullName() {
        // Arrange
        validRequest.setFullName("");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("fullName")));
    }

    @Test
    void testShortFullName() {
        // Arrange
        validRequest.setFullName("Jo");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("fullName")));
    }

    @Test
    void testInvalidEmail() {
        // Arrange
        validRequest.setEmail("invalid-email");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void testBlankEmail() {
        // Arrange
        validRequest.setEmail("");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    void testShortPassword() {
        // Arrange
        validRequest.setPassword("Short@1");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testPasswordWithoutUppercase() {
        // Arrange
        validRequest.setPassword("lowercase@123");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testPasswordWithoutLowercase() {
        // Arrange
        validRequest.setPassword("UPPERCASE@123");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testPasswordWithoutDigit() {
        // Arrange
        validRequest.setPassword("NoDigits@here");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testPasswordWithoutSpecialChar() {
        // Arrange
        validRequest.setPassword("NoSpecial123");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testBlankPassword() {
        // Arrange
        validRequest.setPassword("");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("password")));
    }

    @Test
    void testBlankConfirmPassword() {
        // Arrange
        validRequest.setConfirmPassword("");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("confirmPassword")));
    }

    @Test
    void testPasswordWithSpecialCharHash() {
        // Arrange
        validRequest.setPassword("Secure@Pass#123");
        validRequest.setConfirmPassword("Secure@Pass#123");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertTrue(violations.isEmpty());
    }

    @Test
    void testPasswordWithSpecialCharParen() {
        // Arrange
        validRequest.setPassword("Secure(Pass)123");
        validRequest.setConfirmPassword("Secure(Pass)123");

        // Act
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(validRequest);

        // Assert
        assertTrue(violations.isEmpty());
    }
}
