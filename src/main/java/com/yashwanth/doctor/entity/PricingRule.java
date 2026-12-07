package com.yashwanth.doctor.entity;

import com.yashwanth.doctor.enums.PricingRuleType;
import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
public class PricingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PricingRuleType ruleType;

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PricingRuleType getRuleType() {
		return ruleType;
	}

	public void setRuleType(PricingRuleType ruleType) {
		this.ruleType = ruleType;
	}

	public Double getPercentageIncrease() {
		return percentageIncrease;
	}

	public void setPercentageIncrease(Double percentageIncrease) {
		this.percentageIncrease = percentageIncrease;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public LocalTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	private Double percentageIncrease;

    private LocalTime startTime;
    private LocalTime endTime;

    private Boolean active = true;

    // getters & setters
}