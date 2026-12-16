package com.telvora.recharge.api.validation;

import com.telvora.recharge.repository.PlanRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Spring creates constraint validators through its own factory, so a validator can use
 * constructor injection like any bean: here it gets the PlanRepository.
 */
public class KnownPlanCodeValidator implements ConstraintValidator<KnownPlanCode, String> {

    private final PlanRepository planRepository;

    public KnownPlanCodeValidator(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public boolean isValid(String planCode, ConstraintValidatorContext context) {
        if (planCode == null || planCode.isBlank()) {
            return true;                       // @NotBlank reports that case; one message per problem
        }
        return planRepository.findByCode(planCode).isPresent();
    }
}
