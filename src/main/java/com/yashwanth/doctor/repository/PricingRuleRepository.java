package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.PricingRule;
import com.yashwanth.doctor.enums.PricingRuleType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {
    List<PricingRule> findByRuleTypeAndActiveTrue(PricingRuleType ruleType);
}