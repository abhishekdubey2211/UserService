package com.jodo.user.model.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EndUserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;
    
    /* -------------------- User Info -------------------- */

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9._-]+$",
        message = "Username may contain letters, numbers, dots, underscores, and hyphens only"
    )
    private String userName;

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @NotBlank(message = "Middle name is required")
    @Size(min = 2, max = 50, message = "Middle name must be between 2 and 50 characters")

    private String middleName;

    /* -------------------- Contact Info -------------------- */

    @NotBlank(message = "Email address is required")
    @Email(message = "Invalid email address format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String emailId;

    @NotBlank(message = "Contact number is required")
    @Pattern(
        regexp = "^[6-9][0-9]{9}$",
        message = "Contact number must be a valid 10-digit mobile number"
    )
    private String contactNo;

    /* -------------------- Profile -------------------- */

    @PastOrPresent(message = "Date of birth cannot be in the future")
    private LocalDate dateOfBirth;

    @Size(max = 500, message = "Profile image URL cannot exceed 500 characters")
    private String profileImage;

    @Size(max = 500, message = "About section cannot exceed 500 characters")
    private String about;

    /* -------------------- Security -------------------- */

    @NotBlank(message = "Password is required")
    @Size(min = 8,max = 64,
        message = "Password must be between 8 and 64 characters"
    )
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&]).+$",
        message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
    )
    private String password;
}
