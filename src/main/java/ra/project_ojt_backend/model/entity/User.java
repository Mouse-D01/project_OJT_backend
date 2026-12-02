package ra.project_ojt_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(unique = true,  nullable = false, length = 100)
    private String username;

    @Column(unique = true,  nullable = false)
    private String email;

    @Column(nullable = false, length = 100)
    private String fullName;

    private Boolean status;
    private String password;
    private String avatar;

    @Column(unique = true, nullable = false, length = 15)
    private String phone;

    @Column(nullable = false)
    private String address;

    private LocalDate createdAt;
    private LocalDate updatedAt;
    private Boolean isDeleted;
}
