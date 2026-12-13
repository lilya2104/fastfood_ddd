package org.fastfood.analytics.infrastructure;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class ReportController {
    private final RestTemplate restTemplate;
    private final String clickHouseHttpUrl;
    private final String username;
    private final String password;

    public ReportController(@Value("${clickhouse.http.url}") String clickHouseHttpUrl,
                            @Value("${clickhouse.username}") String username,
                            @Value("${clickhouse.password}") String password) {
        this.restTemplate = new RestTemplate();
        this.clickHouseHttpUrl = clickHouseHttpUrl;
        this.username = username;
        this.password = password;
    }

    @GetMapping("/analytics/report")
    public String showReport(Model model) {

        String sql = "SELECT order_id, completed_at, total_amount FROM completed_orders_stats ORDER BY completed_at DESC";

        String url = clickHouseHttpUrl + "/?query=" + sql + "&user=" + username + "&password=" + password;

        try {
            String response = restTemplate.getForObject(url, String.class);

            // парсинг полученной строки
            List<Map<String, String>> orders = new ArrayList<>();

            if (response != null && !response.isEmpty()) {
                String[] lines = response.split("\n");
                for (String line : lines) {
                    String[] parts = line.split("\t");
                    if (parts.length >= 3) {
                        Map<String, String> order = Map.of(
                                "order_id", parts[0],
                                "completed_at", parts[1],
                                "total_amount", parts[2]
                        );
                        orders.add(order);
                    }
                }
            }

            model.addAttribute("orders", orders);

        } catch (Exception e) {
            model.addAttribute("error", "ошибка получения данных из ClickHouse!");
        }

        return "analytics/report";
    }
}
