package by.vb.diplomaplanservice.util;

import by.vb.diplomaplanservice.constant.PlanConstants;
import by.vb.diplomaplanservice.dto.trip.TravelMode;
import com.google.maps.places.v1.Place;
import lombok.experimental.UtilityClass;
import net.sf.geographiclib.Geodesic;
import net.sf.geographiclib.GeodesicMask;

@UtilityClass
public class TravelTimeUtils {
	public static int estimateMinutes(final Place from, final Place to, final TravelMode travelMode) {
		if (from == null || to == null || !from.hasLocation() || !to.hasLocation()) {
			return 0;
		}

		final double kilometers = Geodesic.WGS84.Inverse(from.getLocation().getLatitude(),
				from.getLocation().getLongitude(), to.getLocation().getLatitude(), to.getLocation().getLongitude(),
				GeodesicMask.DISTANCE).s12 / 1000 * PlanConstants.TRAVEL_DETOUR_FACTOR;

		return switch (travelMode) {
			case WALK -> (int) Math.ceil(kilometers / PlanConstants.WALK_SPEED_KMH * 60);
			case PUBLIC_TRANSPORT -> (int) Math.ceil(kilometers / PlanConstants.TRANSIT_SPEED_KMH * 60)
					+ PlanConstants.TRANSIT_WAIT_MINUTES;
			case CAR -> (int) Math.ceil(kilometers / PlanConstants.CAR_SPEED_KMH * 60);
		};
	}
}
