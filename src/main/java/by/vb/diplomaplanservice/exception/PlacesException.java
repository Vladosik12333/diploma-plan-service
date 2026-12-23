package by.vb.diplomaplanservice.exception;

import by.vb.diplomaplanservice.entity.enums.PlanFailureReason;

public class PlacesException extends PlanGenerationException {
	public PlacesException(final String message, final Throwable cause) {
		super(PlanFailureReason.PLACES_UNAVAILABLE, message, cause);
	}

	public PlacesException(final String message) {
		super(PlanFailureReason.PLACES_UNAVAILABLE, message);
	}
}
