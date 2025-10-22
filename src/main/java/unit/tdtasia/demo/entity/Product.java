package unit.tdtasia.demo.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String imgUrl;
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    //NFT simulation
    @Column(unique = true)
    private String tokenId;

    private String owner;

}
