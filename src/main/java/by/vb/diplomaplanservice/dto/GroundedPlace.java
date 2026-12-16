package by.vb.diplomaplanservice.dto;

import by.vb.diplomaplanservice.entity.PlanPlace;
import com.google.maps.places.v1.Place;

public record GroundedPlace(PlanPlace planPlace, Place place) {
}
