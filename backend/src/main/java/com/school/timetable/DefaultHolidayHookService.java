package com.school.timetable;

import com.school.calendar.SchoolEvent;
import com.school.calendar.SchoolEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * ការអនុវត្ត HolidayHookService ភ្ជាប់ទៅនឹងតារាង SCHOOL_EVENT ក្នុង Step 14
 */
@Service
public class DefaultHolidayHookService implements HolidayHookService {

    private static final Logger log = LoggerFactory.getLogger(DefaultHolidayHookService.class);
    private final SchoolEventRepository schoolEventRepository;

    public DefaultHolidayHookService(SchoolEventRepository schoolEventRepository) {
        this.schoolEventRepository = schoolEventRepository;
    }

    @Override
    public boolean isHoliday(String dayOfWeek, Long academicYearId) {
        // SUNDAY ត្រូវបានចាត់ទុកជាថ្ងៃឈប់សម្រាកប្រចាំសប្តាហ៍ជាទូទៅ
        if ("SUNDAY".equalsIgnoreCase(dayOfWeek)) {
            return true;
        }
        return false;
    }

    @Override
    public boolean isHolidayDate(LocalDate date) {
        if (date == null) {
            return false;
        }
        if (date.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
            return true;
        }
        List<SchoolEvent> holidays = schoolEventRepository.findHolidaysBetweenDates(date, date);
        return !holidays.isEmpty();
    }

    @Override
    public Optional<String> getHolidayNameForDate(LocalDate date) {
        if (date == null) {
            return Optional.empty();
        }
        List<SchoolEvent> holidays = schoolEventRepository.findHolidaysBetweenDates(date, date);
        if (!holidays.isEmpty()) {
            return Optional.of(holidays.get(0).getTitle());
        }
        if (date.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
            return Optional.of("ថ្ងៃអាទិត្យ (ទិវាឈប់សម្រាកប្រចាំសប្តាហ៍)");
        }
        return Optional.empty();
    }

    @Override
    public Optional<String> getHolidayName(String dayOfWeek, Long academicYearId) {
        if ("SUNDAY".equalsIgnoreCase(dayOfWeek)) {
            return Optional.of("ថ្ងៃអាទិត្យ (ទិវាសម្រាកប្រចាំសប្តាហ៍)");
        }
        return Optional.empty();
    }
}
