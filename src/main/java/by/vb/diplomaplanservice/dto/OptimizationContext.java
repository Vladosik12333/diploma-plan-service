package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;
import lombok.Builder;

import java.util.List;

@Builder
public record OptimizationContext(List<GroundedPlace> groundedPlaces, TravelMode travelMode, List<PlanItem> items,
		List<ItemIssue> issues) {
}
