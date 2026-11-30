package com.school.timetable;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Hook Service សម្រាប់ពិនិត្យថ្ងៃឈប់សម្រាក (Holiday Hook)
 * <p>
 * ចំណាំ៖ Hook នេះត្រូវបានរៀបចំទុកជាមុន ដើម្បីងាយស្រួលតភ្ជាប់ជាមួយម៉ូឌុល
 * គ្រប់គ្រងប្រតិទិន និងថ្ងៃឈប់សម្រាកបុណ្យជាតិ (School Calendar & Holidays) នៅជំហានទី ១៤ (Step 14)។
 */
public interface HolidayHookService {

    /**
     * ត្រួតពិនិត្យថាតើថ្ងៃនៃសប្តាហ៍នោះជាថ្ងៃឈប់សម្រាកជាប្រចាំឬទេ
     */
    boolean isHoliday(String dayOfWeek, Long academicYearId);

    /**
     * ត្រួតពិនិត្យតាមកាលបរិច្ឆេទជាក់លាក់ (LocalDate)
     */
    boolean isHolidayDate(LocalDate date);

    /**
     * ផ្តល់ឈ្មោះថ្ងៃបុណ្យ ឬថ្ងៃឈប់សម្រាកតាមកាលបរិច្ឆេទ
     */
    Optional<String> getHolidayNameForDate(LocalDate date);

    /**
     * ផ្តល់ឈ្មោះថ្ងៃបុណ្យ ឬថ្ងៃឈប់សម្រាក
     */
    Optional<String> getHolidayName(String dayOfWeek, Long academicYearId);
}
