package com.test.demo.domains.entity;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "seller")
public class Seller {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "seller_id")
	private Long sellerId;
	
	@Column(name = "member_id", nullable = false)
	private Long memberId;
	
	@Column(name = "opening_date", nullable = false)
	private LocalDateTime openingDate;
	
	@Column(name = "account", nullable = false, length = 30)
	private String account;
	
	@Column(name = "bank", nullable = false, length = 20)
	private String bank;
	
	@Column(name = "profile_info", length = 500)
	private String profileInfo;
	
	@Column(name = "personal_check", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
	private Integer personalCheck;
	
	@OneToMany(mappedBy = "seller")
	private List<Store> stores = new ArrayList<>();
	
	@OneToMany(mappedBy = "seller")
	private List<SellerSettlement> sellerSettlements = new ArrayList<>();
	
	public Seller(
			Long memberId, 
			String account,
			String bank,
			String profileInfo,
			Integer personalCheck
			) {
		this.memberId = memberId;
		this.openingDate = LocalDateTime.now();
		this.account = account;
		this.bank = bank;
		this.profileInfo = profileInfo;
		this.personalCheck = personalCheck;
		
	}

}
