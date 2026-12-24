package by.vb.diplomaplanservice.util;

import by.vb.diplomaplanservice.constant.TravelConstants;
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
				GeodesicMask.DISTANCE).s12 / 1000 * TravelConstants.TRAVEL_DETOUR_FACTOR;

		final int walkMinutes = (int) Math.ceil(kilometers / TravelConstants.WALK_SPEED_KMH * 60);

		return switch (travelMode) {
			case WALK -> walkMinutes;
			case PUBLIC_TRANSPORT -> Math.min(walkMinutes,
					(int) Math.ceil(kilometers / TravelConstants.TRANSIT_SPEED_KMH * 60)
							+ TravelConstants.TRANSIT_WAIT_MINUTES);
			case CAR -> Math.min(walkMinutes,
					(int) Math.ceil(kilometers / TravelConstants.CAR_SPEED_KMH * 60)
							+ TravelConstants.CAR_PARKING_MINUTES);
		};
	}
}
