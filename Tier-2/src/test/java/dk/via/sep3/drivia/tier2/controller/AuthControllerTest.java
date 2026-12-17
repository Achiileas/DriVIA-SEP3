
package dk.via.sep3.drivia.tier2.controller;

import dk.via.sep3.drivia.tier2.dto.request.RegisterRequest;
import dk.via.sep3.drivia.tier2.dto.request.LoginRequest;
import dk.via.sep3.drivia.tier2.dto.response.AuthResponse;
import dk.via.sep3.drivia.tier2.service.AuthService;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

  @Mock
  private AuthService authService;

  private MockMvc mockMvc;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  void setUp() {
    AuthController controller = new AuthController(authService);

    mockMvc = MockMvcBuilders
        .standaloneSetup(controller)
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
  }

  private AuthResponse createAuthResponse() {
    return new AuthResponse(
        1,
        "Test User",
        "test@example.com",
        "CUSTOMER",
        "test-jwt-token"
    );
  }

  @Test
  void registerReturnsCreatedWhenRegistrationIsSuccessful()
      throws Exception {

    RegisterRequest request = new RegisterRequest(
        "Test User",
        "test@example.com",
        "password123",
        "123456789"
    );

    when(authService.register(request))
        .thenReturn(createAuthResponse());

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.userId").value(1))
        .andExpect(jsonPath("$.name").value("Test User"))
        .andExpect(jsonPath("$.email").value("test@example.com"))
        .andExpect(jsonPath("$.role").value("CUSTOMER"))
        .andExpect(jsonPath("$.token").value("test-jwt-token"));

    verify(authService).register(request);
  }

  @Test
  void loginReturnsOkWhenLoginIsSuccessful()
      throws Exception {

    LoginRequest request = new LoginRequest(
        "test@example.com",
        "password123"
    );

    when(authService.login(request))
        .thenReturn(createAuthResponse());

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.userId").value(1))
        .andExpect(jsonPath("$.email").value("test@example.com"))
        .andExpect(jsonPath("$.token").value("test-jwt-token"));

    verify(authService).login(request);
  }

  @Test
  void registerReturnsConflictWhenEmailAlreadyExists()
      throws Exception {

    RegisterRequest request = new RegisterRequest(
        "Test User",
        "test@example.com",
        "password123",
        "123456789"
    );

    when(authService.register(request))
        .thenThrow(new StatusRuntimeException(Status.ALREADY_EXISTS));

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").exists());

    verify(authService).register(request);
  }

  @Test
  void loginReturnsUnauthorizedWhenCredentialsAreInvalid()
      throws Exception {

    LoginRequest request = new LoginRequest(
        "test@example.com",
        "wrong-password"
    );

    when(authService.login(request))
        .thenThrow(new StatusRuntimeException(Status.UNAUTHENTICATED));

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.message").exists());

    verify(authService).login(request);
  }

  @Test
  void loginReturnsServiceUnavailableWhenTier3IsUnavailable()
      throws Exception {

    LoginRequest request = new LoginRequest(
        "test@example.com",
        "password123"
    );

    when(authService.login(request))
        .thenThrow(new StatusRuntimeException(Status.UNAVAILABLE));

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.message").exists());

    verify(authService).login(request);
  }

  @Test
  void registerReturnsBadRequestWhenNameIsMissing() throws Exception {

    String invalidRequest = """
            {
                "name": "",
                "email": "test@example.com",
                "password": "password123",
                "phoneNumber": "123456789"
            }
            """;

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Name is required"));

    verifyNoInteractions(authService);
  }

  @Test
  void loginReturnsBadRequestWhenEmailIsInvalid() throws Exception {

    String invalidRequest = """
            {
                "email": "invalid-email",
                "password": "password123"
            }
            """;

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidRequest))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Email must be valid"));

    verifyNoInteractions(authService);
  }
}
