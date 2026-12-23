package by.vb.diplomaplanservice.service.impl;

import by.vb.diplomaplanservice.constant.PlacesConstants;
import by.vb.diplomaplanservice.dto.GroundedPlace;
import by.vb.diplomaplanservice.dto.trip.CategoryResponse;
import by.vb.diplomaplanservice.dto.trip.TripLocationResponse;
import by.vb.diplomaplanservice.dto.trip.TripResponse;
import by.vb.diplomaplanservice.entity.PlanItem;
import by.vb.diplomaplanservice.entity.PlanPlace;
import by.vb.diplomaplanservice.entity.PlanVariant;
import by.vb.diplomaplanservice.exception.PlacesException;
import by.vb.diplomaplanservice.service.PlaceGroundingService;
import by.vb.diplomaplanservice.service.PlanPlaceService;
import com.google.api.gax.rpc.ApiException;
import com.google.maps.places.v1.Circle;
import com.google.maps.places.v1.Place;
import com.google.maps.places.v1.PlacesClient;
import com.google.maps.places.v1.SearchTextRequest;
import com.google.type.LatLng;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceGroundingServiceImpl implements PlaceGroundingService {
	private final PlacesClient placesClient;
	private final PlanPlaceService planPlaceService;

	@Override
	public List<GroundedPlace> ground(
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

		final List<GroundedPlace> grounded = new ArrayList<>();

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

			final List<Place> found;

			try {
				found = placesClient.searchText(request).getPlacesList();
			} catch (final ApiException e) {
				throw new PlacesException("Places search failed for place " + place.getId(), e);
			}

			if (!found.isEmpty()) {
				grounded.add(new GroundedPlace(place, found.getFirst()));
				planPlaceService.updateGooglePlaceId(place.getId(), found.getFirst().getId());
			}
		}

		log.info("Grounded places. planId={}, places={}, found={}",
				initialPlan.getGeneratedPlan().getId(),
				places.size(), grounded.size());

		return grounded;
	}

	@Override
	public List<GroundedPlace> findSubstitutes(final Long planId, final TripResponse trip,
			final List<GroundedPlace> knownPlaces) {
		final TripLocationResponse location = trip.location();

		final LatLng center = LatLng.newBuilder()
				.setLatitude(location.latitude())
				.setLongitude(location.longitude())
				.build();

		final List<Place> candidates = new ArrayList<>();

		final List<String> queries = new ArrayList<>(trip.categories().stream()
				.map(CategoryResponse::name)
				.toList());

		if (trip.mealsPerDay() > 0) {
			queries.add(PlacesConstants.MEAL_SEARCH_CATEGORY);
		}

		for (final String query : queries) {
			final SearchTextRequest request = SearchTextRequest.newBuilder()
					.setTextQuery(PlacesConstants.CATEGORY_SEARCH_TEMPLATE.formatted(query,
							location.city(), location.country()))
					.setLanguageCode(PlacesConstants.LANGUAGE_CODE)
					.setMaxResultCount(PlacesConstants.SUBSTITUTES_PER_CATEGORY)
					.setLocationBias(SearchTextRequest.LocationBias.newBuilder()
							.setCircle(Circle.newBuilder()
									.setCenter(center)
									.setRadius(PlacesConstants.SEARCH_RADIUS_METERS)))
					.build();

			try {
				candidates.addAll(placesClient.searchText(request).getPlacesList());
			} catch (final ApiException e) {
				throw new PlacesException("Places search failed for category " + query, e);
			}
		}

		final Set<String> seen = knownPlaces.stream()
				.map(known -> known.place().getId())
				.collect(Collectors.toCollection(HashSet::new));

		final List<GroundedPlace> substitutes = new ArrayList<>();

		for (final Place candidate : candidates) {
			if (seen.add(candidate.getId())) {
				final PlanPlace substitute = planPlaceService.create(planId, candidate.getDisplayName().getText(),
						candidate.getId());

				substitutes.add(new GroundedPlace(substitute, candidate));
			}
		}

		log.info("Found substitutes. planId={}, candidates={}, substitutes={}", planId, candidates.size(),
				substitutes.size());

		return substitutes;
	}
}
