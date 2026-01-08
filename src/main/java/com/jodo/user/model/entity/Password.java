package com.jodo.user.model.entity;

import java.time.LocalDateTime;
import java.util.Date;

import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "password", uniqueConstraints = { @UniqueConstraint(name = "uk_password_user", columnNames = "user_id") })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class Password {

	@Id
	@UuidGenerator
	@Column(length = 36, updatable = false, nullable = false)
	@EqualsAndHashCode.Include
	private String id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_password_user"))
	private EndUser user;

	@NotBlank(message = "Hashed password is required")
	@Size(max = 255, message = "Hashed password cannot exceed 255 characters")
	@Column(nullable = false, length = 255)
	private String hashedPassword;

	@Size(max = 255, message = "Salt cannot exceed 255 characters")
	@Column(length = 255)
	private String salt;

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "password_changed_at", nullable = false)
	private Date passwordChangedAt;



	@Builder.Default
	@Column(nullable = false)
	private boolean mustChange = false;

	@Builder.Default
	@Column(nullable = false)
	private int failedAttempts = 0;

	@Builder.Default
	@Column(nullable = false)
	private boolean isExpired = false;
}
