package kz.ruzgaliyev.Daras;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import kz.ruzgaliyev.Daras.config.SecurityConfig;
import kz.ruzgaliyev.Daras.controller.AdminController;
import kz.ruzgaliyev.Daras.entity.User;
import kz.ruzgaliyev.Daras.repository.UserRepository;
import kz.ruzgaliyev.Daras.service.AdminService;
import kz.ruzgaliyev.Daras.service.JwtService;

/**
 * Practice 7 proof: the 401 / 403 / 2xx matrix for the role-protected /api/admin/** endpoints.
 *
 *   no token      -> 401  (HttpStatusEntryPoint)
 *   USER token    -> 403  (authenticated, wrong role)
 *   ADMIN token   -> 200
 *
 * The real SecurityConfig and the real JwtAuthFilter run; only JwtService and the repositories are stubbed,
 * so the Bearer header really travels through JwtAuthFilter into ROLE_ADMIN / ROLE_USER.
 */
@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class SecurityRulesTest {

    @Autowired MockMvc mvc;

    @MockitoBean AdminService adminService;
    @MockitoBean JwtService jwtService;
    @MockitoBean UserRepository userRepository;

    /** Makes the stubbed JwtService accept "Bearer <role>-token" and the repository return an active user. */
    private String tokenFor(String role) {
        String token = role.toLowerCase() + "-token";
        String email = role.toLowerCase() + "@example.com";

        User user = new User();
        user.setEmail(email);
        user.setRole(role);
        user.setActive(true);

        when(jwtService.validateToken(token)).thenReturn(true);
        when(jwtService.extractEmail(token)).thenReturn(email);
        when(jwtService.extractRole(token)).thenReturn(role);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        return "Bearer " + token;
    }

    @Test
    void adminTest_withoutToken_is401() throws Exception {
        mvc.perform(get("/api/admin/test"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    void adminTest_withGarbageToken_is401() throws Exception {
        when(jwtService.validateToken("garbage")).thenReturn(false);

        mvc.perform(get("/api/admin/test").header("Authorization", "Bearer garbage"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    void adminTest_asUser_is403() throws Exception {
        mvc.perform(get("/api/admin/test").header("Authorization", tokenFor("USER")))
           .andExpect(status().isForbidden());
    }

    @Test
    void adminTest_asAdmin_is200() throws Exception {
        mvc.perform(get("/api/admin/test").header("Authorization", tokenFor("ADMIN")))
           .andExpect(status().isOk());
    }

    @Test
    void getAll_withoutToken_is401() throws Exception {
        mvc.perform(get("/api/admin/getAll"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    void getAll_asUser_is403() throws Exception {
        mvc.perform(get("/api/admin/getAll").header("Authorization", tokenFor("USER")))
           .andExpect(status().isForbidden());
    }
}
