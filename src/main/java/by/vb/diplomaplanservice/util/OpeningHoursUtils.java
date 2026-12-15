package by.vb.diplomaplanservice.util;

import com.google.common.collect.Range;
import com.google.common.collect.RangeSet;
import com.google.common.collect.TreeRangeSet;
import com.google.maps.places.v1.Place;
import com.google.maps.places.v1.Place.OpeningHours;
import lombok.experimental.UtilityClass;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@UtilityClass
public class OpeningHoursUtils {
	public static RangeSet<LocalTime> openRanges(final Place place, final LocalDate date) {
		final DayOfWeek dayOfWeek = date.getDayOfWeek();
		final int day = dayOfWeek == DayOfWeek.SUNDAY ? 0 : dayOfWeek.getValue();
		final RangeSet<LocalTime> ranges = TreeRangeSet.create();

		if (!place.hasRegularOpeningHours()) {
			ranges.add(Range.closed(LocalTime.MIN, LocalTime.MAX));
			return ranges;
		}

		for (final OpeningHours.Period period : place.getRegularOpeningHours().getPeriodsList()) {
			if (!period.hasClose()) {
				ranges.add(Range.closed(LocalTime.MIN, LocalTime.MAX));
				continue;
			}

			final OpeningHours.Period.Point open = period.getOpen();
			final OpeningHours.Period.Point close = period.getClose();

			if (open.getDay() != day && close.getDay() != day) {
				continue;
			}

			ranges.add(Range.closed(
					open.getDay() == day ? LocalTime.of(open.getHour(), open.getMinute()) : LocalTime.MIN,
					close.getDay() == day ? LocalTime.of(close.getHour(), close.getMinute()) : LocalTime.MAX));
		}

		return ranges;
	}

	public static boolean isOpen(final Place place, final LocalDate date, final LocalTime start, final LocalTime end) {
		return openRanges(place, date).encloses(Range.closed(start, end));
	}
}
