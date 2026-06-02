package com.hiretrack.api;

import com.hiretrack.api.dto.CreateJobRequest;
import com.hiretrack.api.dto.JsonUtil;
import com.hiretrack.service.JobService;
import com.hiretrack.util.Validator;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public class JobApiHandler extends BaseHttpHandler {

    private final JobService jobService;

    public JobApiHandler(JobService jobService) {
        this.jobService = jobService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                sendOk(exchange, jobService.listJobs());
                return;
            }
            if ("POST".equalsIgnoreCase(method)) {
                CreateJobRequest body = JsonUtil.fromJson(readBody(exchange), CreateJobRequest.class);
                Validator.requireNonBlank(body.getTitle(), "title");
                Validator.requireNonBlank(body.getCompany(), "company");
                sendOk(exchange, jobService.addJob(
                        body.getTitle(),
                        body.getCompany(),
                        body.getLocation(),
                        body.getStatusType()));
                return;
            }
            sendError(exchange, 405, "Method not allowed");
        } catch (Exception e) {
            handleException(exchange, e);
        }
    }
}
