package by.vb.diplomaplanservice.dto.llm.response;

import by.vb.diplomaplanservice.constant.PlanConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

public record LlmPlanItem(
	@JsonPropertyDescription("Official name of a real, existing place, as it appears on Google Maps")
	@Schema(minLength = 1, maxLength = PlanConstants.PLACE_NAME_MAX_LENGTH, pattern = PlanConstants.NOT_BLANK_PATTERN)
	String name,
	@JsonPropertyDescription("How important the place is for this traveller, from 1 (optional) to 5 (must see)")
	@Schema(minimum = PlanConstants.MIN_IMPORTANCE, maximum = PlanConstants.MAX_IMPORTANCE)
	Integer importance,
	@JsonPropertyDescription("Planned arrival time in format HH:mm")
	@JsonFormat(pattern = PlanConstants.TIME_PATTERN)
	LocalTime startTime,
	@JsonPropertyDescription("Planned departure time in format HH:mm")
	@JsonFormat(pattern = PlanConstants.TIME_PATTERN)
	LocalTime endTime,
	@JsonPropertyDescription("Estimated cost per person in the trip currency, rounded to a whole number, 0 if free")
	@Schema(minimum = "0", maximum = "1000000")
	Integer estimatedCost
) {
}
