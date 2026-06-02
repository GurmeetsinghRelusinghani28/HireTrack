package com.hiretrack.api;

import com.hiretrack.api.dto.CreateApplicantRequest;
import com.hiretrack.api.dto.JsonUtil;
import com.hiretrack.service.ApplicantService;
import com.hiretrack.util.Validator;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

public class ApplicantApiHandler extends BaseHttpHandler {

    private final ApplicantService applicantService;

    public ApplicantApiHandler(ApplicantService applicantService) {
        this.applicantService = applicantService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                sendOk(exchange, applicantService.listApplicants());
                return;
            }
            if ("POST".equalsIgnoreCase(method)) {
                CreateApplicantRequest body =
                        JsonUtil.fromJson(readBody(exchange), CreateApplicantRequest.class);
                Validator.requireNonBlank(body.getName(), "name");
                Validator.requireValidEmail(body.getEmail());
                sendOk(exchange, applicantService.addApplicant(
                        body.getName(), body.getEmail(), body.getPhone()));
                return;
            }
            sendError(exchange, 405, "Method not allowed");
        } catch (Exception e) {
            handleException(exchange, e);
        }
    }
}
