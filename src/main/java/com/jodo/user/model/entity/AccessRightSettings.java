package com.jodo.user.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "access_right_settings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_access_right_settings_rights_module",
                        columnNames = {"access_right_id", "module_id"}
                )
        },
        indexes = {
                @Index(name = "idx_access_right_settings_rights", columnList = "access_right_id"),
                @Index(name = "idx_access_right_settings_module", columnList = "module_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"accessRights", "module"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AccessRightSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "access_right_settings_id")   // ✅ explicit PK column name
    private Long accessRightSettingsId;

    /** ✅ AccessRights reference */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "access_right_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_access_right_settings_rights")
    )
    private AccessRights accessRights;

    /** ✅ Module reference */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "module_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_access_right_settings_module")
    )
    @EqualsAndHashCode.Include
    private Module module;

    /** ✅ Permission flags */
    @Column(name = "can_add", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canAdd;

    @Column(name = "can_edit", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canEdit;

    @Column(name = "can_view", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canView;

    @Column(name = "can_delete", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean canDelete;
}
