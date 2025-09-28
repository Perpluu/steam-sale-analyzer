package sale.analyzer.steam.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import sale.analyzer.steam.DTO.GameDTO;
import sale.analyzer.steam.Model.Games;
import sale.analyzer.steam.Model.Prediciton;
import sale.analyzer.steam.Repository.GameRepository;
import sale.analyzer.steam.Repository.PredicitonRepository;

@Service
public class PredictionServiceImpl implements PredictionService{

    private GameService gameService;
    private GameRepository gameRepository;
    private PredicitonRepository predicitonRepository;

    public PredictionServiceImpl(GameService gameService, GameRepository gameRepository, PredicitonRepository predicitonRepository){
        this.gameService = gameService;
        this.gameRepository = gameRepository;
        this.predicitonRepository = predicitonRepository;
    }

    private Double calculatePrediction(GameDTO game){
        Double prediction = 0.0;

        int daysSinceRelease = calcDaysSinceRelease(game.getReleaseDate());
        if (daysSinceRelease < 30){
            prediction = 0.0;
        } else if (daysSinceRelease < 90){
            prediction = 5 + (daysSinceRelease - 30) * 0.5; // 5 - 35%
        } else if (daysSinceRelease < 365) {
            prediction = 35 + (daysSinceRelease - 30) * 0.18; // 35 - 85%
        } else {
            prediction = Math.min(85, 85 + (daysSinceRelease - 365) * 0.005); // max 90%
        }

        // Rating
        if (game.getRating() != null) {
            if (game.getRating() < 6.0) {
                prediction += 15;  // bad games = bigger discount
            } else if (game.getRating() > 9.0) {
                prediction -= 10;  // good games = smalelr discount
            }
        }

        // Orginal price
        if (game.getOriginalPrice() > 50) {
            prediction += 10;  // Expensive games = higher potential discount
        } else if (game.getOriginalPrice() < 10) {
            prediction -= 5;   // Cheaper games = lower potential discount
        }

        // Current discount 
        if (game.getDiscountPerc() > 50) {
            prediction += 5;  // Was a big discount - can be even more
        }
        
        // Platform
        if (game.getPlatform().size() > 1) {
            prediction += 5;  // Multiplatform = higher chance
        }
        
        return Math.max(0, Math.min(90, prediction));
    }

    private String getReasoning(Games game, Double prediction){
        StringBuilder reasoning = new StringBuilder();
        
        int days = calcDaysSinceRelease(game.getReleaseDate());
        reasoning.append("Game age: ").append(days).append(" days");
        
        if (days < 30) {
            reasoning.append(" (too new for discounts)");
        } else if (days < 90) {
            reasoning.append(" (early discount phase)");
        } else if (days < 365) {
            reasoning.append(" (active discount period)");
        } else {
            reasoning.append(" (old game, regular sales)");
        }
        
        if (game.getRating() != null) {
            reasoning.append(". Rating: ").append(game.getRating()).append("/10");
            if (game.getRating() < 6) reasoning.append(" (poor rating increases discount chance)");
            if (game.getRating() > 9) reasoning.append(" (excellent rating may limit discounts)");
        }
        
        reasoning.append(". Current price: €").append(game.getPrice());
        reasoning.append(", Original: €").append(game.getOriginalPrice());
        
        if (game.getDiscountPerc() > 0) {
            reasoning.append(". Already discounted ").append(game.getDiscountPerc()).append("%");
        }
        
        return reasoning.toString();
    }

    private Double getConfidence(GameDTO game){
        double confidence = 60.0;  // Base confidence
        
        // The more data, the better confidence
        if (game.getRating() != null) confidence += 10;
        if (game.getReviewsCount() != null && game.getReviewsCount() > 100) confidence += 10;
        if (game.getReleaseDate() != null) confidence += 15;
        if (game.getPlatform().size() > 0) confidence += 5;
        
        return Math.min(95, confidence);
    }

