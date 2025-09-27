package sale.analyzer.steam.Service;

import sale.analyzer.steam.Model.Games;

public interface PredictionService {
    Double calculatePredition(Games game);
    String getReasoning(Games game, Double prediction);
    Double getConfidence(Games game);
}
