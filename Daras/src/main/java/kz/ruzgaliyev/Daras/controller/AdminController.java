package kz.ruzgaliyev.Daras.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.annotations.OpenAPI31;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import kz.ruzgaliyev.Daras.dto.UpdateUserStatusRequest;
import kz.ruzgaliyev.Daras.dto.UpdateUserRoleRequest;
import kz.ruzgaliyev.Daras.dto.UserResponse;
import kz.ruzgaliyev.Daras.service.AdminService;
import kz.ruzgaliyev.Daras.dto.BlockUserRequest;




@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Endpoints for admin operations")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }
    
    @GetMapping("/test")
    @Operation(summary = "Test admin access", description = "Endpoint to test if the security configuration and JWT configuration are working correctly for admin access")
    public String testAdmin() {
        return "Access Granted! The security config and jwtconfig is working!";
    }

    @GetMapping("/getAll")
    @Transactional(readOnly = true)
    @Operation(summary = "Get all users", description = "Retrieve a paginated list of all users with their details")
    public List<UserResponse> getAll(
        @PageableDefault(size = 10, page = 0, sort = "id") Pageable pageable
    ) {
        return adminService.getAllUsers(pageable);
    }

    @PatchMapping("/users/{id}/role")
    @Operation(summary = "Change user role", description = "Change the role of a specific user by their ID")
    public String changeUserRole(@PathVariable Long id, @RequestBody @Valid UpdateUserRoleRequest request) {
        adminService.changeUserRole(id, request.getRole());

        return "Success";
    }

    @PatchMapping("/users/{id}/active")
    @Operation(summary = "Change user state", description = "Change the active state of a specific user by their ID")
    public String changeUserState(@PathVariable Long id, @RequestBody @Valid UpdateUserStatusRequest userState) {

        adminService.changeUserStatus(id, userState.getState());

        return "Success";

    }

    @Operation(summary = "Get user by ID", description = "Retrieve a user by their ID")
    @GetMapping("/users/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return adminService.getUserById(id);
    }

    @DeleteMapping("/users/{id}/delete")
    @Operation(summary = "Soft delete user", description = "Soft delete a user by their ID")
    public String softDeleteUser(@PathVariable Long id, HttpServletRequest request) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        adminService.softDeleteUser(id, adminEmail, request);
        return "User soft deleted successfully";
    }

    @PatchMapping("/users/{id}/restore")
    @Operation(summary = "Restore user", description = "Restore a soft deleted user by their ID")
    public String restoreUser(@PathVariable Long id, HttpServletRequest request) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        adminService.restoreUser(id, adminEmail, request);
        return "User restored Successfully";
    }

    @PatchMapping("/users/{id}/block")
    public String blockUser(@PathVariable Long id, @RequestBody @Valid BlockUserRequest body, HttpServletRequest request) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        adminService.blockUser(id, body.getReason(), adminEmail, request);
        return "User blocked successfully";
    }
    @Operation(summary = "Block user", description = "Block a user by their ID")
    @PatchMapping("/users/{id}/block")
    public String blockUser(@PathVariable Long id, @RequestBody @Valid BlockUserRequest body, HttpServletRequest request) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        adminService.blockUser(id, body.getReason(), adminEmail, request);
        return "User blocked successfully";
    }

    @Operation(summary = "Unblock user", description = "Unblock a user by their ID")
    @PatchMapping("/users/{id}/unblock")
    public String unblockUser(@PathVariable Long id, HttpServletRequest request) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        adminService.unblockUser(id, adminEmail, request);
        return "User unblocked successfully";
    }

}
