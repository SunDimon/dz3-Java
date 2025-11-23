import java.util.List;
import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        // Пробуем разные пути к файлу
        String[] possiblePaths = {
                "./data/fakePlayers.csv"
        };

        ChampionshipResolver resolver = null;

        for (String path : possiblePaths) {
            resolver = new ChampionshipResolver(path);
            if (!resolver.getPlayers().isEmpty()) {
                System.out.println("Файл найден: " + path);
                break;
            }
        }

        if (resolver == null || resolver.getPlayers().isEmpty()) {
            System.out.println("Файл не найден! Проверьте путь к fakePlayers.csv");
            System.out.println("Положите файл в одну из папок:");
            for (String path : possiblePaths) {
                System.out.println("  - " + path);
            }
            return;
        }

        System.out.println("=== РЕЗУЛЬТАТЫ АНАЛИЗА ЧЕМПИОНАТА ===\n");
        System.out.println("Всего игроков: " + resolver.getPlayers().size());

        // Тестирование всех методов интерфейса
        testResolverMethods(resolver);

        // ЗАПУСК ГРАФИКА - ВАРИАНТ 2
        launchVariant2Chart(resolver);
    }

    private static void testResolverMethods(ChampionshipResolver resolver) {
        // 1. Количество игроков без агентства
        System.out.println("1. Игроков без агентства: " + resolver.getCountWithoutAgency());

        // 2. Максимальное число голов защитника
        System.out.println("2. Максимум голов защитника: " + resolver.getMaxDefenderGoalsCount());

        // 3. Позиция самого дорогого немецкого игрока
        System.out.println("3. Позиция дорогого немца: " + resolver.getTheExpensiveGermanPlayerPosition());

        // 4. Игроки по позициям
        Map<String, String> playersByPosition = resolver.getPlayersByPosition();
        System.out.println("4. Игроки по позициям:");
        playersByPosition.forEach((position, names) ->
                System.out.println("   " + position + ": " + names.split(",").length + " игроков"));

        // 5. Команды чемпионата
        Set<String> teams = resolver.getTeams();
        System.out.println("5. Команд в чемпионате: " + teams.size());

        // 6. Топ-5 команд по голам
        Map<String, Integer> topTeams = resolver.getTop5TeamsByGoalsCount();
        System.out.println("6. Топ-5 команд по голам:");
        topTeams.forEach((team, goals) ->
                System.out.println("   " + team + ": " + goals + " голов"));

        // 7. Агентство с наименьшим числом игроков
        System.out.println("7. Агентство с минимум игроков: " + resolver.getAgencyWithMinPlayersCount());

        // 8. Самая грубая команда
        System.out.println("8. Самая грубая команда: " + resolver.getTheRudestTeam());
    }

    private static void launchVariant2Chart(ChampionshipResolver resolver) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ВАРИАНТ 2: Топ-10 команд по трансферной стоимости");
        System.out.println("=".repeat(60));

        try {
            // Создаем столбчатую диаграмму
            ChartVisualization.createTransferCostBarChart(resolver);

            System.out.println("График открыт в отдельном окне...");
            System.out.println("Закройте графическое окно для завершения программы.");

        } catch (Exception e) {
            System.err.println("Ошибка при создании графика: " + e.getMessage());
            System.out.println("Убедитесь, что JFreeChart добавлен в classpath");

            // Показываем текстовую версию как запасной вариант
            System.out.println("\nТекстовая версия топ-10 команд:");
            showTextVersion(resolver);
        }
    }

    private static void showTextVersion(ChampionshipResolver resolver) {
        Map<String, Long> teamCosts = resolver.getPlayers().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Player::getTeam,
                        java.util.stream.Collectors.summingLong(Player::getTransferCost)
                ));

        teamCosts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> {
                    long costInMillions = entry.getValue() / 1_000_000;
                    System.out.printf("%-25s: %3d млн.€%n", entry.getKey(), costInMillions);
                });
    }
}