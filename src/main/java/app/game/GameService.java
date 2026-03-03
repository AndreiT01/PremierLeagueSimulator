package app.game;

import app.club.Club;
import app.club.ClubRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class GameService {
    private final GameRepository gameRepository;
    private final ClubRepository clubRepository;

    public GameService(GameRepository gameRepository, ClubRepository clubRepository) {
        this.gameRepository = gameRepository;
        this.clubRepository = clubRepository;
    }

    public List<Map<String, Object>> getAllGames() {
        return gameRepository.findAll().stream()
                .map(this::mapGameToResponse)
                .toList();
    }

    public Map<String, Object> getGameById(Long id) {
        Optional<Game> game = gameRepository.findById(id);

        if (game.isEmpty()) {
            return null;
        }

        return mapGameToResponse(game.get());
    }

    //helper method
    private Map<String, Object> mapGameToResponse(Game game) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", game.getId());
        response.put("homeClub", game.getHomeClub().getName());
        response.put("awayClub", game.getAwayClub().getName());
        response.put("homeScore", game.getHomeScore());
        response.put("awayScore", game.getAwayScore());
        response.put("isPlayed", game.isPlayed());
        return response;
    }

    public Game createGame(String homeClubName, String awayClubName){
        Club homeClub = clubRepository.findByName(homeClubName);
        Club awayClub = clubRepository.findByName(awayClubName);
        Game game = new Game();
        game.setHomeClub(homeClub);
        game.setAwayClub(awayClub);
        gameRepository.save(game);
        return game;
    }

    private boolean hasPlayedTwice(Club club1, Club club2) {
        long matchesPlayed = gameRepository.findAll().stream()
                .filter(game ->
                        (game.getHomeClub().getName().equals(club1.getName()) && game.getAwayClub().getName().equals(club2.getName())) ||
                                (game.getHomeClub().getName().equals(club2.getName()) && game.getAwayClub().getName().equals(club1.getName()))
                )
                .count();

        return matchesPlayed >= 2;
    }

    public Game playGame(String homeClubName, String awayClubName){

        Club homeClubCheck = clubRepository.findByName(homeClubName);
        Club awayClubCheck = clubRepository.findByName(awayClubName);

        if (homeClubCheck == null || awayClubCheck == null || homeClubCheck.getName().equals(awayClubCheck.getName())) {
            return null;
        }

        if (hasPlayedTwice(homeClubCheck, awayClubCheck)) {
            return null;
        }

        Game game = createGame(homeClubName, awayClubName);
        Club homeClub = game.getHomeClub();
        Club awayClub = game.getAwayClub();

        int homeTeamRating = homeClub.getAttackingRating() - awayClub.getDefenceRating() + 100;
        float homeTeamGoalChance = 0.f;
        if(homeTeamRating < 0){
            homeTeamGoalChance = 1.f;
        }else{
            if (homeClub.getAttackingRating() == 0) {
                homeTeamGoalChance = 0.f;
            }
            else homeTeamGoalChance = (homeTeamRating * 100f) / homeClub.getAttackingRating();
        }

        int awayTeamRating = awayClub.getAttackingRating() - homeClub.getDefenceRating() + 100;
        float awayTeamGoalChance = 0.f;
        if(awayTeamRating < 0){
            awayTeamGoalChance = 1.f;
        }else{
            if (awayClub.getAttackingRating() == 0) {
                awayTeamGoalChance = 0.f;
            }
            else awayTeamGoalChance = (awayTeamRating * 100f) / awayClub.getAttackingRating();
        }

        int homeGoals = 0;
        int awayGoals = 0;

        for(int i = 0; i < 90; i+=10){
            int homeChance = (int) (Math.random() * 100);
            int awayChance = (int) (Math.random() * 100);

            if(homeTeamGoalChance > homeChance - 10)
                homeGoals++;
            if(awayTeamGoalChance > awayChance - 5)
                awayGoals++;
        }

        if(homeGoals > awayGoals){
            homeClub.setGamesWon(homeClub.getGamesWon() + 1);
            homeClub.setPoints(homeClub.getPoints() + 3);
            awayClub.setGamesLost(awayClub.getGamesLost() + 1);
        } else if (homeGoals < awayGoals) {
            homeClub.setGamesLost(homeClub.getGamesLost() + 1);
            awayClub.setGamesWon(awayClub.getGamesWon() + 1);
            awayClub.setPoints(awayClub.getPoints() + 3);
        }else {
            homeClub.setGamesDraw(homeClub.getGamesDraw() + 1);
            homeClub.setPoints(homeClub.getPoints() + 1);
            awayClub.setGamesDraw(awayClub.getGamesDraw() + 1);
            awayClub.setPoints(awayClub.getPoints() + 1);
        }

        clubRepository.save(homeClub);
        clubRepository.save(awayClub);

        game.setPlayed(true);
        game.setHomeScore(homeGoals);
        game.setAwayScore(awayGoals);

        gameRepository.save(game);

        return game;
    }

    public List<Map<String, Object>> playMatchweek() {
        List<Club> allClubs = clubRepository.findAll();
        java.util.Collections.shuffle(allClubs);

        List<Map<String, Object>> matchweekResults = new ArrayList<>();

        for (int i = 0; i < allClubs.size(); i += 2) {
            Club homeClub = allClubs.get(i);
            Club awayClub = allClubs.get(i + 1);

            Game simulatedGame = playGame(homeClub.getName(), awayClub.getName());

            if (simulatedGame != null) {
                matchweekResults.add(mapGameToResponse(simulatedGame));
            }
        }

        return matchweekResults;
    }

    public List<Map<String, Object>> getMatchHistoryForClub(String clubName) {
        List<Game> clubGames = gameRepository.findByHomeClubNameOrAwayClubName(clubName, clubName);

        return clubGames.stream()
                .map(this::mapGameToResponse)
                .toList();
    }
}
