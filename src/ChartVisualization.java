import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.*;
import java.util.Map;
import java.util.stream.Collectors;

public class ChartVisualization {

    public static void createTransferCostBarChart(ChampionshipResolver resolver) {
        // Собираем данные для топ-10 команд
        Map<String, Long> teamCosts = resolver.getPlayers().stream()
                .collect(Collectors.groupingBy(
                        Player::getTeam,
                        Collectors.summingLong(Player::getTransferCost)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        java.util.LinkedHashMap::new
                ));

        System.out.println("Данные для графика:");
        teamCosts.forEach((team, cost) -> {
            double costInMillions = cost / 1_000_000.0;
            System.out.printf("  %-25s: %.1f млн.€%n", team, costInMillions);
        });

        // Создаем dataset для столбчатой диаграммы
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        teamCosts.forEach((team, cost) -> {
            double costInMillions = cost / 1_000_000.0;
            dataset.addValue(costInMillions, "Трансферная стоимость", team);
        });

        // Создаем столбчатую диаграмму
        JFreeChart chart = ChartFactory.createBarChart(
                "ТОП-10 КОМАНД ПО ТРАНСФЕРНОЙ СТОИМОСТИ", // заголовок
                "Команды",                               // ось X
                "Трансферная стоимость (млн. €)",        // ось Y
                dataset,                                 // данные
                PlotOrientation.VERTICAL,                // ориентация
                true,                                    // легенда
                true,                                    // tooltips
                false                                    // URLs
        );

        // Настраиваем внешний вид
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.BLACK);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);

        // Настраиваем рендерер для столбцов
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(65, 105, 225)); // Royal Blue
        renderer.setShadowVisible(true);
        renderer.setShadowPaint(Color.GRAY);
        renderer.setItemMargin(0.1);

        // Градиентная заливка для столбцов
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());

        // Настраиваем шрифты
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 18));
        plot.getDomainAxis().setLabelFont(new Font("SansSerif", Font.BOLD, 14));
        plot.getRangeAxis().setLabelFont(new Font("SansSerif", Font.BOLD, 14));
        plot.getDomainAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        plot.getRangeAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 12));

        // Настраиваем легенду
        chart.getLegend().setItemFont(new Font("SansSerif", Font.PLAIN, 12));

        // Отображаем диаграмму
        showChart(chart, "Трансферные стоимости команд", 900, 600);
    }

    private static void showChart(JFreeChart chart, String title, int width, int height) {
        ChartFrame frame = new ChartFrame(title, chart);
        frame.pack();
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null); // Центрируем окно
        frame.setVisible(true);
    }
}