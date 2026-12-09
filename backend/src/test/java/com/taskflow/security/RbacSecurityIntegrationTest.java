package com.taskflow.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.dto.LoginRequest;
import com.taskflow.dto.RegisterRequest;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import com.taskflow.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RbacSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Test
    void unauthenticatedAccessToAdmin_ShouldReturnUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Authentication required"));
    }

    @Test
    void unauthenticatedAccessToCourses_ShouldReturnUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Authentication required"));
    }

    @Test
    void malformedJwt_ShouldReturnUnauthorizedJson() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Invalid or expired authentication token"));
    }

    @Test
    void expiredJwt_ShouldReturnUnauthorizedJson() throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);
        Instant past = Instant.now().minusSeconds(120);
        String expiredToken = Jwts.builder()
                .subject("student@taskflow.com")
                .claim("role", "STUDENT")
                .issuedAt(Date.from(past.minusSeconds(60)))
                .expiration(Date.from(past))
                .signWith(Keys.hmacShaKeyFor(keyBytes), Jwts.SIG.HS256)
                .compact();

        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Invalid or expired authentication token"));
    }

    @Test
    void deactivatedUserJwt_ShouldReturnUnauthorizedJson() throws Exception {
        String email = "jwt_deactivated_" + System.currentTimeMillis() + "@test.com";
        User user = new User();
        user.setName("Temp Active User");
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("Password123!"));
        user.setRole(Role.STUDENT);
        user.setActive(true);
        user = userRepository.save(user);

        String validToken = jwtService.generateToken(user);
        user.setActive(false);
        userRepository.save(user);

        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Invalid or expired authentication token"));
    }

    @Test
    @WithMockUser(username = "student@taskflow.com", roles = {"STUDENT"})
    void studentAccessToAdminUsers_ShouldBeForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Access denied"));
    }

    @Test
    @WithMockUser(username = "teacher@taskflow.com", roles = {"TEACHER"})
    void teacherAccessToAdminUsers_ShouldBeForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Access denied"));
    }

    @Test
    @WithMockUser(username = "student@taskflow.com", roles = {"STUDENT"})
    void studentAccessToAdminDashboard_ShouldReturnForbiddenNot500() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Access denied"));
    }

    @Test
    @WithMockUser(username = "student@taskflow.com", roles = {"STUDENT"})
    void studentAccessToTeacherDashboard_ShouldReturnForbiddenNot500() throws Exception {
        mockMvc.perform(get("/api/dashboard/teacher"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Access denied"));
    }

    @Test
    @WithMockUser(username = "teacher@taskflow.com", roles = {"TEACHER"})
    void teacherAccessToAdminDashboard_ShouldReturnForbiddenNot500() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Access denied"));
    }

    @Test
    @WithMockUser(username = "teacher@taskflow.com", roles = {"TEACHER"})
    void teacherAccessToTeacherDashboard_ShouldBeOk() throws Exception {
        mockMvc.perform(get("/api/dashboard/teacher"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClasses").exists());
    }

    @Test
    @WithMockUser(username = "admin@taskflow.com", roles = {"ADMIN"})
    void adminAccessToAdminDashboard_ShouldBeOk() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").exists());
    }

    @Test
    void validJwtAccessToProtectedEndpoint_ShouldBeOk() throws Exception {
        String email = "jwt_active_" + System.currentTimeMillis() + "@test.com";
        User user = new User();
        user.setName("Active JWT User");
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("Password123!"));
        user.setRole(Role.STUDENT);
        user.setActive(true);
        user = userRepository.save(user);

        String validToken = jwtService.generateToken(user);
        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void anonymousAuthenticationToken_ShouldBeRejectedBySecurityUtils() {
        AnonymousAuthenticationToken anon = new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        assertFalse(SecurityUtils.isAuthenticated(anon));

        try {
            SecurityContextHolder.getContext().setAuthentication(anon);
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    SecurityUtils::requireAuthenticatedEmail);
            assertEquals(401, ex.getStatusCode().value());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    @WithMockUser(username = "admin@taskflow.com", roles = {"ADMIN"})
    void adminAccessToAdminUsers_ShouldBeOk() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk());
    }

    @Test
    void publicRegistrationAsAdmin_ShouldBeRejected() throws Exception {
        RegisterRequest req = new RegisterRequest("Evil Admin", "evil@admin.com", "Password123!", "ADMIN");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void publicRegistrationAsStudent_ShouldSucceed() throws Exception {
        String email = "newstudent_" + System.currentTimeMillis() + "@test.com";
        RegisterRequest req = new RegisterRequest("New Student", email, "Password123!", "STUDENT");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").exists());
    }

    @Test
    void deactivatedUserLogin_ShouldBeRejected() throws Exception {
        String email = "deactivated_" + System.currentTimeMillis() + "@test.com";
        User deactivated = new User();
        deactivated.setName("Deactivated User");
        deactivated.setEmail(email);
        deactivated.setPassword(passwordEncoder.encode("Password123!"));
        deactivated.setRole(Role.STUDENT);
        deactivated.setActive(false);
        userRepository.save(deactivated);

        LoginRequest loginReq = new LoginRequest(email, "Password123!");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isUnauthorized());
    }
}
