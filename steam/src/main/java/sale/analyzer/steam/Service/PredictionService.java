package sale.analyzer.steam.Service;

import java.util.Map;

public interface PredictionService {
    public Map<String, Object> predictDiscount(Long id);
    public Map<String, Object> predictAllGames();
    public Map<String, Object> getAnalytics();
    public void deleteById(Long id);
    public void deleteAllPredictions();
}
