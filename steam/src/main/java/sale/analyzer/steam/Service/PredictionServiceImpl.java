package sale.analyzer.steam.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;

import sale.analyzer.steam.Model.Games;

@Service
public class PredictionServiceImpl implements PredictionService{

    @Override
    public Double calculatePredition(Games game){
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
        if (game.getPlatforms().size() > 1) {
            prediction += 5;  // Multiplatform = higher chance
        }
        
        return Math.max(0, Math.min(90, prediction));
    }

    @Override
    public String getReasoning(Games game, Double prediction){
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

    @Override
    public Double getConfidence(Games game){
        double confidence = 60.0;  // Base confidence
        
        // The more data, the better confidence
        if (game.getRating() != null) confidence += 10;
        if (game.getReviewsCount() != null && game.getReviewsCount() > 100) confidence += 10;
        if (game.getReleaseDate() != null) confidence += 15;
        if (game.getPlatforms().size() > 0) confidence += 5;
        
        return Math.min(95, confidence);
    }

    private int calcDaysSinceRelease(LocalDate releaseDate){
        if(releaseDate == null){
            return 365;
        }
        return (int) ChronoUnit.DAYS.between(releaseDate, LocalDate.now());
    }
}
