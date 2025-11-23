import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class ChampionshipResolver implements IResolver {
    private List<Player> players;

    public ChampionshipResolver(String filename) {
        this.players = loadPlayersFromFile(filename);
    }

    private List<Player> loadPlayersFromFile(String filename) {
        try {
            return Files.lines(Paths.get(filename))
                    .skip(1)
                    .map(line -> line.split(";", -1))
                    .filter(parts -> parts.length >= 12)
                    .map(parts -> new Player(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            parts[5].trim().isEmpty() ? "" : parts[5].trim(),
                            parseLongSafe(parts[6]),
                            parseIntSafe(parts[7]),
                            parseIntSafe(parts[8]),
                            parseIntSafe(parts[9]),
                            parseIntSafe(parts[10]),
                            parseIntSafe(parts[11])
                    ))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private long parseLongSafe(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private int parseIntSafe(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    @Override
    public int getCountWithoutAgency() {
        return (int) players.stream()
                .filter(player -> player.getAgency() == null || 
                                 player.getAgency().isEmpty())
                .count();
    }

    @Override
    public int getMaxDefenderGoalsCount() {
        return players.stream()
                .filter(player -> "DEFENDER".equalsIgnoreCase(player.getPosition()))
                .mapToInt(Player::getGoals)
                .max()
                .orElse(0);
    }

    @Override
    public String getTheExpensiveGermanPlayerPosition() {
        Optional<Player> expensiveGermanPlayer = players.stream()
                .filter(player -> "Germany".equalsIgnoreCase(player.getNationality()))
                .max(Comparator.comparingLong(Player::getTransferCost));

        return expensiveGermanPlayer.map(player -> translatePositionToRussian(player.getPosition()))
                                   .orElse("Не найден");
    }

    private String translatePositionToRussian(String position) {
        switch (position.toUpperCase()) {
            case "GOALKEEPER": return "Вратарь";
            case "DEFENDER": return "Защитник";
            case "MIDFIELD": return "Полузащитник";
            case "FORWARD": return "Нападающий";
            default: return position;
        }
    }

    @Override
    public Map<String, String> getPlayersByPosition() {
        return players.stream()
                .collect(Collectors.groupingBy(
                        Player::getPosition,
                        Collectors.mapping(
                                Player::getName,
                                Collectors.joining(", ")
                        )
                ));
    }

    @Override
    public Set<String> getTeams() {
        return players.stream()
                .map(Player::getTeam)
                .collect(Collectors.toSet());
    }

    @Override
    public Map<String, Integer> getTop5TeamsByGoalsCount() {
        return players.stream()
                .collect(Collectors.groupingBy(
                        Player::getTeam,
                        Collectors.summingInt(Player::getGoals)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    @Override
    public String getAgencyWithMinPlayersCount() {
        Map<String, Long> agencyCounts = players.stream()
                .filter(player -> player.getAgency() != null && 
                                 !player.getAgency().isEmpty())
                .collect(Collectors.groupingBy(
                        Player::getAgency,
                        Collectors.counting()
                ));

        return agencyCounts.entrySet()
                .stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Не найдено");
    }

    @Override
    public String getTheRudestTeam() {
        Map<String, Double> teamRedCardsAvg = players.stream()
                .collect(Collectors.groupingBy(
                        Player::getTeam,
                        Collectors.averagingInt(Player::getRedCards)
                ));

        return teamRedCardsAvg.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Не найдено");
    }
}