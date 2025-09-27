package sale.analyzer.steam.Controllers;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sale.analyzer.steam.DTO.GameDTO;
import sale.analyzer.steam.Model.Games;
import sale.analyzer.steam.Service.GameService;

@RestController
@RequestMapping("/games")
public class GamesController {

    private GameService gameService;
    // private PredictionService preditionService;

    public GamesController(GameService gameService){
        this.gameService = gameService;
        // this.preditionService = preditionService;
    }

    @GetMapping()
    public ResponseEntity<List<GameDTO>> getAllGames(){
        return ResponseEntity.ok(gameService.getAllGames());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Optional<Games>> getGameById(@PathVariable Long id){
        Optional<Games> game = gameService.getGameById(id);
        if(game != null){
            return ResponseEntity.ok(game);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("search")
    public ResponseEntity<List<Games>> searchGames(@RequestParam String query){
        return ResponseEntity.ok(gameService.searchGames(query));
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addGames(@RequestBody List<Games> games){
        try {
            List<Games> savedGames = gameService.addGames(games);

            return ResponseEntity.ok(Map.of(
                "Success", true,
                "message", "Games saved successfully",
                "count", savedGames.size(),
                "games", savedGames
            ));
        } catch (Exception e){
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Error saving games: " + e.getMessage()
            ));
        }
    }

    @DeleteMapping
    public ResponseEntity<Games> deleteGameById(@PathVariable Long id){
        gameService.deleteGameById(id);
        return ResponseEntity.noContent().build();
    }
}
