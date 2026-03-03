package app.player;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/players")
public class PlayerController {
    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping(path = "/all-players")
    public ResponseEntity<List<Map<String, String>>> getAllPlayers(){
        try{
            List<Map<String, String>> playerStatsList = playerService.getAllPlayers();
            if (playerStatsList.isEmpty()){
                return ResponseEntity.noContent().build();
            }
            return new ResponseEntity<>(playerStatsList, HttpStatus.OK);
        }catch (Exception e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{name}")
    public ResponseEntity<Map<String, String>> getPlayer(@PathVariable String name){
    try{
        Map<String, String> playerStats = playerService.getPlayer(name);
        if(playerStats == null)
            return ResponseEntity.notFound().build();
        return new ResponseEntity<>(playerStats, HttpStatus.OK);
    } catch (Exception e) {
        return ResponseEntity.badRequest().build();
    }
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addPlayer(@RequestBody Map<String, String> request){
        try{
            Player player = playerService.addPlayer(request.get("name"), request.get("clubName"), Integer.parseInt(request.get("age")), Integer.parseInt(request.get("attack")), Integer.parseInt(request.get("defence")));
            Map<String, String> response = playerService.getPlayer(player.getName());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<String> deletePlayer(@PathVariable String name){
        try{
            playerService.deletePlayer(name);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
