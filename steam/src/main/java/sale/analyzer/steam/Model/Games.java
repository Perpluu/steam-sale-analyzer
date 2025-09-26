package sale.analyzer.steam.Model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;
import sale.analyzer.steam.Enum.Platform;

@Entity
@Data
@NoArgsConstructor
public class Games {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "rating")
    private Double rating;

    @Column(name = "reviewsCount")
    private Integer reviewsCount;

    @Column(name = "discountPerc")
    private Integer discountPerc;

    @Column(name = "price")
    private Double price;

    @Column(name = "originalPrice")
    private Double originalPrice;

    @Column(name = "releaseDate")
    private LocalDate releaseDate;

    @Column(name = "platform")
    private Platform platform;

    @Column(name = "fetchedAt")
    private LocalDate fetchedAt;
}
