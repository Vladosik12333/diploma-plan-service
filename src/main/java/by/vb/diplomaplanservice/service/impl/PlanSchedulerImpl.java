package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;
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
	public List<PlanItem> schedule(final List<PlanItem> initialItems, final List<ItemIssue> issues,
			final List<GroundedPlace> groundedPlaces, final List<GroundedPlace> substitutes,
			final TravelMode travelMode) {
		final List<GroundedPlace> available = new ArrayList<>(substitutes);
		final List<PlanItem> scheduled = new ArrayList<>();

		final Map<LocalDate, List<PlanItem>> days = initialItems.stream()
				.collect(Collectors.groupingBy(PlanItem::getDayDate, LinkedHashMap::new, Collectors.toList()));

		for (final List<PlanItem> dayItems : days.values()) {
			LocalTime cursor = PlanConstants.DAY_START;
			Place previous = null;

			for (final PlanItem item : dayItems) {
				final PlanItemIssueType issue = issues.stream()
						.filter(itemIssue -> itemIssue.item().getId().equals(item.getId()))
						.map(ItemIssue::type)
						.findFirst()
						.orElse(null);
				final Place place = groundedPlaces.stream()
						.filter(grounded -> grounded.planPlace().getId().equals(item.getPlace().getId()))
						.map(GroundedPlace::place)
						.findFirst()
						.orElse(null);
				final List<GroundedPlace> candidates = new ArrayList<>();

				if (issue == null || issue.getSeverity() == PlanItemIssueSeverity.FIXABLE) {
					candidates.add(new GroundedPlace(item.getPlace(), place));
				}

				available.stream()
						.sorted(Comparator.comparingInt(substitute -> TravelTimeUtils.estimateMinutes(place,
								substitute.place(), travelMode)))
						.forEach(candidates::add);

				for (final GroundedPlace candidate : candidates) {
					final Optional<LocalTime> start = fit(candidate.place(), item, cursor, previous, travelMode);

					if (start.isPresent()) {
						available.remove(candidate);
						scheduled.add(item.toBuilder()
								.place(candidate.planPlace())
								.startTime(start.get())
								.endTime(start.get().plus(Duration.between(item.getStartTime(), item.getEndTime())))
								.build());
						cursor = scheduled.getLast().getEndTime();
						previous = candidate.place();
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
