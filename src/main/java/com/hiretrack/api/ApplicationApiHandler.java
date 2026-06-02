package com.hiretrack.api;

import com.hiretrack.api.dto.CreateApplicationRequest;
import com.hiretrack.api.dto.JsonUtil;
import com.hiretrack.api.dto.UpdateStatusRequest;
import com.hiretrack.exception.ValidationException;
import com.hiretrack.service.ApplicationService;
import com.hiretrack.util.Validator;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApplicationApiHandler extends BaseHttpHandler {

    private static final Pattern STATUS_PATH =
            Pattern.compile("^/api/applications/(\\d+)/status$");
    private static final Pattern HISTORY_PATH =
            Pattern.compile("^/api/applications/(\\d+)/history$");

    private final ApplicationService applicationService;

    public ApplicationApiHandler(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            Matcher statusMatcher = STATUS_PATH.matcher(path);
            Matcher historyMatcher = HISTORY_PATH.matcher(path);

            if ("GET".equalsIgnoreCase(method) && historyMatcher.matches()) {
                long id = Long.parseLong(historyMatcher.group(1));
                sendOk(exchange, applicationService.getStatusHistory(id));
                return;
            }

            if ("PUT".equalsIgnoreCase(method) && statusMatcher.matches()) {
                long id = Long.parseLong(statusMatcher.group(1));
                UpdateStatusRequest body = JsonUtil.fromJson(readBody(exchange), UpdateStatusRequest.class);
                Validator.requireNonBlank(body.getStatus(), "status");
                sendOk(exchange, applicationService.updateStatus(id, body.getStatus(), body.getNotes()));
                return;
            }

            if ("/api/applications".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    Map<String, String> query = queryParams(exchange.getRequestURI().getRawQuery());
                    List<?> data = query.containsKey("status")
                            ? applicationService.filterByStatus(query.get("status"))
                            : applicationService.listApplications();
                    sendOk(exchange, data);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    CreateApplicationRequest body =
                            JsonUtil.fromJson(readBody(exchange), CreateApplicationRequest.class);
                    Validator.requirePositiveId(body.getApplicantId(), "applicantId");
                    Validator.requirePositiveId(body.getJobId(), "jobId");
                    LocalDate applied = body.getAppliedDate() != null && !body.getAppliedDate().isBlank()
                            ? LocalDate.parse(body.getAppliedDate())
                            : null;
                    sendOk(exchange, applicationService.applyForJob(
                            body.getApplicantId(), body.getJobId(), applied));
                    return;
                }
            }

            sendError(exchange, 404, "Route not found: " + path);
        } catch (Exception e) {
            handleException(exchange, e);
        }
    }
}
