package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "ticket_purchase")
class TicketPurchaseJpaEntity {

	@Id
	private UUID id;
	private Long customerId;
	private Long screeningId;
	private BigDecimal total;
	@Enumerated(EnumType.STRING)
	private TicketPurchaseStatus status;
	private Instant purchasedAt;
	@Version
	private Long version;
	@ElementCollection
	@CollectionTable(name = "ticket_purchase_seat", joinColumns = @JoinColumn(name = "ticket_purchase_id"))
	@Column(name = "seat_code", nullable = false)
	private Set<String> seatCodes;

	protected TicketPurchaseJpaEntity() {
	}

	TicketPurchaseJpaEntity(
			UUID id,
			Long customerId,
			Long screeningId,
			BigDecimal total,
			TicketPurchaseStatus status,
			Instant purchasedAt,
			Set<String> seatCodes) {
		this.id = id;
		this.customerId = customerId;
		this.screeningId = screeningId;
		this.total = total;
		this.status = status;
		this.purchasedAt = purchasedAt;
		this.seatCodes = seatCodes;
	}

	void changeStatus(TicketPurchaseStatus updatedStatus) {
		this.status = updatedStatus;
	}

	UUID id() {
		return id;
	}

	Long customerId() {
		return customerId;
	}

	Long screeningId() {
		return screeningId;
	}

	BigDecimal total() {
		return total;
	}

	TicketPurchaseStatus status() {
		return status;
	}

	Instant purchasedAt() {
		return purchasedAt;
	}

	Set<String> seatCodes() {
		return seatCodes;
	}

}
