package by.vb.diplomaplanservice.constant;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class PlacesConstants {
	public static final String FIELD_MASK_HEADER = "x-goog-fieldmask";
	public static final String SEARCH_TEXT_FIELD_MASK =
			"places.id,places.displayName,places.location,places.businessStatus,places.regularOpeningHours,places.primaryType,places.types";
	public static final String MEAL_SEARCH_CATEGORY = "restaurants";
	public static final String FOOD_TYPE = "food";
	public static final String LANGUAGE_CODE = "en";
	public static final int SEARCH_MAX_RESULTS = 1;
	public static final double SEARCH_RADIUS_METERS = 20_000;
	public static final String SEARCH_TEMPLATE = "%s, %s, %s";
	public static final String CATEGORY_SEARCH_TEMPLATE = "%s in %s, %s";
	public static final int SUBSTITUTES_PER_CATEGORY = 5;
}
