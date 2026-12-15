package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.entity.PlanPlace;


public interface PlanPlaceService {
	PlanPlace create(Long planId, String name, Integer importance);

	PlanPlace create(Long planId, String name, String googlePlaceId);

	PlanPlace updateGooglePlaceId(Long placeId, String googlePlaceId);
}
