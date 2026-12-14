package org.chess.service;

import org.chess.controller.dtoRequests.JoinRequest;
import org.chess.controller.dtoRequests.LoginRequest;
import org.chess.exception.InvalidLoginException;
import org.chess.exception.UsernameTakenException;
import org.chess.interfaces.PlayerRepository;
import org.chess.model.Credentials;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String USERNAME = "Naruto";
    private static final String PASSWORD = "secret123";
    private static final String PASSWORD_HASH = new BCryptPasswordEncoder().encode(PASSWORD);
    private static final LocalDate BIRTH_DATE = LocalDate.of(2004, 5, 17);

    @Mock
    private PlayerRepository playerRepository;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(playerRepository);
    }

    // join

    @Test
    void join_withValidData_savesPlayerWithHashedPassword() {
        // Arrange
        JoinRequest request = new JoinRequest(USERNAME, PASSWORD, BIRTH_DATE);
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        when(playerRepository.existsByUsername(USERNAME)).thenReturn(false);

        // Act
        authService.join(request);

        // Assert
        verify(playerRepository).insert(eq(USERNAME), eq(LocalDate.now()), hashCaptor.capture(), eq(BIRTH_DATE));
        assertNotEquals(PASSWORD, hashCaptor.getValue());
        assertTrue(new BCryptPasswordEncoder().matches(PASSWORD, hashCaptor.getValue()));
    }

    @Test
    void join_withTakenUsername_throwsUsernameTakenException() {
        // Arrange
        JoinRequest request = new JoinRequest(USERNAME, PASSWORD, BIRTH_DATE);
        when(playerRepository.existsByUsername(USERNAME)).thenReturn(true);

        // Act
        Executable join = () -> authService.join(request);

        // Assert
        assertThrows(UsernameTakenException.class, join);
        verify(playerRepository, never()).insert(any(), any(), any(), any());
    }

    @Test
    void join_withTooShortUsername_throwsException() {
        // Arrange
        JoinRequest request = new JoinRequest("ab", PASSWORD, BIRTH_DATE);

        // Act
        Executable join = () -> authService.join(request);

        // Assert
        assertThrows(IllegalArgumentException.class, join);
        verifyNoInteractions(playerRepository);
    }

    @Test
    void join_withTooShortPassword_throwsException() {
        // Arrange
        JoinRequest request = new JoinRequest(USERNAME, "short1", BIRTH_DATE);

        // Act
        Executable join = () -> authService.join(request);

        // Assert
        assertThrows(IllegalArgumentException.class, join);
        verifyNoInteractions(playerRepository);
    }

    @Test
    void join_withBirthDateInFuture_throwsException() {
        // Arrange
        JoinRequest request = new JoinRequest(USERNAME, PASSWORD, LocalDate.now().plusDays(1));

        // Act
        Executable join = () -> authService.join(request);

        // Assert
        assertThrows(IllegalArgumentException.class, join);
        verifyNoInteractions(playerRepository);
    }

    @Test
    void join_withoutBirthDate_throwsException() {
        // Arrange
        JoinRequest request = new JoinRequest(USERNAME, PASSWORD, null);

        // Act
        Executable join = () -> authService.join(request);

        // Assert
        assertThrows(IllegalArgumentException.class, join);
        verifyNoInteractions(playerRepository);
    }

    // login

    @Test
    void login_withCorrectPassword_returnsStoredUsername() {
        // Arrange
        LoginRequest request = new LoginRequest("naruto", PASSWORD);
        when(playerRepository.findCredentialsByUsername("naruto"))
                .thenReturn(Optional.of(new Credentials(USERNAME, PASSWORD_HASH)));

        // Act
        String username = authService.login(request);

        // Assert
        assertEquals(USERNAME, username);
    }

    @Test
    void login_withWrongPassword_throwsInvalidLoginException() {
        // Arrange
        LoginRequest request = new LoginRequest(USERNAME, "wrongPassword");
        when(playerRepository.findCredentialsByUsername(USERNAME))
                .thenReturn(Optional.of(new Credentials(USERNAME, PASSWORD_HASH)));

        // Act
        Executable login = () -> authService.login(request);

        // Assert
        assertThrows(InvalidLoginException.class, login);
    }

    @Test
    void login_withUnknownUsername_throwsInvalidLoginException() {
        // Arrange
        LoginRequest request = new LoginRequest("Nobody", PASSWORD);
        when(playerRepository.findCredentialsByUsername("Nobody")).thenReturn(Optional.empty());

        // Act
        Executable login = () -> authService.login(request);

        // Assert
        assertThrows(InvalidLoginException.class, login);
    }

    @Test
    void login_withAccountWithoutPassword_throwsInvalidLoginException() {
        // Arrange
        LoginRequest request = new LoginRequest("OldPlayer", PASSWORD);
        when(playerRepository.findCredentialsByUsername("OldPlayer"))
                .thenReturn(Optional.of(new Credentials("OldPlayer", null)));

        // Act
        Executable login = () -> authService.login(request);

        // Assert
        assertThrows(InvalidLoginException.class, login);
    }

    @Test
    void login_withoutPassword_throwsInvalidLoginException() {
        // Arrange
        LoginRequest request = new LoginRequest(USERNAME, null);

        // Act
        Executable login = () -> authService.login(request);

        // Assert
        assertThrows(InvalidLoginException.class, login);
        verifyNoInteractions(playerRepository);
    }

    // join and login together

    @Test
    void join_thenLoginWithSamePassword_returnsUsername() {
        // Arrange: join once, catch the hash it stored, and hand that same hash back at login
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        when(playerRepository.existsByUsername(USERNAME)).thenReturn(false);
        authService.join(new JoinRequest(USERNAME, PASSWORD, BIRTH_DATE));
        verify(playerRepository).insert(eq(USERNAME), eq(LocalDate.now()), hashCaptor.capture(), eq(BIRTH_DATE));
        when(playerRepository.findCredentialsByUsername(USERNAME))
                .thenReturn(Optional.of(new Credentials(USERNAME, hashCaptor.getValue())));
        LoginRequest request = new LoginRequest(USERNAME, PASSWORD);

        // Act
        String username = authService.login(request);

        // Assert
        assertEquals(USERNAME, username);
    }

    @Test
    void join_thenLoginWithWrongPassword_throwsInvalidLoginException() {
        // Arrange
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        when(playerRepository.existsByUsername(USERNAME)).thenReturn(false);
        authService.join(new JoinRequest(USERNAME, PASSWORD, BIRTH_DATE));
        verify(playerRepository).insert(eq(USERNAME), eq(LocalDate.now()), hashCaptor.capture(), eq(BIRTH_DATE));
        when(playerRepository.findCredentialsByUsername(USERNAME))
                .thenReturn(Optional.of(new Credentials(USERNAME, hashCaptor.getValue())));
        LoginRequest request = new LoginRequest(USERNAME, "wrongPassword");

        // Act
        Executable login = () -> authService.login(request);

        // Assert
        assertThrows(InvalidLoginException.class, login);
    }
}