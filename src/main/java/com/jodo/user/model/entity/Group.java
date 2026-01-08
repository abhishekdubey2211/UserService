package com.jodo.user.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "`group`",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_group_name", columnNames = "name")
        },
        indexes = {
                @Index(name = "idx_group_name", columnList = "name"),
                @Index(name = "idx_parent_user_id", columnList = "parent_user_id")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_id")
    private Long groupId;

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotBlank @Size(max = 150)
    private String groupType;  // e.g., ADMIN , SUPER_ADMIN , USER , GUEST , EDITOR , MANAGER , ADMINISTRATOR ,CTO

    private Long parentUserId;

    @Size(max = 500)
    private String description;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinTable(
            name = "group_access_rights",   // ✅ corrected name
            joinColumns = @JoinColumn(name = "group_id"),
            inverseJoinColumns = @JoinColumn(name = "access_right_id"),  // ✅ corrected column
            uniqueConstraints = {
                    @UniqueConstraint(name = "uk_group_access_right", columnNames = {"group_id", "access_right_id"})
            },
            indexes = {
                    @Index(name = "idx_group_access_right_group", columnList = "group_id"),
                    @Index(name = "idx_group_access_right_access", columnList = "access_right_id")
            }
    )

    private Set<AccessRights> accessRights = new HashSet<>();

    @Transient
    private Set<Long> associatedUsers;

    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private boolean isActive = true;

    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean isDeleted = false;
}