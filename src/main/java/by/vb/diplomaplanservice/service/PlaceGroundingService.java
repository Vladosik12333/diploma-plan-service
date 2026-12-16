package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.trip.TripLocationResponse;
import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.entity.PlanVariant;

import java.util.List;

public interface PlaceGroundingService {
	List<GroundedPlace> ground(TripLocationResponse location, PlanVariant initialPlan);

	List<GroundedPlace> findSubstitutes(Long planId, TripResponse trip, List<GroundedPlace> knownPlaces);
}
