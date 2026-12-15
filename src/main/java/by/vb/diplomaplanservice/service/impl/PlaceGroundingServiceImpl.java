package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlacesConstants;
import by.vb.diplomaplanservice.dto.trip.TripLocationResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.service.PlaceGroundingService;
import by.vb.diplomaplanservice.service.PlanPlaceService;
import com.google.maps.places.v1.Circle;
import com.google.maps.places.v1.Place;
import com.google.maps.places.v1.PlacesClient;
import com.google.maps.places.v1.SearchTextRequest;
import com.google.maps.places.v1.SearchTextResponse;
import com.google.type.LatLng;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceGroundingServiceImpl implements PlaceGroundingService {
	private final PlacesClient placesClient;
	private final PlanPlaceService planPlaceService;

	@Override
	public Map<Long, Place> ground(final TripLocationResponse location,
	                               final PlanVariant initialPlan) {
		final List<PlanPlace> places = initialPlan.getItems().stream().map(PlanItem::getPlace).toList();

		final Map<Long, Place> grounded = new HashMap<>();

		for (final PlanPlace place : places) {
			final Place googlePlace = search(place.getName(), location);

			if (googlePlace != null) {
				grounded.put(place.getId(), googlePlace);
				planPlaceService.updateGooglePlaceId(place.getId(), googlePlace.getId());
			}
		}

		log.info("Grounded places. planId={}, places={}, found={}", initialPlan.getGeneratedPlan().getId(),
				places.size(), grounded.size());

		return grounded;
	}

	private Place search(final String name, final TripLocationResponse location) {
		final LatLng center = LatLng.newBuilder()
				.setLatitude(location.latitude())
				.setLongitude(location.longitude())
				.build();

		final SearchTextRequest request = SearchTextRequest.newBuilder()
				.setTextQuery(PlacesConstants.SEARCH_TEMPLATE.formatted(name, location.city(),
						location.country()))
				.setLanguageCode(PlacesConstants.LANGUAGE_CODE)
				.setMaxResultCount(PlacesConstants.SEARCH_MAX_RESULTS)
				.setLocationBias(SearchTextRequest.LocationBias.newBuilder()
						.setCircle(Circle.newBuilder()
								.setCenter(center)
								.setRadius(PlacesConstants.SEARCH_RADIUS_METERS)))
				.build();

		final SearchTextResponse response = placesClient.searchText(request);

		return response.getPlacesCount() == 0 ? null : response.getPlaces(0);
	}
}
