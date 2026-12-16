package com.telvora.recharge.runner;

import com.telvora.recharge.batch.BulkRechargeJob;
import com.telvora.recharge.batch.PlanReportJob;
import com.telvora.recharge.service.ExpiryReminderService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Runs ONE Telvora batch job, chosen on the command line, e.g.
 *   --job=expiry-reminders --days=3
 *   --job=bulk-recharge --file=samples/bulk-recharges.csv
 *   --job=plan-report                    (Exercise 6)
 *
 * ApplicationRunner (not CommandLineRunner) because it receives the arguments already parsed.
 * ExitCodeGenerator: the scheduler (cron, Control-M, Kubernetes Job) learns from the exit code
 * whether the run succeeded: 0 = OK, 1 = finished with failed rows, 2 = wrong usage.
 */
@Component
@Profile("batch")
public class BatchJobRunner implements ApplicationRunner, ExitCodeGenerator {

    private final ExpiryReminderService expiryReminderService;
    private final BulkRechargeJob bulkRechargeJob;
    private final PlanReportJob planReportJob;
    private int exitCode;

    public BatchJobRunner(ExpiryReminderService expiryReminderService, BulkRechargeJob bulkRechargeJob,
                          PlanReportJob planReportJob) {
        this.expiryReminderService = expiryReminderService;
        this.bulkRechargeJob = bulkRechargeJob;
        this.planReportJob = planReportJob;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (!args.containsOption("job")) {
            System.out.println("Usage: --job=expiry-reminders [--days=3] | --job=bulk-recharge --file=<csv> | --job=plan-report");
            exitCode = 2;
            return;
        }
        String job = args.getOptionValues("job").getFirst();
        System.out.println("=== Telvora batch | job: " + job + " ===");

        switch (job) {
            case "expiry-reminders" -> {
                int days = Integer.parseInt(option(args, "days", "3"));
                int sent = expiryReminderService.sendReminders(days);
                System.out.println("Reminders sent: " + sent + " (plans ending within " + days + " days)");
            }
            case "bulk-recharge" -> {
                Path file = Path.of(option(args, "file", "samples/bulk-recharges.csv"));
                BulkRechargeJob.Result result = bulkRechargeJob.process(file);
                System.out.println("Bulk recharge finished: " + result.rows() + " rows, "
                        + result.succeeded() + " succeeded, " + result.failed() + " failed");
                exitCode = result.failed() == 0 ? 0 : 1;
            }
            case "plan-report" -> {
                int plans = planReportJob.print();
                System.out.println("Plan report finished: " + plans + " plans");
            }
            default -> {
                System.out.println("Unknown job: " + job);
                exitCode = 2;
            }
        }
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }

    private static String option(ApplicationArguments args, String name, String defaultValue) {
        List<String> values = args.getOptionValues(name);
        return values == null || values.isEmpty() ? defaultValue : values.getFirst();
    }
}
