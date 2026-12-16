package by.vb.diplomaplanservice.service;

import by.vb.diplomaplanservice.dto.trip.TripResponse;

public interface PlanGenerationWorker {
	void generate(Long planId, TripResponse trip, String generationModel, String reviewModel);
}
