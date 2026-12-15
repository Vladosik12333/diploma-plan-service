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
import com.google.common.collect.Range;
import com.google.common.collect.RangeSet;
import com.google.common.collect.TreeRangeSet;
import com.google.maps.places.v1.Place;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class PlanSchedulerImpl implements PlanScheduler {
	@Override
	public List<PlanItem> schedule(
			final List<PlanItem> initialItems, final Map<PlanItem, PlanItemIssueType> issues,
			final Map<Long, Place> groundedPlaces, final Map<PlanPlace, Place> substitutes,
			final TravelMode travelMode
	) {
		final Map<PlanPlace, Place> available = new LinkedHashMap<>(substitutes);
		final List<PlanItem> scheduled = new ArrayList<>();

		for (final PlanItem item : initialItems) {
			final PlanItemIssueType issue = issues.get(item);

			if (issue == null) {
				scheduled.add(item.toBuilder().build());
				continue;
			}

			final Place place = groundedPlaces.get(item.getPlace().getId());

			if (issue.getSeverity() == PlanItemIssueSeverity.FIXABLE) {
				final Duration duration = Duration.between(item.getStartTime(), item.getEndTime());
				final RangeSet<LocalTime> free = TreeRangeSet.create(
						OpeningHoursUtils.openRanges(place, item.getDayDate()));

				free.remove(Range.lessThan(PlanConstants.DAY_START));
				free.remove(Range.greaterThan(PlanConstants.DAY_END));

				for (final PlanItem other : initialItems) {
					if (other == item || !other.getDayDate().equals(item.getDayDate())) {
						continue;
					}

					final Place otherPlace = groundedPlaces.get(other.getPlace().getId());
					final LocalTime busyFrom = other.getStartTime()
							.minusMinutes(
									TravelTimeUtils.estimateMinutes(place, otherPlace, travelMode));
					final LocalTime busyTo = other.getEndTime()
							.plusMinutes(
									TravelTimeUtils.estimateMinutes(otherPlace, place, travelMode));

					free.remove(Range.open(
							busyFrom.isAfter(other.getStartTime()) ? LocalTime.MIN : busyFrom,
							busyTo.isBefore(other.getEndTime()) ? LocalTime.MAX : busyTo));
				}

				final Optional<LocalTime> start = free.asRanges()
						.stream()
						.filter(range -> Duration.between(range.lowerEndpoint(),
								range.upperEndpoint()).compareTo(duration) >= 0)
						.map(range -> {
							final LocalTime latest = range.upperEndpoint().minus(duration);

							return item.getStartTime().isBefore(range.lowerEndpoint()) ?
									range.lowerEndpoint() :
									item.getStartTime().isAfter(latest) ? latest :
											item.getStartTime();
						})
						.min(Comparator.comparing(
								candidate -> Duration.between(candidate, item.getStartTime())
										.abs()));

				start.ifPresent(localTime -> scheduled.add(item.toBuilder()
						.startTime(localTime)
						.endTime(localTime.plus(duration))
						.build()));
			} else {
				available.entrySet()
						.stream()
						.filter(candidate -> OpeningHoursUtils.isOpen(candidate.getValue(),
								item.getDayDate(), item.getStartTime(), item.getEndTime()))
						.min(Comparator.comparingInt(
								candidate -> TravelTimeUtils.estimateMinutes(place,
										candidate.getValue(), travelMode)))
						.map(Map.Entry::getKey)
						.ifPresent(substitute -> {
							available.remove(substitute);
							scheduled.add(PlanItem.builder()
									.place(substitute)
									.dayDate(item.getDayDate())
									.startTime(item.getStartTime())
									.endTime(item.getEndTime())
									.build());
						});
			}
		}

		return scheduled;
	}
}
