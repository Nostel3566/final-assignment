package kr.remind.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "contact")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contact extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@Column(nullable = false, length = 40)
	private String name;

	@Column(length = 40)
	private String relationship;

	@Column(name = "last_contact_date", nullable = false)
	private LocalDate lastContactDate;

	@Column(name = "contact_cycle_days", nullable = false)
	private int contactCycleDays;

	public Contact(Member member, String name, String relationship, LocalDate lastContactDate, int contactCycleDays) {
		this.member = member;
		this.name = name;
		this.relationship = relationship;
		this.lastContactDate = lastContactDate;
		this.contactCycleDays = contactCycleDays;
	}

	public void markContacted(LocalDate today) {
		this.lastContactDate = today;
	}

	public long daysSinceContact(LocalDate today) {
		return ChronoUnit.DAYS.between(lastContactDate, today);
	}

	public boolean isOverdue(LocalDate today) {
		return daysSinceContact(today) >= contactCycleDays;
	}

}
