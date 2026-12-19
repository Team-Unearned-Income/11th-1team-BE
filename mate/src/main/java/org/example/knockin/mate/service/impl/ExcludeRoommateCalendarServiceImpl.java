package org.example.knockin.mate.service.impl;

import java.time.LocalDateTime;
import java.util.function.UnaryOperator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.mate.entity.ExcludeRoommateCalendar;
import org.example.knockin.mate.entity.RepeatRoommateCalendar;
import org.example.knockin.mate.repository.ExcludeRoommateCalendarRepository;
import org.example.knockin.mate.repository.row.RepeatCalendarExcludeRow;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExcludeRoommateCalendarServiceImpl {

    private final ExcludeRoommateCalendarRepository excludeRoommateCalendarRepository;

    public ExcludeRoommateCalendar save(RepeatRoommateCalendar repeatCalendar, LocalDateTime excludeAt) {
        ExcludeRoommateCalendar excludeCalendar = ExcludeRoommateCalendar.builder()
                .repeatRoommateCalendar(repeatCalendar)
                .excludeAt(excludeAt)
                .build();
        return excludeRoommateCalendarRepository.save(excludeCalendar);
    }

    public void deleteAll(RepeatRoommateCalendar repeatCalendar) {
        excludeRoommateCalendarRepository.deleteByRepeatRoommateCalendar(repeatCalendar);
    }

    public void remapAll(RepeatRoommateCalendar repeatCalendar, UnaryOperator<LocalDateTime> shift) {
        excludeRoommateCalendarRepository.findAllByRepeatRoommateCalendar(repeatCalendar)
                .forEach(exclusion -> move(exclusion, repeatCalendar, shift));
    }

    public void moveFollowing(RepeatRoommateCalendar source, RepeatRoommateCalendar target,
                              LocalDateTime from, UnaryOperator<LocalDateTime> shift) {
        excludeRoommateCalendarRepository.findAllByRepeatRoommateCalendar(source).stream()
                .filter(exclusion -> !exclusion.getExcludeAt().isBefore(from))
                .forEach(exclusion -> move(exclusion, target, shift));
    }

    private void move(ExcludeRoommateCalendar exclusion, RepeatRoommateCalendar target,
                      UnaryOperator<LocalDateTime> shift) {
        LocalDateTime shifted = shift.apply(exclusion.getExcludeAt());
        if (shifted == null) {
            // The edited monthly rule skips this month (for example, February 31).
            excludeRoommateCalendarRepository.delete(exclusion);
        } else {
            exclusion.moveTo(target, shifted);
        }
    }

    public boolean exists(RepeatRoommateCalendar repeatCalendar, LocalDateTime excludeAt) {
        return excludeRoommateCalendarRepository.existsByRepeatRoommateCalendarAndExcludeAt(repeatCalendar, excludeAt);
    }

    public List<RepeatCalendarExcludeRow> findRepeatCalendarExcludes(List<Long> repeatCalendarIds) {
        return excludeRoommateCalendarRepository.findRepeatCalendarExcludes(repeatCalendarIds);
    }
}
