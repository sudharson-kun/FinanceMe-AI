
package com.financeme.api.Controller;

import com.financeme.api.dto.StatementResponse;
import com.financeme.api.Service.StatementService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/statements")
@RequiredArgsConstructor
public class StatementController {

    private final StatementService statementService;

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadStatement(
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {

        System.out.println("========== STATEMENT UPLOAD ==========");

        try {
            System.out.println("Controller reached!");

            if (authentication == null ||
                    !authentication.isAuthenticated()) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of(
                                "error",
                                "Please login before uploading a statement."
                        ));
            }

            System.out.println(
                    "Authenticated user: " + authentication.getName()
            );

            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please select a valid file."));
            }

            String fileName = file.getOriginalFilename();

            if (fileName == null ||
                    !(fileName.toLowerCase().endsWith(".pdf") ||
                            fileName.toLowerCase().endsWith(".csv"))) {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "error",
                                "Only PDF and CSV files are supported."
                        ));
            }

            if (file.getSize() > 50 * 1024 * 1024){
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "error",
                                "File size must not exceed 10MB."
                        ));
            }

            System.out.println("Uploaded file: " + fileName);
            System.out.println("Starting statement processing...");

            StatementResponse response =
                    statementService.processStatement(file);

            System.out.println("Statement processed successfully!");
            System.out.println(
                    "Total transactions: " + response.totalTransactions()
            );
            System.out.println("======================================");

            return ResponseEntity.ok(response);

        } catch (IOException e) {

            System.out.println("FILE PROCESSING ERROR: " + e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error",
                            "Unable to read the uploaded statement."
                    ));

        } catch (Exception e) {

            System.out.println("STATEMENT PROCESSING ERROR: " +
                    e.getMessage());

            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error",
                            "Statement processing failed: " +
                                    (e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unknown error")
                    ));
        }
    }
}
