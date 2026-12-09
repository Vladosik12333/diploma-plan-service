package by.vb.diplomaplanservice.dto.trip;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)

public record TripResponse(
		Long id,
		String title,
		LocalDate startDate,
		LocalDate endDate,
		Integer mealsPerDay,
		TravelMode travelMode,
		Integer travelersCount,
		TripLocationResponse location,
		List<CategoryResponse> categories
) {
}
