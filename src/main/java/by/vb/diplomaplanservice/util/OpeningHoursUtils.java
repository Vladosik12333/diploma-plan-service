package by.vb.diplomaplanservice.util;

import com.google.maps.places.v1.Place;
import com.google.maps.places.v1.Place.OpeningHours;
import lombok.experimental.UtilityClass;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@UtilityClass
public class OpeningHoursUtils {
	public static boolean isOpen(final Place place, final LocalDate date, final LocalTime start, final LocalTime end) {
		if (!place.hasRegularOpeningHours()) {
			return true;
		}

		final DayOfWeek dayOfWeek = date.getDayOfWeek();
		final int day = dayOfWeek == DayOfWeek.SUNDAY ? 0 : dayOfWeek.getValue();

		return place.getRegularOpeningHours().getPeriodsList().stream().anyMatch(period -> {
			if (!period.hasClose()) {
				return true;
			}

			final OpeningHours.Period.Point open = period.getOpen();
			final OpeningHours.Period.Point close = period.getClose();

			if (open.getDay() != day && close.getDay() != day) {
				return false;
			}

			final LocalTime from = open.getDay() == day ? LocalTime.of(open.getHour(), open.getMinute()) : LocalTime.MIN;
			final LocalTime to = close.getDay() == day ? LocalTime.of(close.getHour(), close.getMinute()) : LocalTime.MAX;

			return !start.isBefore(from) && !end.isAfter(to);
		});
	}
}
