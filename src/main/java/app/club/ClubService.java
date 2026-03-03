package app.club;

import app.game.GameRepository;
import app.player.Player;
import app.player.PlayerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ClubService {
    private final ClubRepository repository;
    private final GameRepository gameRepository;
    private final PlayerService playerService;

    public ClubService(ClubRepository repository, GameRepository gameRepository, PlayerService playerService) {
        this.repository = repository;
        this.gameRepository = gameRepository;
        this.playerService = playerService;
    }

    public Map<String, String> getClubByName(String name){
        Club club = repository.findByName(name);
        if (club == null)
            return null;

        Map<String, String> clubMap = new HashMap<>();
        clubMap.put("name", club.getName());
        clubMap.put("stadiumName", club.getStadium().getName());
        clubMap.put("points", Integer.toString(club.getPoints()));
        clubMap.put("gamesWon", Integer.toString(club.getGamesWon()));
        clubMap.put("gamesDraw", Integer.toString(club.getGamesDraw()));
        clubMap.put("gamesLost", Integer.toString(club.getGamesLost()));

        return clubMap;
    }

    public List<Map<String, String>> getAllClubs(){
        List<Club> allClubs = repository.findAll();

        allClubs.sort((club1, club2) -> Integer.compare(club2.getPoints(), club1.getPoints()));

        List<Map<String, String>> response = new ArrayList<>();
        for (Club club : allClubs){
            response.add(this.getClubByName(club.getName()));
        }
        return response;
    }

    public List<Map<String, String>> getPlayers(String clubName){
        Club club = repository.findByName(clubName);

        if (club == null)
            return new ArrayList<>();

       return club.getPlayers().stream().map(player ->
               playerService.getPlayer(player.getName()))
               .toList();
    }

    public void resetGames(){
        List<Club> allClubs = repository.findAll();
        for (Club club : allClubs){
            club.setGamesDraw(0);
            club.setGamesLost(0);
            club.setGamesWon(0);
            club.setPoints(0);
        }
        repository.saveAll(allClubs);

        gameRepository.deleteAll();
    }
}
