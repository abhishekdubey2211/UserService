package com.jodo.user.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "access_right",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_access_right_name", columnNames = "name")
        },
        indexes = {
                @Index(name = "idx_access_right_name", columnList = "name"),
                @Index(name = "idx_access_right_type", columnList = "access_right_type")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class AccessRights {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "access_right_id")   // ✅ explicit column name
    private Long accessRightId;

    @NotBlank
    @Size(max = 200)
    @Column(name = "name", nullable = false, length = 200)   // ✅ removed duplicate `unique = true`
    @EqualsAndHashCode.Include
    private String name;

    @NotBlank
    @Size(max = 50)
    @Column(name = "access_right_type", nullable = false, length = 50)
    private String accessRightType;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @OneToMany(mappedBy = "accessRights",cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Include
    private Set<AccessRightSettings> accessRightSettings = new HashSet<>();

    @Column(name = "is_active", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private boolean isActive = true;

    @Column(name = "is_deleted", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean isDeleted = false;

    @Column(name = "is_global", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean isGlobal = false;
}
