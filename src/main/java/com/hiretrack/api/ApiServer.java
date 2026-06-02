package com.hiretrack.api;

import com.hiretrack.exception.DatabaseException;
import com.hiretrack.service.ApplicationService;
import com.hiretrack.service.ApplicantService;
import com.hiretrack.service.JobService;
import com.hiretrack.util.ConfigUtil;
import com.hiretrack.util.DBConnection;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;

/**
 * REST API + web frontend.
 * Run: mvn exec:java -Dexec.mainClass=com.hiretrack.api.ApiServer
 */
public class ApiServer {

    public static void main(String[] args) throws IOException {
        try {
            DBConnection.getInstance().testConnection();
            System.out.println("MySQL connection OK.");
        } catch (DatabaseException e) {
            System.err.println(e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Cause: " + e.getCause().getMessage());
            }
            System.exit(1);
        }

        String host = ConfigUtil.get("api.host", "localhost");
        int port = ConfigUtil.getInt("api.port", 8080);

        HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);
        JobService jobService = new JobService();
        ApplicantService applicantService = new ApplicantService();
        ApplicationService applicationService = new ApplicationService();

        server.createContext("/api/jobs", new CorsHandler(new JobApiHandler(jobService)));
        server.createContext("/api/applicants", new CorsHandler(new ApplicantApiHandler(applicantService)));
        server.createContext("/api/applications", new CorsHandler(new ApplicationApiHandler(applicationService)));

        Path frontend = Path.of(System.getProperty("user.dir"), "frontend");
        server.createContext("/", new StaticFileHandler(frontend));

        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println();
        System.out.println("HireTrack is running:");
        System.out.println("  Web UI:  http://" + host + ":" + port + "/");
        System.out.println("  API:     http://" + host + ":" + port + "/api/jobs");
        System.out.println();
    }
}
