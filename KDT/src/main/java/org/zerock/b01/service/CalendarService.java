package org.zerock.b01.service;

import org.zerock.b01.dto.CalendarDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface CalendarService {
    Map<LocalDate, List<CalendarDTO>> getGamesByYearMonth(String month, List<String> tags, boolean demo, boolean korean);
}
