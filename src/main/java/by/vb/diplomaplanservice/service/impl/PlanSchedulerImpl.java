package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueSeverity;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import by.vb.diplomaplanservice.service.PlanScheduler;
import by.vb.diplomaplanservice.util.OpeningHoursUtils;
import by.vb.diplomaplanservice.util.TravelTimeUtils;
import com.google.maps.places.v1.Place;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PlanSchedulerImpl implements PlanScheduler {
	@Override
	public List<PlanItem> schedule(final List<PlanItem> initialItems, final Map<PlanItem, PlanItemIssueType> issues,
			final Map<Long, Place> groundedPlaces, final Map<PlanPlace, Place> substitutes,
			final TravelMode travelMode) {
		final Map<PlanPlace, Place> available = new LinkedHashMap<>(substitutes);
		final List<PlanItem> scheduled = new ArrayList<>();
		final Map<LocalDate, List<PlanItem>> days = initialItems.stream()
				.collect(Collectors.groupingBy(PlanItem::getDayDate, LinkedHashMap::new, Collectors.toList()));

		for (final List<PlanItem> dayItems : days.values()) {
			LocalTime cursor = PlanConstants.DAY_START;
			Place previous = null;

			for (final PlanItem item : dayItems) {
				final PlanItemIssueType issue = issues.get(item);
				final Place place = groundedPlaces.get(item.getPlace().getId());
				final Map<PlanPlace, Place> candidates = new LinkedHashMap<>();

				if (issue == null || issue.getSeverity() == PlanItemIssueSeverity.FIXABLE) {
					candidates.put(item.getPlace(), place);
				}

				available.entrySet()
						.stream()
						.sorted(Comparator.comparingInt(entry -> TravelTimeUtils.estimateMinutes(place,
								entry.getValue(), travelMode)))
						.forEach(entry -> candidates.put(entry.getKey(), entry.getValue()));

				for (final Map.Entry<PlanPlace, Place> candidate : candidates.entrySet()) {
					final Optional<LocalTime> start = fit(candidate.getValue(), item, cursor, previous, travelMode);

					if (start.isPresent()) {
						available.remove(candidate.getKey());
						scheduled.add(item.toBuilder()
								.place(candidate.getKey())
								.startTime(start.get())
								.endTime(start.get().plus(Duration.between(item.getStartTime(), item.getEndTime())))
								.build());
						cursor = scheduled.getLast().getEndTime();
						previous = candidate.getValue();
						break;
					}
				}
			}
		}

		return scheduled;
	}

	private Optional<LocalTime> fit(final Place place, final PlanItem item, final LocalTime cursor,
			final Place previous, final TravelMode travelMode) {
		final Duration duration = Duration.between(item.getStartTime(), item.getEndTime());
		final LocalTime earliest = cursor.plusMinutes(TravelTimeUtils.estimateMinutes(previous, place, travelMode));
		final LocalTime base = item.getStartTime().isBefore(earliest) ? earliest : item.getStartTime();

		if (earliest.isBefore(cursor)) {
			return Optional.empty();
		}

		for (long offset = 0; offset <= Duration.between(earliest, PlanConstants.DAY_END).toMinutes();
				offset += PlanConstants.SCHEDULE_STEP_MINUTES) {
			for (final LocalTime start : List.of(base.plusMinutes(offset), base.minusMinutes(offset))) {
				if (!start.isBefore(earliest)
						&& Duration.between(start, PlanConstants.DAY_END).compareTo(duration) >= 0
						&& OpeningHoursUtils.isOpen(place, item.getDayDate(), start, start.plus(duration))) {
					return Optional.of(start);
				}
			}
		}

		return Optional.empty();
	}
}
