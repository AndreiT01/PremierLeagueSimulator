package app.player;

import app.club.Club;
import app.club.ClubRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlayerService {
    private final PlayerRepository repository;
    private final ClubRepository clubRepository;

    public PlayerService(PlayerRepository repository, ClubRepository clubRepository) {
        this.repository = repository;
        this.clubRepository = clubRepository;
    }

    public List<Map<String, String>> getAllPlayers(){
        return repository.findAll().stream().map(player -> {
            Map<String, String> response = new HashMap<>();
            response.put("name",player.getName());
            response.put("age",Integer.toString(player.getAge()));
            response.put("attack",Integer.toString(player.getAttack()));
            response.put("defence",Integer.toString(player.getDefence()));
            return response;
        }).toList();
    }

    public Map<String, String> getPlayer(String name){
        Player player = repository.findByName(name);
        if(player == null)
            return null;

        Map<String, String> response = new HashMap<>();
        response.put("name",player.getName());
        response.put("age",Integer.toString(player.getAge()));
        response.put("attack",Integer.toString(player.getAttack()));
        response.put("defence",Integer.toString(player.getDefence()));

        return response;
    }

    public Player addPlayer(String name, String clubName, int age, int attack, int defence){
        Player player = new Player(name, clubRepository.findByName(clubName), age, attack, defence);
        repository.save(player);

        return player;
    }

    public void deletePlayer(String name){
        Player player = repository.findByName(name);
        if (player == null) throw new RuntimeException("Player not found");
        Club club = player.getClub();

        club.getPlayers().remove(player);
        repository.delete(player);
    }
}
