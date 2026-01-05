package com.devsoga.BookStore_V2.enties;



import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "review")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewEntity extends BaseAuditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "review_code", nullable = false, unique = true, length = 50)
	private String reviewCode;

	@Column(name = "product_code", nullable = false, length = 50)
	private String productCode;

	@Column(name = "customer_code", nullable = false, length = 50)
	private String customerCode;

	@Column(name = "rating")
	private Integer rating;

	@Column(name = "content", columnDefinition = "TEXT")
	private String content;

	@Column(name = "is_verified_purchase")
	private Boolean isVerifiedPurchase;

	@Column(name = "status", length = 50)
	private String status;

	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_code", referencedColumnName = "product_code", insertable = false, updatable = false)
	private ProductEntity productEntity;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_code", referencedColumnName = "customer_code", insertable = false, updatable = false)
	private CustomerEntity customerEntity;

	@PrePersist
	public void prePersist() {
		if (this.reviewCode == null || this.reviewCode.isBlank()) {
			this.reviewCode = "RV" + System.currentTimeMillis();
		}
		if (this.status == null || this.status.isBlank()) {
			this.status = "PUBLISHED";
		}
		if (this.isVerifiedPurchase == null) {
			this.isVerifiedPurchase = Boolean.TRUE;
		}
	}
}
