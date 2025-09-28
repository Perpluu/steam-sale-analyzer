package sale.analyzer.steam.Controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sale.analyzer.steam.Model.Prediciton;
import sale.analyzer.steam.Service.PredictionService;

@RestController
@RequestMapping("/predictions")
public class PredictionController {
    private PredictionService predictionService;

    public PredictionController(PredictionService predictionService){
        this.predictionService = predictionService;
    }

    // EXPERIMENTATIONAL NOT FINAL
    @PostMapping("/{id}/predict")
    public ResponseEntity<Map<String, Object>> predictDiscount(@PathVariable Long id){
       try {
        Map<String, Object> discount = predictionService.predictDiscount(id);
        return ResponseEntity.ok(discount);
       } catch (Exception e){
        return ResponseEntity.badRequest().body(Map.of(
            "Error", "Prediction failed "+ e.getMessage()
        ));
       }
    }

    // EXPERIMENTAL NOT FINAL BATCH PREDICTION
    @PostMapping("/predict")
    public ResponseEntity<Map<String, Object>> predictAllGames(){
        try {
        Map<String, Object> discount = predictionService.predictAllGames();
        return ResponseEntity.ok(discount);
       } catch (Exception e){
        return ResponseEntity.badRequest().body(Map.of(
            "Error", "Batch prediction failed "+ e.getMessage()
        ));
       }
    } 

    @GetMapping("/analytics")
    public ResponseEntity<Map<String,Object>> summarizePrediction(){
        try {
            Map<String, Object> analytics = predictionService.getAnalytics();
            return ResponseEntity.ok(analytics);
        } catch (Exception e){
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Analytics failed: " + e.getMessage()
            ));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Prediciton> deleteById(@PathVariable Long id){
        try {
            predictionService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping()
    public ResponseEntity<Prediciton> deleteAllPredictions(){
        predictionService.deleteAllPredictions();
        return ResponseEntity.noContent().build();
    }
}
