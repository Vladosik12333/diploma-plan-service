package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.entity.PlanVariant;
import com.google.maps.places.v1.Place;

import java.util.Map;

public interface PlanOptimizationService {
	void optimize(PlanVariant initialPlan, Map<Long, Place> groundedPlaces);
}
