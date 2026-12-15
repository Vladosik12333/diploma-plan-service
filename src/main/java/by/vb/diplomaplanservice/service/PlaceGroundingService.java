package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.trip.TripLocationResponse;
import by.vb.diplomaplanservice.entity.PlanVariant;
import com.google.maps.places.v1.Place;

import java.util.Map;

public interface PlaceGroundingService {
	Map<Long, Place> ground(TripLocationResponse location, PlanVariant initialPlan);
}
