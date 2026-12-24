package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlacesConstants;
import by.vb.diplomaplanservice.constant.ScheduleConstants;
import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanItemChangeType;
import by.vb.diplomaplanservice.entity.PlanItemIssueSeverity;
import by.vb.diplomaplanservice.entity.PlanItemIssueType;
import by.vb.diplomaplanservice.entity.PlanPlaceSource;
import by.vb.diplomaplanservice.service.PlanItemService;
import by.vb.diplomaplanservice.service.PlanScheduler;
import by.vb.diplomaplanservice.util.OpeningHoursUtils;
import by.vb.diplomaplanservice.util.TravelTimeUtils;
import com.google.maps.places.v1.Place;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class PlanSchedulerImpl implements PlanScheduler {
	private final PlanItemService planItemService;

	@Override
	public List<PlanItem> schedule(
			final List<PlanItem> initialItems, final List<ItemIssue> issues,
			final List<GroundedPlace> groundedPlaces, final List<GroundedPlace> substitutes,
			final TravelMode travelMode
	) {
		final List<GroundedPlace> available = new ArrayList<>(substitutes);
		final List<PlanItem> scheduled = new ArrayList<>();

		LocalDate day = null;
		LocalTime cursor = ScheduleConstants.DAY_START;
		Place previousPlace = null;

		for (final PlanItem item : initialItems) {
			if (!item.getDayDate().equals(day)) {
				day = item.getDayDate();
				cursor = ScheduleConstants.DAY_START;
				previousPlace = null;
			}

			final List<GroundedPlace> candidates = getCandidates(item, previousPlace, issues,
					groundedPlaces,
					available, travelMode);

			boolean placed = false;

			for (final GroundedPlace candidate : candidates) {
				final int travelMinutes = TravelTimeUtils.estimateMinutes(previousPlace, candidate.place(),
						travelMode);
				final Optional<LocalTime> start = findStart(candidate.place(), item, cursor, travelMinutes);

				if (start.isPresent()) {
					final LocalTime endTime = start.get()
							.plus(Duration.between(item.getStartTime(), item.getEndTime()));

					available.remove(candidate);

					scheduled.add(item.toBuilder()
							.place(candidate.planPlace())
							.startTime(start.get())
							.endTime(endTime)
							.travelMinutes(previousPlace == null ? null : travelMinutes)
							.changeType(candidate.planPlace().getSource() == PlanPlaceSource.SEARCH
									? PlanItemChangeType.REPLACED
									: start.get().equals(item.getStartTime()) ? null : PlanItemChangeType.RETIMED)
							.build());

					cursor = endTime;
					previousPlace = candidate.place();
					placed = true;
					break;
				}
			}

			if (!placed) {
				planItemService.updateChangeType(item.getId(), PlanItemChangeType.DROPPED);
			}
		}

		return scheduled;
	}

	private List<GroundedPlace> getCandidates(
			final PlanItem item, final Place previousPlace, final List<ItemIssue> issues,
			final List<GroundedPlace> groundedPlaces, final List<GroundedPlace> available,
			final TravelMode travelMode
	) {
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

		if (place == null) {
			return available.stream()
					.sorted(Comparator.comparingInt(
							substitute -> TravelTimeUtils.estimateMinutes(previousPlace, substitute.place(), travelMode)))
					.toList();
		}

		final List<GroundedPlace> candidates = new ArrayList<>();

		if (issue == null || issue.getSeverity() == PlanItemIssueSeverity.FIXABLE) {
			candidates.add(new GroundedPlace(item.getPlace(), place));
		}

		final Comparator<GroundedPlace> sameTypeFirst = Comparator.comparing(
				substitute -> !substitute.place().getPrimaryType().equals(place.getPrimaryType()));
		final Comparator<GroundedPlace> nearestFirst = Comparator.comparingInt(
				substitute -> TravelTimeUtils.estimateMinutes(place, substitute.place(),
						travelMode));


		final boolean isFood = place.getTypesList().contains(PlacesConstants.FOOD_TYPE);

		available.stream()
				.filter(substitute -> substitute.place()
						                      .getTypesList()
						                      .contains(PlacesConstants.FOOD_TYPE) == isFood)
				.sorted(sameTypeFirst.thenComparing(nearestFirst))
				.forEach(candidates::add);

		return candidates;
	}

	private Optional<LocalTime> findStart(
			final Place place, final PlanItem item,
			final LocalTime cursor, final int travelMinutes
	) {
		final LocalTime arrivalAt = cursor.plusMinutes(travelMinutes);

		// Travel goes past midnight
		if (arrivalAt.isBefore(cursor)) {
			return Optional.empty();
		}

		final Duration duration = Duration.between(item.getStartTime(), item.getEndTime());
		final LocalTime latestStart = ScheduleConstants.DAY_END.minus(duration);

		for (int offset = 0; offset <= ScheduleConstants.DAY_DURATION_MINUTES; offset += ScheduleConstants.SCHEDULE_STEP_MINUTES) {
			final Optional<LocalTime> start = Stream.of(-offset, offset)
					.distinct()
					.map(item.getStartTime()::plusMinutes)
					.filter(time -> !time.isBefore(arrivalAt) && !time.isAfter(latestStart)
							&& OpeningHoursUtils.isOpen(place, item.getDayDate(), time, time.plus(duration)))
					.findFirst();

			if (start.isPresent()) {
				return start;
			}
		}

		return Optional.empty();
	}
}
