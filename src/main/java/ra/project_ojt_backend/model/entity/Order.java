package ra.project_ojt_backend.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @Column(nullable = false, unique = true, length = 100)
    private String serialNumber;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private BigDecimal totalPrice;

    @Column(length = 15, columnDefinition = "ENUM('WAITING', 'CONFIRM', 'DELIVERY', 'SUCCESS', 'CANCEL', 'DENIED')")
    private String status;

    @Column(length = 100)
    private String note;

    @Column(length = 100)
    private String receiveName;

    private String receiveAddress;

    @Column(length = 15)
    private String receivePhone;

    private LocalDateTime createdAt;
    private LocalDateTime receivedAt;
}
