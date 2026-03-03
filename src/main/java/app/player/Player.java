package app.player;

import app.club.Club;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
@Entity
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String name;

    @ManyToOne(targetEntity = Club.class)
    @JoinColumn(name = "club_id")
    private Club club;

    private int age;

    private int attack;

    private int defence;

    public Player(String name, Club club, int age, int attack, int defence) {
        this.name = name;
        this.club = club;
        this.age = age;
        this.attack = attack;
        this.defence = defence;
    }
}
