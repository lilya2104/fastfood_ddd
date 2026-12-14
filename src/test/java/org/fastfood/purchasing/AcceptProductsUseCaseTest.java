package org.fastfood.purchasing;

import org.fastfood.purchasing.application.AcceptProductsUseCase;
import org.fastfood.purchasing.domain.SupplyOrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import java.time.LocalDate;
import java.util.UUID;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

public class AcceptProductsUseCaseTest {
    @Test // срок годности не может быть в прошлом
    void rejectsExpiryInPast() {
        SupplyOrderRepository repo = mock(SupplyOrderRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        AcceptProductsUseCase useCase = new AcceptProductsUseCase(repo, publisher);

        assertThatThrownBy(() -> useCase.execute(UUID.randomUUID(), LocalDate.now().minusDays(5)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("истекший срок годности поставки! сделайте отказ");

        verifyNoInteractions(repo, publisher); // проверка что валидация сработала до следующий событий
    }
}
