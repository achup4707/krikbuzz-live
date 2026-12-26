package com.krikbuzz.backend.config;

import com.krikbuzz.backend.entity.Team;
import com.krikbuzz.backend.entity.Player;
import com.krikbuzz.backend.repository.TeamRepository;
import com.krikbuzz.backend.repository.PlayerRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class TeamPlayerInitializer implements CommandLineRunner {

    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;

    public TeamPlayerInitializer(
            TeamRepository teamRepository,
            PlayerRepository playerRepository) {

        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        Team india = initializeTeam(
                "IND", "India", "IND", "India",
                "IN", "#2563EB", "#FF6B35"
        );

        Team australia = initializeTeam(
                "AUS", "Australia", "AUS", "Australia",
                "AU", "#FACC15", "#15803D"
        );

        initializeIndiaPlayers(india);
        initializeAustraliaPlayers(australia);

        System.out.println("==============================");
        System.out.println("TEAMS AND PLAYERS INITIALIZED");
        System.out.println("India players: "
                + playerRepository.countByTeam_Id("IND"));
        System.out.println("Australia players: "
                + playerRepository.countByTeam_Id("AUS"));
        System.out.println("==============================");
    }

    private Team initializeTeam(
            String id,
            String name,
            String shortName,
            String country,
            String flagCode,
            String primaryColor,
            String secondaryColor) {

        return teamRepository.findById(id)
                .orElseGet(() -> teamRepository.save(
                        new Team(
                                id, name, shortName,
                                country, flagCode,
                                primaryColor, secondaryColor
                        )
                ));
    }

    private void addPlayer(
            String id,
            String name,
            Team team,
            String role,
            String battingStyle,
            String bowlingStyle,
            int jerseyNumber,
            int battingOrder,
            boolean playingXI,
            boolean captain,
            boolean wicketKeeper) {

        if (!playerRepository.existsById(id)) {

            Player player = new Player(
                    id,
                    name,
                    team,
                    role,
                    battingStyle,
                    bowlingStyle,
                    jerseyNumber,
                    battingOrder,
                    playingXI,
                    captain,
                    wicketKeeper,
                    null
            );

            playerRepository.save(player);
        }
    }

    private void initializeIndiaPlayers(Team team) {

        // Playing XI

        addPlayer("IND01", "Rohit Sharma", team,
                "BATTER", "Right-hand bat", "None",
                45, 1, true, true, false);

        addPlayer("IND02", "Shubman Gill", team,
                "BATTER", "Right-hand bat", "None",
                77, 2, true, false, false);

        addPlayer("IND03", "Virat Kohli", team,
                "BATTER", "Right-hand bat", "None",
                18, 3, true, false, false);

        addPlayer("IND04", "Suryakumar Yadav", team,
                "BATTER", "Right-hand bat", "None",
                63, 4, true, false, false);

        addPlayer("IND05", "Rishabh Pant", team,
                "WICKET_KEEPER", "Left-hand bat", "None",
                17, 5, true, false, true);

        addPlayer("IND06", "Hardik Pandya", team,
                "ALL_ROUNDER", "Right-hand bat",
                "Right-arm fast-medium",
                33, 6, true, false, false);

        addPlayer("IND07", "Ravindra Jadeja", team,
                "ALL_ROUNDER", "Left-hand bat",
                "Slow left-arm orthodox",
                8, 7, true, false, false);

        addPlayer("IND08", "Axar Patel", team,
                "ALL_ROUNDER", "Left-hand bat",
                "Slow left-arm orthodox",
                20, 8, true, false, false);

        addPlayer("IND09", "Kuldeep Yadav", team,
                "BOWLER", "Left-hand bat",
                "Left-arm wrist spin",
                23, 9, true, false, false);

        addPlayer("IND10", "Jasprit Bumrah", team,
                "BOWLER", "Right-hand bat",
                "Right-arm fast",
                93, 10, true, false, false);

        addPlayer("IND11", "Arshdeep Singh", team,
                "BOWLER", "Left-hand bat",
                "Left-arm medium-fast",
                2, 11, true, false, false);

        // Reserve players

        addPlayer("IND12", "Sanju Samson", team,
                "WICKET_KEEPER", "Right-hand bat", "None",
                9, 12, false, false, false);

        addPlayer("IND13", "Yashasvi Jaiswal", team,
                "BATTER", "Left-hand bat", "None",
                64, 13, false, false, false);

        addPlayer("IND14", "Mohammed Siraj", team,
                "BOWLER", "Right-hand bat",
                "Right-arm fast",
                73, 14, false, false, false);

        addPlayer("IND15", "Shivam Dube", team,
                "ALL_ROUNDER", "Left-hand bat",
                "Right-arm medium",
                25, 15, false, false, false);
    }

    private void initializeAustraliaPlayers(Team team) {

        // Playing XI

        addPlayer("AUS01", "Travis Head", team,
                "BATTER", "Left-hand bat",
                "Right-arm off spin",
                62, 1, true, false, false);

        addPlayer("AUS02", "David Warner", team,
                "BATTER", "Left-hand bat", "None",
                31, 2, true, false, false);

        addPlayer("AUS03", "Mitchell Marsh", team,
                "ALL_ROUNDER", "Right-hand bat",
                "Right-arm medium-fast",
                8, 3, true, true, false);

        addPlayer("AUS04", "Glenn Maxwell", team,
                "ALL_ROUNDER", "Right-hand bat",
                "Right-arm off spin",
                32, 4, true, false, false);

        addPlayer("AUS05", "Marcus Stoinis", team,
                "ALL_ROUNDER", "Right-hand bat",
                "Right-arm medium",
                17, 5, true, false, false);

        addPlayer("AUS06", "Tim David", team,
                "BATTER", "Right-hand bat", "None",
                8, 6, true, false, false);

        addPlayer("AUS07", "Matthew Wade", team,
                "WICKET_KEEPER", "Left-hand bat", "None",
                13, 7, true, false, true);

        addPlayer("AUS08", "Pat Cummins", team,
                "BOWLER", "Right-hand bat",
                "Right-arm fast",
                30, 8, true, false, false);

        addPlayer("AUS09", "Mitchell Starc", team,
                "BOWLER", "Left-hand bat",
                "Left-arm fast",
                56, 9, true, false, false);

        addPlayer("AUS10", "Adam Zampa", team,
                "BOWLER", "Right-hand bat",
                "Right-arm leg spin",
                88, 10, true, false, false);

        addPlayer("AUS11", "Josh Hazlewood", team,
                "BOWLER", "Left-hand bat",
                "Right-arm fast-medium",
                38, 11, true, false, false);

        // Reserve players

        addPlayer("AUS12", "Cameron Green", team,
                "ALL_ROUNDER", "Right-hand bat",
                "Right-arm fast-medium",
                42, 12, false, false, false);

        addPlayer("AUS13", "Josh Inglis", team,
                "WICKET_KEEPER", "Right-hand bat", "None",
                48, 13, false, false, false);

        addPlayer("AUS14", "Nathan Ellis", team,
                "BOWLER", "Right-hand bat",
                "Right-arm fast-medium",
                12, 14, false, false, false);

        addPlayer("AUS15", "Ashton Agar", team,
                "ALL_ROUNDER", "Left-hand bat",
                "Slow left-arm orthodox",
                46, 15, false, false, false);
    }
}