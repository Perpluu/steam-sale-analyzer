package sale.analyzer.steam.DTO;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;
import sale.analyzer.steam.Enum.Platform;

@Data
public class GameDTO {
    public String name;
    public Double rating;
    public Integer reviewsCount;
    public Integer discountPerc;
    public Double price;
    public Double originalPrice;
    public LocalDate releaseDate;
    public List<Platform> platform;
    public LocalDate fetchedAt;
}
