package com.user.userservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.user.userservice.domain.Role;
import com.user.userservice.domain.User;
import com.user.userservice.dto.AuthResponse;
import com.user.userservice.dto.LoginRequest;
import com.user.userservice.dto.RegisterUserRequest;
import com.user.userservice.dto.UserResponse;
import com.user.userservice.exception.InvalidCredentialsException;
import com.user.userservice.exception.UserAlreadyExistsException;
import com.user.userservice.repository.UserRepository;
import com.user.userservice.security.JwtService;
import com.user.userservice.security.UserPrincipal;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtService jwtService;

	@Mock
	private AuthenticationManager authenticationManager;

	private UserService userService;

	@BeforeEach
	void setUp() {
		userService = new UserService(userRepository, passwordEncoder, jwtService, authenticationManager);
	}

	@Test
	void register_shouldEncodePasswordAndSaveUser() {
		RegisterUserRequest request = new RegisterUserRequest("Jane Doe", "jane@example.com", "password123",
				"Acme Inc.", Role.VENDOR);

		when(userRepository.existsByEmail(request.email())).thenReturn(false);
		when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");

		User savedUser = User.builder()
				.id(1L)
				.name(request.name())
				.email(request.email())
				.password("encoded-password")
				.organizationName(request.organizationName())
				.role(request.role())
				.build();
		when(userRepository.save(any(User.class))).thenReturn(savedUser);

		UserResponse response = userService.register(request);

		assertThat(response.id()).isEqualTo(1L);
		assertThat(response.email()).isEqualTo(request.email());
		assertThat(response.role()).isEqualTo(Role.VENDOR);

		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(userCaptor.capture());
		assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded-password");
		verify(passwordEncoder).encode(request.password());
	}

	@Test
	void register_shouldThrowWhenEmailExists() {
		RegisterUserRequest request = new RegisterUserRequest("Jane Doe", "jane@example.com", "password123",
				"Acme Inc.", Role.VENDOR);
		when(userRepository.existsByEmail(request.email())).thenReturn(true);

		assertThatThrownBy(() -> userService.register(request))
				.isInstanceOf(UserAlreadyExistsException.class)
				.hasMessageContaining(request.email());
	}

	@Test
	void login_shouldReturnTokenWhenCredentialsValid() {
		LoginRequest request = new LoginRequest("jane@example.com", "password123");
		User user = User.builder()
				.id(5L)
				.name("Jane Doe")
				.email(request.email())
				.password("encoded-password")
				.organizationName("Acme Inc.")
				.role(Role.VENDOR)
				.build();

		Authentication authentication = mock(Authentication.class);
		when(authentication.getPrincipal()).thenReturn(new UserPrincipal(user));
		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenReturn(authentication);
		when(jwtService.generateAccessToken(user)).thenReturn("access-token");
		when(jwtService.generateRefreshToken(user)).thenReturn("refresh-token");

		AuthResponse response = userService.login(request);

		assertThat(response.accessToken()).isEqualTo("access-token");
		assertThat(response.refreshToken()).isEqualTo("refresh-token");
		assertThat(response.user().id()).isEqualTo(5L);
		assertThat(response.user().role()).isEqualTo(Role.VENDOR);
	}

	@Test
	void login_shouldThrowInvalidCredentialsWhenAuthenticationFails() {
		LoginRequest request = new LoginRequest("jane@example.com", "wrong");
		when(authenticationManager.authenticate(any()))
				.thenThrow(new BadCredentialsException("Bad credentials"));

		assertThatThrownBy(() -> userService.login(request))
				.isInstanceOf(InvalidCredentialsException.class);
	}
}
