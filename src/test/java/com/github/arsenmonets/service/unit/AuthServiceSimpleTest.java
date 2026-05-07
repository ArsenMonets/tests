package com.github.arsenmonets.service.unit;

import com.github.arsenmonets.dao.UserDAO;
import com.github.arsenmonets.models.User;
import com.github.arsenmonets.service.AuthService;
import com.github.arsenmonets.util.PasswordUtil;
import com.github.arsenmonets.exception.AuthenticationException;
import org.junit.jupiter.api.*;
import org.mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceSimpleTest {
    @Mock
    private UserDAO userDAO;
    @Mock
    private PasswordUtil passwordUtil;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(passwordUtil, userDAO);
    }

    @Test
    void loginSuccess() {
        User user = new User("admin", "hash", "Seller");
        when(userDAO.findByUsername("admin")).thenReturn(user);
        when(passwordUtil.checkPassword("123", "hash")).thenReturn(true);
        assertNotNull(authService.login("admin", "123"));
    }

    @Test
    void registerSuccess() {
        when(userDAO.findByUsername("new")).thenReturn(null);
        when(userDAO.save(any())).thenReturn(true);
        assertTrue(authService.register("new", "p", "Customer"));
    }

    @Test
    void loginUsernameBoundaries() {
        assertThrows(AuthenticationException.class, () -> authService.login(null, "p"));
        assertThrows(AuthenticationException.class, () -> authService.login("", "p"));
        assertThrows(AuthenticationException.class, () -> authService.login("   ", "p"));
    }

    @Test
    void loginPasswordBoundaries() {
        assertThrows(AuthenticationException.class, () -> authService.login("user", null));
        assertThrows(AuthenticationException.class, () -> authService.login("user", ""));
    }

    @Test
    void registerUsernameBoundaries() {
        assertThrows(IllegalArgumentException.class, () -> authService.register(null, "p", "Customer"));
        assertThrows(IllegalArgumentException.class, () -> authService.register("  ", "p", "Customer"));
    }

    @Test
    void registerRoleBoundaries() {
        assertThrows(IllegalArgumentException.class, () -> authService.register("u", "p", null));
        assertThrows(IllegalArgumentException.class, () -> authService.register("u", "p", "Admin"));
    }

    @Test
    void longDataBoundary() {
        String longName = "a".repeat(255);
        when(userDAO.findByUsername(any())).thenReturn(null);
        when(userDAO.save(any())).thenReturn(true);
        assertTrue(authService.register(longName, "pass", "Seller"));
    }

    @Test
    void loginWrongPassword() {
        when(userDAO.findByUsername("u")).thenReturn(new User("u", "h", "C"));
        when(passwordUtil.checkPassword("wrong", "h")).thenReturn(false);
        assertThrows(AuthenticationException.class, () -> authService.login("u", "wrong"));
    }

    @Test
    void verifyHashingInteraction() {
        when(userDAO.findByUsername("u")).thenReturn(null);
        authService.register("u", "plain", "Customer");
        verify(passwordUtil).hashPassword("plain");
    }
}