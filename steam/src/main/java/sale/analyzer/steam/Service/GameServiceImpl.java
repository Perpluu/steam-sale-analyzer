package sale.analyzer.steam.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import sale.analyzer.steam.DTO.GameDTO;
import sale.analyzer.steam.Model.Games;
import sale.analyzer.steam.Repository.GameRepository;

@Service
public class GameServiceImpl implements GameService{
    private final GameRepository gameRepository;

    public GameServiceImpl(GameRepository gameRepository){
        this.gameRepository = gameRepository;
    }

    @Override
    public GameDTO mapToDto(Games game){
        GameDTO dto = new GameDTO();
        dto.setName(game.getName());
        dto.setRating(game.getRating());
        dto.setReviewsCount(game.getReviewsCount());
        dto.setDiscountPerc(game.getDiscountPerc());
        dto.setPrice(game.getPrice());
        dto.setOriginalPrice(game.getOriginalPrice());
        dto.setReleaseDate(game.getReleaseDate());
        dto.setPlatform(game.getPlatforms());
        dto.setFetchedAt(game.getFetchedAt());
        return dto;
    }

    @Override
    public List<GameDTO> getAllGames(){
        return gameRepository.findAll().stream()
                                .map(this::mapToDto)
                                .collect(Collectors.toList());
    }

    @Override
    public Optional<Games> getGameById(Long id){
        return gameRepository.findById(id);
    }

    @Override
    public List<Games> searchGames(String query){
        return gameRepository.findByNameContainingIgnoreCase(query);
    }

    @Override
    @Transactional
    public List<Games> addGames(List<Games> games) {
        if(games == null || games.isEmpty()){
            throw new IllegalArgumentException("List cannot be empty");
        }

        validateGames(games);

        for (Games game : games) {
            Optional<Games> existingGame = gameRepository.findByNameContainingIgnoreCase(game.getName())
                .stream().findFirst();
            
            if (existingGame.isPresent()) {
                Games existing = existingGame.get();
                existing.setRating(game.getRating());
                existing.setReviewsCount(game.getReviewsCount());
                existing.setDiscountPerc(game.getDiscountPerc());
                existing.setPrice(game.getPrice());
                existing.setOriginalPrice(game.getOriginalPrice());
                existing.setPlatforms(game.getPlatforms());
                existing.setFetchedAt(game.getFetchedAt());
            }
        }

        try {
            return gameRepository.saveAll(games);
        } catch (DataIntegrityViolationException e){
            throw new IllegalArgumentException("Error with data integrity: "+ e.getMessage());
        } catch (Exception e){
            throw new RuntimeException("Error saving game data: "+ e.getMessage());
        }
    }

    private void validateGames(List<Games> games){
        for (int i = 0; i < games.size(); i++){
            Games game = games.get(i);
            if(game == null){
                throw new IllegalArgumentException("Game on position "+ i + " cant be null");
            }

            if(game.getName() == null || game.getName().trim().isEmpty()){
                throw new IllegalArgumentException("Game name on position "+ i + " cant be null");
            }

            if(game.getName().length() > 255){
                throw new IllegalArgumentException("Game name on position "+ i + " is too long (255 chars)");
            }
        }
    }

    @Override
    @Transactional
    public void deleteGameById(Long id){
        gameRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteAllGames(){
        gameRepository.deleteAll();
    }
}
