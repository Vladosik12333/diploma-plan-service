package by.vb.diplomaplanservice.dto.trip;


import java.time.LocalDate;
import java.util.List;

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
