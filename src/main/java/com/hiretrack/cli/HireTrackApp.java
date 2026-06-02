package com.hiretrack.cli;

import com.hiretrack.api.ApiServer;
import com.hiretrack.model.Application;
import com.hiretrack.model.ApplicationStatus;
import com.hiretrack.model.Job;
import com.hiretrack.model.StatusLog;
import com.hiretrack.service.ApplicationService;
import com.hiretrack.service.ApplicantService;
import com.hiretrack.service.JobService;
import com.hiretrack.exception.DatabaseException;
import com.hiretrack.util.ConfigUtil;
import com.hiretrack.util.DBConnection;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class HireTrackApp {

    private final Scanner scanner = new Scanner(System.in);
    private final JobService jobService = new JobService();
    private final ApplicantService applicantService = new ApplicantService();
    private final ApplicationService applicationService = new ApplicationService();

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "api".equalsIgnoreCase(args[0])) {
            ApiServer.main(new String[0]);
            return;
        }
        new HireTrackApp().run();
    }

    private void run() {
        String appName = ConfigUtil.get("app.name", "HireTrack");
        if (!verifyDatabase()) {
            return;
        }
        boolean running = true;
        while (running) {
            printMenu(appName);
            String choice = scanner.nextLine().trim();
            try {
                running = handleChoice(choice);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    private boolean verifyDatabase() {
        try {
            DBConnection.getInstance().testConnection();
            System.out.println("Database connected successfully.\n");
            return true;
        } catch (DatabaseException e) {
            System.out.println(e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Cause: " + e.getCause().getMessage());
            }
            System.out.println();
            return false;
        }
    }

    private void printMenu(String appName) {
        System.out.println("========================================");
        System.out.println("  " + appName + " — Job Application Tracker");
        System.out.println("========================================");
        System.out.println(" 1. Add Job");
        System.out.println(" 2. View Jobs");
        System.out.println(" 3. Update Job");
        System.out.println(" 4. Delete Job");
        System.out.println(" 5. Add Applicant");
        System.out.println(" 6. Apply For Job");
        System.out.println(" 7. View Applications");
        System.out.println(" 8. Filter By Status");
        System.out.println(" 9. Update Status");
        System.out.println("10. View Status History");
        System.out.println("11. Start REST API Server");
        System.out.println(" 0. Exit");
        System.out.print("Choose option: ");
    }

    private boolean handleChoice(String choice) throws Exception {
        switch (choice) {
            case "1" -> addJob();
            case "2" -> viewJobs();
            case "3" -> updateJob();
            case "4" -> deleteJob();
            case "5" -> addApplicant();
            case "6" -> applyForJob();
            case "7" -> viewApplications();
            case "8" -> filterByStatus();
            case "9" -> updateStatus();
            case "10" -> viewStatusHistory();
            case "11" -> {
                System.out.println("Starting API server (Ctrl+C to stop)...");
                ApiServer.main(new String[0]);
            }
            case "0" -> {
                return false;
            }
            default -> System.out.println("Invalid option.");
        }
        return true;
    }

    private void addJob() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Company: ");
        String company = scanner.nextLine();
        System.out.print("Location: ");
        String location = scanner.nextLine();
        System.out.print("Status type (OPEN/CLOSED/ON_HOLD) [OPEN]: ");
        String status = scanner.nextLine();
        Job job = jobService.addJob(title, company, location, status);
        System.out.println("Job created: " + job);
    }

    private void viewJobs() {
        List<Job> jobs = jobService.listJobs();
        if (jobs.isEmpty()) {
            System.out.println("No jobs found.");
            return;
        }
        jobs.forEach(j -> System.out.println(j));
    }

    private void updateJob() {
        System.out.print("Job id: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        System.out.print("New title (Enter to skip): ");
        String title = scanner.nextLine();
        System.out.print("New company (Enter to skip): ");
        String company = scanner.nextLine();
        System.out.print("New location (Enter to skip): ");
        String location = scanner.nextLine();
        System.out.print("New status type (Enter to skip): ");
        String status = scanner.nextLine();
        Job job = jobService.updateJob(id, title, company, location, status);
        System.out.println("Updated: " + job);
    }

    private void deleteJob() {
        System.out.print("Job id: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        jobService.deleteJob(id);
        System.out.println("Job deleted.");
    }

    private void addApplicant() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        System.out.println("Applicant created: " + applicantService.addApplicant(name, email, phone));
    }

    private void applyForJob() {
        System.out.print("Applicant id: ");
        long applicantId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Job id: ");
        long jobId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Applied date (yyyy-MM-dd, Enter for today): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = null;
        if (!dateStr.isEmpty()) {
            try {
                date = LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                throw new com.hiretrack.exception.ValidationException("Invalid date format. Use yyyy-MM-dd");
            }
        }
        Application app = applicationService.applyForJob(applicantId, jobId, date);
        System.out.println("Application created: " + app);
    }

    private void viewApplications() {
        List<Application> apps = applicationService.listApplications();
        if (apps.isEmpty()) {
            System.out.println("No applications found.");
            return;
        }
        apps.forEach(a -> System.out.println(a));
    }

    private void filterByStatus() {
        System.out.println("Statuses: " + ApplicationStatus.allowedValues());
        System.out.print("Status: ");
        String status = scanner.nextLine();
        List<Application> apps = applicationService.filterByStatus(status);
        if (apps.isEmpty()) {
            System.out.println("No applications with status: " + status);
            return;
        }
        apps.forEach(a -> System.out.println(a));
    }

    private void updateStatus() {
        System.out.print("Application id: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        System.out.println("Statuses: " + ApplicationStatus.allowedValues());
        System.out.print("New status: ");
        String status = scanner.nextLine();
        System.out.print("Notes: ");
        String notes = scanner.nextLine();
        Application app = applicationService.updateStatus(id, status, notes);
        System.out.println("Updated: " + app);
    }

    private void viewStatusHistory() {
        System.out.print("Application id: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        List<StatusLog> history = applicationService.getStatusHistory(id);
        if (history.isEmpty()) {
            System.out.println("No history found.");
            return;
        }
        System.out.println("Status history:");
        history.forEach(h -> System.out.println(h));
    }
}
