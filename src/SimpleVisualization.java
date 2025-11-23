import java.util.Map;
import java.util.stream.Collectors;

public class SimpleVisualization {
    
    public static void showPositionDistribution(ChampionshipResolver resolver) {
        System.out.println("\n=== РАСПРЕДЕЛЕНИЕ ИГРОКОВ ПО ПОЗИЦИЯМ (Вариант 1) ===");
        
        Map<String, Long> positionCounts = resolver.getPlayers().stream()
                .collect(Collectors.groupingBy(
                        Player::getPosition,
                        Collectors.counting()
                ));
        
        long totalPlayers = resolver.getPlayers().size();
        
        positionCounts.forEach((position, count) -> {
            double percentage = (double) count / totalPlayers * 100;
            System.out.printf("%-15s: %2d игроков (%5.1f%%) %s%n", 
                position, count, percentage, getProgressBar(percentage));
        });
    }
    
    public static void showTopTeamsByTransferCost(ChampionshipResolver resolver) {
        System.out.println("\n=== ТОП-10 КОМАНД ПО ТРАНСФЕРНОЙ СТОИМОСТИ (Вариант 2) ===");
        
        Map<String, Long> teamCosts = resolver.getPlayers().stream()
                .collect(Collectors.groupingBy(
                        Player::getTeam,
                        Collectors.summingLong(Player::getTransferCost)
                ));
        
        teamCosts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> {
                    long costInMillions = entry.getValue() / 1_000_000;
                    System.out.printf("%-25s: %3d млн.%n", 
                        entry.getKey(), costInMillions);
                });
    }
    
    public static void showGoalsVsCostForForwards(ChampionshipResolver resolver) {
        System.out.println("\n=== ЗАВИСИМОСТЬ ГОЛОВ ОТ СТОИМОСТИ (НАПАДАЮЩИЕ) (Вариант 3) ===");
        
        var forwards = resolver.getPlayers().stream()
                .filter(player -> "FORWARD".equalsIgnoreCase(player.getPosition()))
                .sorted((p1, p2) -> Long.compare(p1.getTransferCost(), p2.getTransferCost()))
                .collect(Collectors.toList());
        
        System.out.println("Всего нападающих: " + forwards.size());
        System.out.println("Стоимость (млн) | Голы | Игрок");
        System.out.println("--------------------------------");
        
        forwards.forEach(player -> {
            long costInMillions = player.getTransferCost() / 1_000_000;
            System.out.printf("%15d | %4d | %s%n",
                costInMillions, player.getGoals(), player.getName());
        });
    }
    
    public static void showNationalityDistribution(ChampionshipResolver resolver) {
        System.out.println("\n=== РАСПРЕДЕЛЕНИЕ ИГРОКОВ ПО НАЦИОНАЛЬНОСТЯМ (Вариант 4) ===");
        
        Map<String, Long> nationalityCounts = resolver.getPlayers().stream()
                .collect(Collectors.groupingBy(
                        Player::getNationality,
                        Collectors.counting()
                ));
        
        long totalPlayers = resolver.getPlayers().size();
        
        nationalityCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> {
                    double percentage = (double) entry.getValue() / totalPlayers * 100;
                    System.out.printf("%-40s: %2d игроков (%5.1f%%) %s%n", 
                        entry.getKey(), entry.getValue(), percentage, getProgressBar(percentage));
                });
    }
    
    private static String getProgressBar(double percentage) {
        int bars = (int) (percentage / 2);
        int maxBars = 50;
        int actualBars = Math.min(bars, maxBars);
        
        StringBuilder progressBar = new StringBuilder();
        progressBar.append("[");
        for (int i = 0; i < actualBars; i++) {
            progressBar.append("=");
        }
        for (int i = actualBars; i < maxBars; i++) {
            progressBar.append(" ");
        }
        progressBar.append("]");
        
        return progressBar.toString();
    }
}