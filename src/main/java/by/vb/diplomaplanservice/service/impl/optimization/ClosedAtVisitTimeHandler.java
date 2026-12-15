package by.vb.diplomaplanservice.service.impl.optimization;

import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.dto.OptimizationContext;
import by.vb.diplomaplanservice.service.OptimizationHandler;
import com.google.maps.places.v1.Place;
import com.google.maps.places.v1.Place.OpeningHours;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class ClosedAtVisitTimeHandler extends OptimizationHandler {
	@Override
	public boolean handle(final OptimizationContext context) {
		for (final PlanItem item : context.items()) {
			final Place place = context.groundedPlaces().get(item.getPlace().getId());

			if (place.hasRegularOpeningHours() && !isOpen(place.getRegularOpeningHours(), item)) {
				context.issues().put(item, PlanItemIssueType.CLOSED_AT_VISIT_TIME);
			}
		}

		return handleNext(context);
	}

	private boolean isOpen(final OpeningHours hours, final PlanItem item) {
		final DayOfWeek dayOfWeek = item.getDayDate().getDayOfWeek();
		final int day = dayOfWeek == DayOfWeek.SUNDAY ? 0 : dayOfWeek.getValue();

		return hours.getPeriodsList().stream().anyMatch(period -> {
			if (!period.hasClose()) {
				return true;
			}

			final OpeningHours.Period.Point open = period.getOpen();
			final OpeningHours.Period.Point close = period.getClose();

			if (open.getDay() != day && close.getDay() != day) {
				return false;
			}

			final LocalTime from = open.getDay() == day
					? LocalTime.of(open.getHour(), open.getMinute())
					: LocalTime.MIN;
			final LocalTime to = close.getDay() == day
					? LocalTime.of(close.getHour(), close.getMinute())
					: LocalTime.MAX;

			return !item.getStartTime().isBefore(from) && !item.getEndTime().isAfter(to);
		});
	}
}
