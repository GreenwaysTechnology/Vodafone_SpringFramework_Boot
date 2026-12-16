package com.telvora.bff.service;

import com.telvora.bff.api.dto.HomeScreen;
import com.telvora.bff.api.dto.HomeScreen.CurrentPlan;
import com.telvora.bff.api.dto.HomeScreen.LastRecharge;
import com.telvora.bff.api.dto.HomeScreen.SuggestedPlan;
import com.telvora.bff.client.RechargeServiceClient;
import com.telvora.bff.client.dto.PlanDto;
import com.telvora.bff.client.dto.RechargeDto;
import com.telvora.bff.client.dto.SubscriberDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/**
 * Builds the home screen from four recharge-service calls (subscriber, current plan, catalogue,
 * history) and transforms them: days left, an "expiring soon" flag, and up to two upgrade suggestions.
 */
@Service
public class HomeScreenService {

    /** Suggest plans with more data per day that cost at most this much more than the current plan. */
    static final BigDecimal MAX_EXTRA_PRICE = new BigDecimal("300");

    private final RechargeServiceClient rechargeService;
    private final Clock clock;

    public HomeScreenService(RechargeServiceClient rechargeService, Clock clock) {
        this.rechargeService = rechargeService;
        this.clock = clock;
    }

    public HomeScreen home(String msisdn) {
        long start = System.nanoTime();
        SubscriberDto subscriber = rechargeService.subscriber(msisdn);                 // call 1
        String firstName = subscriber.name().split(" ")[0];
        List<RechargeDto> history = rechargeService.recharges(msisdn);               // call 2
        LastRecharge lastRecharge = history.isEmpty() ? null : lastRecharge(history.getFirst());

        CurrentPlan currentPlan = null;
        List<SuggestedPlan> suggestions = List.of();
        int calls = 2;
        if ("PREPAID".equals(subscriber.connectionType())) {
            PlanDto plan = rechargeService.plan(subscriber.currentPlanCode());       // call 3
            long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(clock), subscriber.validTill());
            currentPlan = new CurrentPlan(plan.planCode(), plan.name(), subscriber.validTill(), daysLeft, daysLeft <= 3);
            suggestions = suggestions(plan, rechargeService.plans());                // call 4
            calls = 4;
        }
        System.out.printf("[bff] home %s built from %d recharge-service calls in %d ms%n",
                msisdn, calls, (System.nanoTime() - start) / 1_000_000);
        return new HomeScreen("Hi " + firstName, msisdn, subscriber.status(), currentPlan, lastRecharge, suggestions);
    }

    private static List<SuggestedPlan> suggestions(PlanDto current, List<PlanDto> catalogue) {
        BigDecimal priceLimit = current.price().add(MAX_EXTRA_PRICE);
        return catalogue.stream()
                .filter(p -> p.dataPerDayGb() > current.dataPerDayGb())
                .filter(p -> p.price().compareTo(priceLimit) <= 0)
                .sorted(Comparator.comparing(PlanDto::pricePerDay))                  // best value first
                .limit(2)
                .map(p -> new SuggestedPlan(p.planCode(), p.name(), p.price(), p.dataPerDayGb(), p.pricePerDay()))
                .toList();
    }

    private static LastRecharge lastRecharge(RechargeDto r) {
        return new LastRecharge(r.transactionId(), r.planCode(), r.amount(),
                LocalDate.ofInstant(r.createdAt(), ZoneId.of("Asia/Kolkata")));
    }
}
