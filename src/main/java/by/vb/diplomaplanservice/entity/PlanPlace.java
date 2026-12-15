package by.vb.diplomaplanservice.entity;

import by.vb.diplomaplanservice.entity.enums.PlanPlaceSource;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "plan_places")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(exclude = "generatedPlan")
@ToString(exclude = "generatedPlan")
public class PlanPlace {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "generated_plan_id", nullable = false)
	private GeneratedPlan generatedPlan;

	@Column(nullable = false)
	private String name;

	@Column(name = "google_place_id")
	private String googlePlaceId;

	private Integer importance;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PlanPlaceSource source;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;
}
