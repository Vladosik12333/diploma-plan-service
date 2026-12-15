package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.PlanVariant;
import com.google.maps.places.v1.Place;

import java.util.Map;

public interface PlanOptimizationService {
	PlanVariant optimize(PlanVariant initialPlan, Map<Long, Place> groundedPlaces, Map<PlanPlace, Place> substitutes,
			TravelMode travelMode);
}
