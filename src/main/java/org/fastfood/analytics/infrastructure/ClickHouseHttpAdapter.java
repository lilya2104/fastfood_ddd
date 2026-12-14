package org.fastfood.analytics.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

// адаптер для отправки данных в кликхаус по http
@Component
public class ClickHouseHttpAdapter {
    private final RestTemplate restTemplate;
    private final String url;
    private final String username;
    private final String password;

    public ClickHouseHttpAdapter(@Value("${clickhouse.http.url}") String url,
                                 @Value("${clickhouse.username}") String username,
                                 @Value("${clickhouse.password}") String password) {
        // с помощью @Value подставляем значения из application.properties
        this.restTemplate = new RestTemplate(); // встроенный спринг класс для отправки http запросов
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public void insertCompletedOrder(UUID eventId, UUID orderId, LocalDateTime completedAt, double totalAmount) {
        String query = String.format(
                "INSERT INTO completed_orders_stats (event_id, order_id, completed_at, total_amount) VALUES ('%s', '%s', '%s', %s)",
                eventId,
                orderId,
                completedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                totalAmount
        );
        String fullUrl = url + "/?query=" + query + "&user=" + username + "&password=" + password;
        try {
            restTemplate.postForObject(fullUrl, null, String.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

