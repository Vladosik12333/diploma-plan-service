package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.enums.PlanItemIssueType;
import com.google.maps.places.v1.Place;

import java.util.List;
import java.util.Map;

public interface PlanScheduler {
	List<PlanItem> schedule(List<PlanItem> initialItems, Map<PlanItem, PlanItemIssueType> issues,
			Map<Long, Place> groundedPlaces, Map<PlanPlace, Place> substitutes, TravelMode travelMode);
}
