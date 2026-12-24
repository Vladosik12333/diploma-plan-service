package by.vb.diplomaplanservice.entity;

public enum PlanFailureReason {
	LLM_CALL_FAILED,
	LLM_INVALID_RESPONSE,
	PLACES_UNAVAILABLE,
	INTERRUPTED,
	INTERNAL
}
