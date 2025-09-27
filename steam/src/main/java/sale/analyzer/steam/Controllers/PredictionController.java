package sale.analyzer.steam.Controllers;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sale.analyzer.steam.Model.Games;
import sale.analyzer.steam.Service.GameService;
import sale.analyzer.steam.Service.PredictionService;

@RestController
@RequestMapping("/predictions")
public class PredictionController {
    private PredictionService predictionService;
    private GameService gameService;

    public PredictionController(PredictionService predictionService, GameService gameService){
        this.predictionService = predictionService;
        this.gameService = gameService;
    }

    // EXPERIMENTATIONAL NOT FINAL
    @PostMapping("{id}/predict")
    public ResponseEntity<Map<String, Object>> predictDiscount(@PathVariable Long id){
        try {
            Optional<Games> gameOptional = gameService.getGameById(id);
            if(gameOptional.isEmpty()){
                return ResponseEntity.notFound().build();
            }

            Games game = gameOptional.get();

            // easy algorythm no ai
            Double prediction = predictionService.calculatePredition(game);
            String reasoning = predictionService.getReasoning(game, prediction);
            Double confidence = predictionService.getConfidence(game);

            Map<String, Object> result = Map.of(
                "gameId", game.getId(),
                "name", game.getName(),
                "currentDiscount", game.getDiscountPerc(),
                "predictedDiscount", prediction,
                "confidence", confidence,
                "reasoning", reasoning
            );

            return ResponseEntity.ok(result);
        } catch (Exception e){
            return ResponseEntity.badRequest().body(Map.of(
                "error", "prediciton failed: " + e.getMessage()
            ));
        }
    } 
}
