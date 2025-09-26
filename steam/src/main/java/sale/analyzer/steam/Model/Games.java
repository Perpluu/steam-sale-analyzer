package sale.analyzer.steam.Model;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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

    @ElementCollection(targetClass = Platform.class)
    @CollectionTable(name = "gamePlatforms", joinColumns = @JoinColumn(name = "gameId"))
    @Enumerated(EnumType.STRING)
    @Column(name = "platforms")
    private List<Platform> platforms;

    @Column(name = "fetchedAt")
    private LocalDate fetchedAt;
}
