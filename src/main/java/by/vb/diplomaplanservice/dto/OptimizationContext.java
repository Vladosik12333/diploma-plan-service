package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import com.google.maps.places.v1.Place;
import lombok.Builder;

import java.util.List;
import java.util.Map;

@Builder
public record OptimizationContext(Map<Long, Place> groundedPlaces, Map<PlanPlace, Place> substitutes,
		TravelMode travelMode, List<PlanItem> items, Map<PlanItem, PlanItemIssueType> issues) {
}
