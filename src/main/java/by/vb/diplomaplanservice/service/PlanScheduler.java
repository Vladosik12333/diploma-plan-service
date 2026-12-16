package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.ItemIssue;
import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanItem;

import java.util.List;

public interface PlanScheduler {
	List<PlanItem> schedule(List<PlanItem> initialItems, List<ItemIssue> issues, List<GroundedPlace> groundedPlaces,
			List<GroundedPlace> substitutes, TravelMode travelMode);
}
