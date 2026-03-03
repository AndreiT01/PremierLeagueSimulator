package app.game;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/games")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllGames() {
        try {
            List<Map<String, Object>> games = gameService.getAllGames();

            if (games.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(games);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getGameById(@PathVariable Long id) {
        try {
            Map<String, Object> game = gameService.getGameById(id);

            if (game == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(game);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/play")
    public ResponseEntity<Map<String, Object>> playGame(@RequestBody Map<String, String> request) {
        try {
            String homeClub = request.get("homeClub");
            String awayClub = request.get("awayClub");

            Game simulatedGame = gameService.playGame(homeClub, awayClub);

            if (simulatedGame == null) {
                return ResponseEntity.badRequest().build();
            }

            Map<String, Object> response = gameService.getGameById(simulatedGame.getId());

            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/play-matchweek")
    public ResponseEntity<List<Map<String, Object>>> playMatchweek() {
        try {
            List<Map<String, Object>> results = gameService.playMatchweek();

            if (results.isEmpty()){
                return ResponseEntity.noContent().build();
            }
            return new ResponseEntity<>(results, HttpStatus.CREATED);

        } catch (Exception e) {

            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/club/{clubName}")
    public ResponseEntity<List<Map<String, Object>>> getMatchHistory(@PathVariable String clubName) {
        try {
            List<Map<String, Object>> history = gameService.getMatchHistoryForClub(clubName);

            if (history.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(history);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}