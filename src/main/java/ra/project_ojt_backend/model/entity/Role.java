package ra.project_ojt_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roleId;

    @Column(columnDefinition = "ENUM('ROLE_ADMIN', 'ROLE_USER', 'ROLE_MANAGER')")
    private String roleName;
}
