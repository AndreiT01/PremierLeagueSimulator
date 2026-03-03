package app.club;

import app.player.Player;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "club")
public class Club {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    @OneToOne
    @JoinColumn(referencedColumnName = "id")
    private Stadium stadium;

    @OneToMany(mappedBy = "club", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<Player> players = new ArrayList<>();

    private int points;

    //losses
    private int gamesLost;

    //wins
    private int gamesWon;

    //draws
    private int gamesDraw;

    public Club(String name, Stadium stadium, List<Player> players, int points, int GL, int GW, int GD) {
        this.name = name;
        this.stadium = stadium;
        this.players = players;
        this.points = points;
        this.gamesLost = GL;
        this.gamesWon = GW;
        this.gamesDraw = GD;
    }

    public int getAttackingRating(){
        if(this.getPlayers() == null)
            return 0;

        int result = 0;
        for (Player player : this.getPlayers()){
            result += player.getAttack();
        }
        return result;
    }

    public int getDefenceRating(){
        if(this.getPlayers() == null)
            return 0;

        return this.getPlayers().stream()
                .mapToInt(Player::getDefence)
                .sum();
    }
}
