package sale.analyzer.steam.Service;

import java.util.List;
import java.util.Optional;

import sale.analyzer.steam.DTO.GameDTO;
import sale.analyzer.steam.Model.Games;

public interface GameService {
    public List<GameDTO> getAllGames();
    public GameDTO mapToDto (Games game);
    public Optional<Games> getGameById(Long id);
    public List<Games> addGames(List<Games> games);
    public void deleteGameById(Long id);
    public void deleteAllGames();
    public List<Games> searchGames(String query);
}
