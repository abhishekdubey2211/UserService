package com.jodo.user.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "end_users", indexes = { @Index(name = "idx_end_user_email", columnList = "email_id"),
		@Index(name = "idx_end_user_username", columnList = "user_name"),
		@Index(name = "idx_end_user_contact", columnList = "contact_no"),
		@Index(name = "idx_end_user_unique_id", columnList = "user_unique_id") }, uniqueConstraints = {
				@UniqueConstraint(name = "uk_end_user_email", columnNames = "email_id"),
				@UniqueConstraint(name = "uk_end_user_username", columnNames = "user_name") })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class EndUser {

	/* -------------------- Primary Key -------------------- */
	@Id
	@GeneratedValue
	@UuidGenerator
	@Column(length = 36, updatable = false, nullable = false)
	@EqualsAndHashCode.Include
	private String id;


	/* -------------------- User Info -------------------- */

	@NotBlank(message = "Username is required")
	@Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
	@Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username may contain letters, numbers, dots, underscores, and hyphens only")
	@Column(name = "user_name", nullable = false, length = 30)
	private String userName;

	@NotBlank(message = "First name is required")
	@Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
	@Column(name = "first_name", nullable = false, length = 50)
	private String firstName;

	@NotBlank(message = "Middle name is required")
	@Size(min = 2, max = 50, message = "Middle name must be between 2 and 50 characters")
	@Column(name = "middle_name", nullable = false, length = 50)
	private String middleName;

	@NotBlank(message = "Last name is required")
	@Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
	@Column(name = "last_name", nullable = false, length = 50)
	private String lastName;

	/* -------------------- Contact Info -------------------- */

	@NotBlank(message = "Email address is required")
	@Email(message = "Invalid email address format")
	@Size(max = 100, message = "Email must not exceed 100 characters")
	@Column(name = "email_id", nullable = false, length = 100)
	private String emailId;

	@NotBlank(message = "Contact number is required")
	@Pattern(regexp = "^[6-9][0-9]{9}$", message = "Contact number must be a valid 10-digit mobile number")
	@Column(name = "contact_no", nullable = false, length = 15)
	private String contactNo;

	/* -------------------- Profile -------------------- */

	@PastOrPresent(message = "Date of birth cannot be in the future")
	@Column(name = "date_of_birth")
	private LocalDate dateOfBirth;

	@Size(max = 500, message = "Profile image URL cannot exceed 500 characters")
	@Column(name = "profile_image", length = 500)
	private String profileImage;

	@Size(max = 500, message = "About section cannot exceed 500 characters")
	@Column(length = 500)
	private String about;

	@Size(max = 50)
	@Column(name = "user_unique_id", length = 50)
	private String userUniqueId;

	/* -------------------- Security -------------------- */

	@OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true, optional = false)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Password password;

	/* -------------------- Status -------------------- */

	@Column(name = "is_blocked", nullable = false)
	private byte isBlocked = 0;

	/* -------------------- Auditing -------------------- */

	@Size(max = 50)
	@Column(name = "created_by", length = 50, updatable = false)
	private String createdBy;

	@Size(max = 50)
	@Column(name = "updated_by", length = 50)
	private String updatedBy;

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	// User <-> Group
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "user_groups",
			joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "group_id"),
			indexes = {
					@Index(name = "idx_user_group_user", columnList = "user_id"),
					@Index(name = "idx_user_group_group", columnList = "group_id")
			}
	)
	private Set<Group> groups = new HashSet<>();
}
