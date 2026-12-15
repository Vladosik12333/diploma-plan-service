package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlacesConstants;
import by.vb.diplomaplanservice.dto.trip.CategoryResponse;
import by.vb.diplomaplanservice.dto.trip.TripLocationResponse;
import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.service.PlaceGroundingService;
import by.vb.diplomaplanservice.service.PlanPlaceService;
import com.google.maps.places.v1.Circle;
import com.google.maps.places.v1.Place;
import com.google.maps.places.v1.PlacesClient;
import com.google.maps.places.v1.SearchTextRequest;
import com.google.type.LatLng;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceGroundingServiceImpl implements PlaceGroundingService {
	private final PlacesClient placesClient;
	private final PlanPlaceService planPlaceService;

	@Override
	public Map<Long, Place> ground(
			final TripLocationResponse location,
			final PlanVariant initialPlan
	) {
		final List<PlanPlace> places = initialPlan.getItems()
				.stream()
				.map(PlanItem::getPlace)
				.toList();
		final LatLng center = LatLng.newBuilder()
				.setLatitude(location.latitude())
				.setLongitude(location.longitude())
				.build();

		final Map<Long, Place> grounded = new HashMap<>();

		for (final PlanPlace place : places) {
			final SearchTextRequest request = SearchTextRequest.newBuilder()
					.setTextQuery(PlacesConstants.SEARCH_TEMPLATE.formatted(place.getName(),
							location.city(),
							location.country()))
					.setLanguageCode(PlacesConstants.LANGUAGE_CODE)
					.setMaxResultCount(PlacesConstants.SEARCH_MAX_RESULTS)
					.setLocationBias(SearchTextRequest.LocationBias.newBuilder()
							.setCircle(Circle.newBuilder()
									.setCenter(center)
									.setRadius(PlacesConstants.SEARCH_RADIUS_METERS)))
					.build();

			final List<Place> found = placesClient.searchText(request).getPlacesList();

			if (!found.isEmpty()) {
				grounded.put(place.getId(), found.getFirst());
				planPlaceService.updateGooglePlaceId(place.getId(), found.getFirst().getId());
			}
		}

		log.info("Grounded places. planId={}, places={}, found={}",
				initialPlan.getGeneratedPlan().getId(),
				places.size(), grounded.size());

		return grounded;
	}

	@Override
	public Map<PlanPlace, Place> findSubstitutes(final Long planId, final TripResponse trip,
			final Collection<Place> knownPlaces) {
		final TripLocationResponse location = trip.location();

		final LatLng center = LatLng.newBuilder()
				.setLatitude(location.latitude())
				.setLongitude(location.longitude())
				.build();

		final List<Place> candidates = new ArrayList<>();

		for (final CategoryResponse category : trip.categories()) {
			final SearchTextRequest request = SearchTextRequest.newBuilder()
					.setTextQuery(PlacesConstants.CATEGORY_SEARCH_TEMPLATE.formatted(category.name(),
							location.city(), location.country()))
					.setLanguageCode(PlacesConstants.LANGUAGE_CODE)
					.setMaxResultCount(PlacesConstants.SUBSTITUTES_PER_CATEGORY)
					.setLocationBias(SearchTextRequest.LocationBias.newBuilder()
							.setCircle(Circle.newBuilder()
									.setCenter(center)
									.setRadius(PlacesConstants.SEARCH_RADIUS_METERS)))
					.build();

			final List<Place> found = placesClient.searchText(request).getPlacesList();

			candidates.addAll(found);
		}

		final Set<String> seen = knownPlaces.stream()
				.map(Place::getId)
				.collect(Collectors.toCollection(HashSet::new));

		final Map<PlanPlace, Place> substitutes = new LinkedHashMap<>();

		for (final Place candidate : candidates) {
			if (seen.add(candidate.getId())) {
				final PlanPlace substitute = planPlaceService.create(planId, candidate.getDisplayName().getText(),
						candidate.getId());

				substitutes.put(substitute, candidate);
			}
		}

		log.info("Found substitutes. planId={}, candidates={}, substitutes={}", planId, candidates.size(),
				substitutes.size());

		return substitutes;
	}
}
