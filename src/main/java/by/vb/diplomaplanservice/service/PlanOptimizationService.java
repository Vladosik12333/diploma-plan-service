package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.trip.TravelMode;
import by.vb.diplomaplanservice.entity.PlanVariant;

import java.util.List;

public interface PlanOptimizationService {
	PlanVariant optimize(PlanVariant initialPlan, List<GroundedPlace> groundedPlaces, List<GroundedPlace> substitutes,
			TravelMode travelMode);
}
