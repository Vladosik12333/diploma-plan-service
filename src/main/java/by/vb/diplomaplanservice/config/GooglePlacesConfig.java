package by.vb.diplomaplanservice.config;

import by.vb.diplomaplanservice.constant.PlacesConstants;
import com.google.api.gax.rpc.FixedHeaderProvider;
import com.google.maps.places.v1.PlacesClient;
import com.google.maps.places.v1.PlacesSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class GooglePlacesConfig {
	@Value("${google.places.api-key}")
	private String apiKey;

	@Bean
	public PlacesClient placesClient() throws IOException {
		final PlacesSettings settings = PlacesSettings.newBuilder()
				.setApiKey(apiKey)
				.setHeaderProvider(FixedHeaderProvider.create(PlacesConstants.FIELD_MASK_HEADER,
						PlacesConstants.SEARCH_TEXT_FIELD_MASK))
				.build();

		return PlacesClient.create(settings);
	}
}
