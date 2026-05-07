package com.github.arsenmonets.service.unit;

import com.github.arsenmonets.dao.UserDAO;
import com.github.arsenmonets.models.User;
import com.github.arsenmonets.service.AuthService;
import com.github.arsenmonets.exception.AuthenticationException;
import com.github.arsenmonets.util.PasswordUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceSimpleTest {

    @Mock
    private UserDAO userDAO;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(userDAO);
    }

    // --- HAPPY PATH ---
    @Test
    void testLoginSuccess() {
        try (MockedStatic<PasswordUtil> utils = mockStatic(PasswordUtil.class)) {
            when(userDAO.findByUsername("user")).thenReturn(new User("user", "hash", "Customer"));
            utils.when(() -> PasswordUtil.checkPassword("123", "hash")).thenReturn(true);
            assertNotNull(authService.login("user", "123"));
        }
    }

    // --- NEGATIVE ---
    @Test
    void testLoginUserNotFound() {
        when(userDAO.findByUsername("any")).thenReturn(null);
        assertThrows(AuthenticationException.class, () -> authService.login("any", "p"));
    }

    // --- BOUNDARIES (Межові значення) ---
    @Test
    void testRegisterShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> authService.register("user", "", "Customer"));
    }

    @Test
    void testRegisterVeryLongUsername() {
        String longName = "a".repeat(255);
        when(userDAO.findByUsername(longName)).thenReturn(null);
        when(userDAO.save(any())).thenReturn(true);
        assertTrue(authService.register(longName, "valid_pass", "Customer"));
    }

    @Test
    void testEmptyInputs() {
        assertThrows(IllegalArgumentException.class, () -> authService.register("", "", "Customer"));
    }

    // --- INTERACTIVE (Взаємодія) ---
    @Test
    void testVerifyHashingBeforeSave() {
        try (MockedStatic<PasswordUtil> utils = mockStatic(PasswordUtil.class)) {
            when(userDAO.findByUsername("new")).thenReturn(null);
            utils.when(() -> PasswordUtil.hashPassword("plain")).thenReturn("hashed");
            when(userDAO.save(any())).thenReturn(true);

            authService.register("new", "plain", "Customer");

            utils.verify(() -> PasswordUtil.hashPassword("plain"));
            verify(userDAO).save(any(User.class));
        }
    }

    @Test
    void testVerifyNoPasswordCheckIfUserMissing() {
        try (MockedStatic<PasswordUtil> utils = mockStatic(PasswordUtil.class)) {
            when(userDAO.findByUsername("missing")).thenReturn(null);

            assertThrows(AuthenticationException.class, () -> authService.login("missing", "any"));

            utils.verifyNoInteractions();
        }
    }
}