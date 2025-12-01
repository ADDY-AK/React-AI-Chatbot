package com.docinsites.backend.controller;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173") // <-- your React dev URL
public class SummaryController {

    // Reads gemini.api.key from application.properties (which came from GOOGLE_API_KEY)
    @Value("${gemini.api.key}")
    private String apiKey;

    @PostMapping(
            value = "/summarize",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> summarize(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("No file uploaded");
            }

            String mimeType = file.getContentType();
            if (mimeType == null) {
                mimeType = "application/octet-stream";
            }

            // Optional: restrict mime types (PDF only for now)
            if (!mimeType.equals("application/pdf")
                && !mimeType.equals("text/plain")) {
                return ResponseEntity
                        .badRequest()
                        .body("Unsupported file type: " + mimeType);
            }

            // 1) Create GenAI client using API key
            Client client = Client
                    .builder()
                    .apiKey(apiKey) // key never goes to frontend
                    .build();

            // 2) Get file bytes
            byte[] bytes = file.getBytes();

            // 3) Build multimodal content: text prompt + file bytes
            Content content = Content.fromParts(
                    Part.fromText("Summarize this document for a general audience."),
                    Part.fromBytes(bytes, mimeType) // inline document bytes (PDF, text, etc.)
            );

            // 4) Call Gemini (CORRECTED LINE: generateContent is called directly on client)
            GenerateContentResponse response =
                    client.generateContent(
                            "gemini-2.5-flash", // model id
                            content,
                            null
                    );

            // Quick helper: .text() gives concatenated text from candidates
            String summary = response.text();

            return ResponseEntity.ok(summary);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .internalServerError()
                    .body("Error talking to Gemini: " + e.getMessage());
        }
    }
}