    @Override
    @Transactional
    public Map<String, Object> predictDiscount(Long id){
         try {
            Optional<Games> gameOptional = gameService.getGameById(id);
            if(gameOptional.isEmpty()){
                return Map.of(
                    "Error", "Game not found"
                );
            }

            Games game = gameOptional.get();
            GameDTO gameDTO = gameService.mapToDto(game);

            // easy algorythm no ai
            Double predictionValue = calculatePrediction(gameDTO);
            String reasoning = getReasoning(game, predictionValue);
            Double confidence = getConfidence(gameDTO);

            Map<String, Object> inputData = createInputData(gameDTO);
            Prediciton predictionEntity = new Prediciton(null, game.getId(), inputData, predictionValue, LocalDate.now(), confidence, reasoning);
            Prediciton savedPrediction = predicitonRepository.save(predictionEntity);

            Map<String, Object> result = Map.of(
                "gameId", savedPrediction.getId(),
                "name", game.getName(),
                "currentDiscount", game.getDiscountPerc(),
                "predictedDiscount", predictionValue,
                "confidence", confidence,
                "reasoning", reasoning,
                "predictedAt", savedPrediction.getPredictedAt()
            );
            return result;
        } catch (Exception e){
            return Map.of(
                "Error", "Error predicting discount" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Map<String, Object> predictAllGames(){
        try {
            List<GameDTO> allGames = gameService.getAllGames();
            List<Map<String, Object>> predictions = new ArrayList<>();
            List<Prediciton> savedPredictions = new ArrayList<>();
            
            for(GameDTO game: allGames){
                Double predictionValue = calculatePrediction(game);
                Double confidence = getConfidence(game);
                Map<String, Object> inputData = createInputData(game);

                List<Games> gameOptional = gameRepository.findByNameContainingIgnoreCase(game.getName());
                Games foundGame = gameOptional.get(0);

                Prediciton prediction = new Prediciton(null, foundGame.getId(), inputData, predictionValue, LocalDate.now(), confidence, "Batch prediction");
                Prediciton savedPrediction = predicitonRepository.save(prediction);
                savedPredictions.add(savedPrediction);
                predictions.add(Map.of(
                    "name", game.getName(),
                    "currentDiscount", game.getDiscountPerc(),
                    "predictedDiscount", predictionValue,
                    "confidence", confidence,
                    "predictedAt", savedPrediction.getPredictedAt()
                ));
            }

            return Map.of(
                "totalGames: ", allGames.size(),
                "predicionts", predictions,
                "generatedAt", LocalDateTime.now()
            );
        } catch (Exception e){
            return (Map.of(
                "Error", "Batch prediction failed: " + e.getMessage()
            ));
        }
    }
    

    private Map<String, Object> createInputData(GameDTO game){
        Map<String, Object> inputData = new HashMap<>();
        inputData.put("name", game.getName());
        inputData.put("rating", game.getRating());
        inputData.put("reviewsCount", game.getReviewsCount());
        inputData.put("discountPerc", game.getDiscountPerc());
        inputData.put("price", game.getPrice());
        inputData.put("originalPrice", game.getOriginalPrice());
        inputData.put("releaseDate", game.getReleaseDate());
        inputData.put("platform", game.getPlatform());
        inputData.put("fetchedAt", game.getFetchedAt());
        return inputData;
    }

    @Override
    public Map<String, Object> getAnalytics(){
        List<GameDTO> allGames = gameService.getAllGames();
        int totalGames = allGames.size();
        
        int currentlyDiscounted = allGames.stream()
            .mapToInt(game -> game.getDiscountPerc() > 0 ? 1 : 0)
            .sum();
        
        Double averageCurrDiscount = allGames.stream()
            .filter(game -> game.getDiscountPerc() > 0)
            .mapToDouble(GameDTO::getDiscountPerc)
            .average().orElse(0.0);

        // Get predictions from database
        List<Prediciton> allPredictions = predicitonRepository.findAll();
        
        if (allPredictions.isEmpty()) {
            throw new RuntimeException("No predictions found in database. Run predictions first.");
        }

        // Get latest predictions for each game (avoid duplicates)
        Map<Long, Prediciton> latestPredictions = allPredictions.stream()
            .collect(Collectors.groupingBy(
                Prediciton::getGameId,
                Collectors.maxBy(Comparator.comparing(Prediciton::getPredictedAt))
            ))
            .values().stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toMap(Prediciton::getGameId, p -> p));

        List<Double> predictedDiscounts = latestPredictions.values().stream()
            .map(Prediciton::getPredictedDiscount)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        Double averagePredictedDiscount = predictedDiscounts.stream()
            .mapToDouble(Double::doubleValue)
            .average().orElse(0.0);

        long gamesLikelyToDiscount = predictedDiscounts.stream()
            .mapToLong(predict -> predict > 30 ? 1 : 0)
            .sum();

        Double averageConfidence = latestPredictions.values().stream()
            .map(Prediciton::getConfidence)
            .filter(Objects::nonNull)
            .mapToDouble(Double::doubleValue)
            .average().orElse(0.0);

        return Map.of(
            "totalGames", totalGames,
            "currentlyDiscounted", currentlyDiscounted,
            "averageCurrentDiscount", Math.round(averageCurrDiscount * 100.0) / 100.0,
            "averagePredictedDiscount", Math.round(averagePredictedDiscount * 100.0) / 100.0,
            "gamesLikelyToDiscount", gamesLikelyToDiscount,
            "discountProbability", Math.round((double)gamesLikelyToDiscount / predictedDiscounts.size() * 100.0 * 100.0) / 100.0,
            "averageConfidence", Math.round(averageConfidence * 100.0) / 100.0,
            "totalPredictions", allPredictions.size(),
            "uniqueGamesPredicted", latestPredictions.size(),
            "lastPredictionDate", allPredictions.stream()
                .max(Comparator.comparing(Prediciton::getPredictedAt))
                .map(Prediciton::getPredictedAt)
                .orElse(null)
        );
    }

    private int calcDaysSinceRelease(LocalDate releaseDate){
        if(releaseDate == null){
            return 365;
        }
        return (int) ChronoUnit.DAYS.between(releaseDate, LocalDate.now());
    }

    @Override
    @Transactional
    public void deleteById(Long id){
        if (!predicitonRepository.existsById(id)) {
            throw new RuntimeException("Prediction not found with id: " + id);
        }
        predicitonRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteAllPredictions(){
        predicitonRepository.deleteAll();
    }
}
