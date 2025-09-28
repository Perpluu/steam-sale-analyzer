package sale.analyzer.steam.Model;

import java.time.LocalDate;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Prediciton")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prediciton {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gameId")
    private Long gameId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "inputData")
    private Map<String, Object> inputData;

    @Column(name = "predictedDiscount")
    private Double predictedDiscount;

    @Column(name = "predictedAt")
    private LocalDate predictedAt;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "reasoning", length = 1000) //for llm later
    private String reasoning;
}
