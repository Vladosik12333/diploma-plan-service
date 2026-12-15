package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.entity.PlanPlace;


public interface PlanPlaceService {
	PlanPlace create(Long planId, String name, Integer importance);

	PlanPlace updateGooglePlaceId(Long placeId, String googlePlaceId);
}
