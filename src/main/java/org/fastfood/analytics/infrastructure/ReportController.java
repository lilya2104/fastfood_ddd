package org.fastfood.analytics.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// отправляет и обрабатывает http-запросы, формирует sql для кликхауса. входной адаптер
@Controller
public class ReportController {
    private final RestTemplate restTemplate;
    private final String clickHouseHttpUrl;
    private final String username;
    private final String password;

    public ReportController(@Value("${clickhouse.http.url}") String clickHouseHttpUrl,
                            @Value("${clickhouse.username}") String username,
                            @Value("${clickhouse.password}") String password) {
        this.restTemplate = new RestTemplate(); // стандартный http клиент в спринге
        this.clickHouseHttpUrl = clickHouseHttpUrl;
        this.username = username;
        this.password = password;
    }

    @GetMapping("/analytics/report")
    public String showReport(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            Model model) {
        String whereSql = buildWhere(from, to);
        String aggSql = "SELECT count() AS cnt, sum(total_amount) AS total " +
                "FROM completed_orders_stats FINAL" + whereSql;
        int count = 0;
        double total = 0.0;

        try {
            String response = queryClickHouse(aggSql);
            if (response != null && !response.isEmpty()) {
                String[] parts = response.trim().split("\t");
                if (parts.length >= 2) {
                    count = Integer.parseInt(parts[0]);
                    total = Double.parseDouble(parts[1]);
                }
            }
        } catch (Exception e) {
            model.addAttribute("error", "ошибка получения агрегата из ClickHouse: " + e.getMessage());
        }

        String sql = "SELECT order_id, completed_at, total_amount " +
                "FROM completed_orders_stats FINAL" + whereSql + " ORDER BY completed_at DESC";
        List<Map<String, String>> orders = new ArrayList<>();
        try {
            String response = queryClickHouse(sql);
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
        } catch (Exception e) {
            model.addAttribute("error", "ошибка получения данных из ClickHouse!");
        }
        model.addAttribute("count", count);
        model.addAttribute("total", total);
        model.addAttribute("orders", orders);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "analytics/report";
    }


    private String buildWhere(LocalDate from, LocalDate to) {
        List<String> conditions = new ArrayList<>();
        if (from != null) {
            conditions.add("completed_at >= '" + from.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "'");
        }
        if (to != null) {
            conditions.add("completed_at < '" + to.plusDays(1).atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "'");
        }
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    private String queryClickHouse(String sql) {
        String url = clickHouseHttpUrl + "/?query=" + sql + "&user=" + username + "&password=" + password;
        return restTemplate.getForObject(url, String.class);
    }
}
