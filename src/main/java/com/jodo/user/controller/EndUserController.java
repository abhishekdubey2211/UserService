package com.jodo.user.controller;

import com.jodo.user.model.dto.EndUserDTO;
import com.jodo.user.service.EndUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(
    name = "End User Management",
    description = "APIs for managing end users including registration, profile management, blocking, and deletion"
)
public class EndUserController {

    private final EndUserService endUserService;

    /* =====================================================
       CREATE USER
       ===================================================== */

    @Operation(
        summary = "Register a new user",
        description = """
            Creates a new end user account.
            
            - Validates username, email, and password
            - Password is securely hashed (Argon2 / BCrypt)
            - Returns user profile without sensitive fields
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User successfully created",
            content = @Content(schema = @Schema(implementation = EndUserDTO.class))),
        @ApiResponse(responseCode = "400", description = "Validation failed or duplicate data",
            content = @Content),
        @ApiResponse(responseCode = "409", description = "Username or email already exists",
            content = @Content)
    })
    @PostMapping
    public ResponseEntity<EndUserDTO> createUser(
            @Valid
            @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "User registration payload",
                required = true,
                content = @Content(schema = @Schema(implementation = EndUserDTO.class))
            )
            EndUserDTO dto) {

        EndUserDTO createdUser = endUserService.createUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    /* =====================================================
       READ BY ID
       ===================================================== */

    @Operation(
        summary = "Get user by ID",
        description = "Fetches a user profile using the unique user ID"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User found",
            content = @Content(schema = @Schema(implementation = EndUserDTO.class))),
        @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content)
    })
    @GetMapping("/{userId}")
    public ResponseEntity<EndUserDTO> getUserById(
            @Parameter(
                description = "Unique identifier of the user",
                example = "a1b2c3d4-5678-90ab-cdef-1234567890ab",
                required = true
            )
            @PathVariable String userId) {

        return ResponseEntity.ok(endUserService.getUserById(userId));
    }

    /* =====================================================
       READ BY USERNAME
       ===================================================== */

    @Operation(
        summary = "Get user by username",
        description = "Fetches a user profile using the username"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User found"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/username/{username}")
    public ResponseEntity<EndUserDTO> getUserByUsername(
            @Parameter(
                description = "Username of the user",
                example = "john.doe",
                required = true
            )
            @PathVariable String username) {

        return ResponseEntity.ok(endUserService.getUserByUsername(username));
    }

    /* =====================================================
       READ ALL
       ===================================================== */

    @Operation(
        summary = "Get all users",
        description = "Returns a list of all registered users"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<EndUserDTO>> getAllUsers() {
        return ResponseEntity.ok(endUserService.getAllUsers());
    }

    /* =====================================================
       PARTIAL UPDATE
       ===================================================== */

    @Operation(
        summary = "Update user profile",
        description = """
            Partially updates user information.
            
            - Only non-null fields are updated
            - Username, email uniqueness preserved
            - Password cannot be updated here
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid update data"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PatchMapping("/{userId}")
    public ResponseEntity<EndUserDTO> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody EndUserDTO dto) {

        return ResponseEntity.ok(
                endUserService.updateUser(userId, dto)
        );
    }

    /* =====================================================
       BLOCK USER
       ===================================================== */

    @Operation(
        summary = "Block a user",
        description = """
            Blocks a user account.
            
            - User will be prevented from logging in
            - Existing sessions may be invalidated
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "User blocked successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/{userId}/block")
    public ResponseEntity<Void> blockUser(
            @PathVariable String userId) {

        endUserService.blockUser(userId);
        return ResponseEntity.noContent().build();
    }

    /* =====================================================
       DELETE USER
       ===================================================== */

    @Operation(
        summary = "Delete user",
        description = """
            Permanently deletes a user account.
            
            ⚠️ This action is irreversible unless soft delete is implemented.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "User deleted successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String userId) {

        endUserService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
