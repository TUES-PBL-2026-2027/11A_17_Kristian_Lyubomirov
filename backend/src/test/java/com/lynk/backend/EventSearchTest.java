package com.lynk.backend;

import com.lynk.backend.model.Event;
import com.lynk.backend.repository.EventRepository;
import com.lynk.backend.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class EventSearchTest {
    @Autowired private EventRepository events;
    @Autowired private EventService service;

    @Test
    void allNullAndBlankFiltersReturnEventsWithoutNullableQueryParameters() {
        Event saved = saveEvent("Училищен концерт", "Събитие за ученици", "Музика", "София");

        assertTrue(service.search(null, null, null, null, null).stream().anyMatch(event -> event.getId().equals(saved.getId())));
        assertTrue(service.search("  ", "", null, null, "\t").stream().anyMatch(event -> event.getId().equals(saved.getId())));
    }

    @Test
    void caseInsensitiveCyrillicSearchMatchesTitleAndDescription() {
        Event saved = saveEvent("Среща с Елица", "Разговор за театър", "Култура", "Център");

        assertEquals(1L, service.search("кУЛТУРА", "цЕНТЪР", null, null, "еЛИЦА").stream()
                .filter(event -> event.getId().equals(saved.getId())).count());
        assertEquals(1L, service.search(null, null, null, null, "ТЕАТЪР").stream()
                .filter(event -> event.getId().equals(saved.getId())).count());
    }

    @Test
    void offsetDateTimeBoundsAreInclusiveAndTyped() {
        OffsetDateTime from = OffsetDateTime.now().plusDays(2).withNano(0);
        Event atLowerBound = saveEventAt("Начало", "Граница на филтъра", "Култура", "Център", from);
        Event afterUpperBound = saveEventAt("Късно събитие", "Извън филтъра", "Култура", "Център", from.plusDays(2));

        var matches = service.search(null, null, from, from.plusDays(1), null);

        assertTrue(matches.stream().anyMatch(event -> event.getId().equals(atLowerBound.getId())));
        assertTrue(matches.stream().noneMatch(event -> event.getId().equals(afterUpperBound.getId())));
    }

    private Event saveEvent(String title, String description, String category, String district) {
        return saveEventAt(title, description, category, district, OffsetDateTime.now().plusDays(1));
    }

    private Event saveEventAt(String title, String description, String category, String district, OffsetDateTime startTime) {
        return events.saveAndFlush(new Event(title, description, category, "София", district,
                startTime, null, BigDecimal.ZERO));
    }
}
