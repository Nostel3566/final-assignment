package kr.remind.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "memory")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Memory extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(name = "raw_text", length = 500)
	private String rawText;

	@Column(columnDefinition = "TEXT")
	private String content;

	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	private MemoryType type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MemoryStatus status;

	@Enumerated(EnumType.STRING)
	@Column(name = "alert_level", nullable = false, length = 20)
	private AlertLevel alertLevel;

	@Enumerated(EnumType.STRING)
	@Column(name = "exposure_mode", nullable = false, length = 20)
	private ExposureMode exposureMode;

	@Column(name = "remind_at")
	private LocalDateTime remindAt;

	@Column(name = "alerted_at")
	private LocalDateTime alertedAt;

	@Column(name = "last_viewed_at")
	private LocalDateTime lastViewedAt;

	@Column(name = "snoozed_until")
	private LocalDateTime snoozedUntil;

	@Column(name = "dismissed_count", nullable = false)
	private int dismissedCount;

	@Column(name = "completed_at")
	private LocalDateTime completedAt;

	private Memory(Member member, String title, String rawText, MemoryType type, MemoryStatus status,
			LocalDateTime remindAt) {
		this.member = member;
		this.title = title;
		this.rawText = rawText;
		this.type = type;
		this.status = status;
		this.remindAt = remindAt;
		this.alertLevel = AlertLevel.defaultFor(type);
		this.exposureMode = ExposureMode.SOMETIMES;
	}

	public static Memory create(Member member, String title, String rawText, MemoryType type, MemoryStatus status,
			LocalDateTime remindAt) {
		return new Memory(member, title, rawText, type, status, remindAt);
	}

	public void organize(MemoryType type, AlertLevel alertLevel, LocalDateTime remindAt) {
		this.type = type;
		this.alertLevel = alertLevel != null ? alertLevel : AlertLevel.defaultFor(type);
		this.remindAt = remindAt;
		this.alertedAt = null;
		this.status = MemoryStatus.ACTIVE;
	}

	public void reschedule(LocalDateTime remindAt) {
		this.remindAt = remindAt;
		this.alertedAt = null;
		if (this.status == MemoryStatus.INBOX) {
			this.status = MemoryStatus.ACTIVE;
		}
	}

	public void postpone(LocalDateTime until) {
		this.remindAt = until;
		this.alertedAt = null;
		this.dismissedCount++;
	}

	public void snoozeUntil(LocalDateTime until) {
		this.snoozedUntil = until;
		this.dismissedCount++;
	}

	public void complete(LocalDateTime now) {
		this.status = MemoryStatus.COMPLETED;
		this.completedAt = now;
	}

	public void hide() {
		this.status = MemoryStatus.HIDDEN;
	}

	public void markViewed(LocalDateTime now) {
		this.lastViewedAt = now;
	}

	public void markAlerted(LocalDateTime now) {
		this.alertedAt = now;
	}

	public void changeExposure(ExposureMode mode) {
		this.exposureMode = mode;
	}

}
