package app.club;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RequestMapping("/clubs")
@RestController
public class ClubController {
    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    @GetMapping("/{name}")
    public ResponseEntity<Map<String, String>> getClub(@PathVariable String name){
        try{
            Map<String, String> response = clubService.getClubByName(name);
            if (response == null)
                return ResponseEntity.notFound().build();
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping()
    public ResponseEntity<List<Map<String, String>>> getAllClubs(){
        try{
            List<Map<String, String>> response = clubService.getAllClubs();
            if (response.isEmpty()){
                return ResponseEntity.noContent().build();
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{name}/players")
    public ResponseEntity<List<Map<String, String>>> getPlayers(@PathVariable String name){
        try{
            List<Map<String, String>> response = clubService.getPlayers(name);
            if (response.isEmpty())
                return ResponseEntity.notFound().build();
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/reset")
    public ResponseEntity<String> resetClubs(){
        try{
            clubService.resetGames();
            return new ResponseEntity<>("SUCCESS", HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
