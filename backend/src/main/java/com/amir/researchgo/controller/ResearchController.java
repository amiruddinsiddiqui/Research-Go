package com.amir.researchgo.controller;

import com.amir.researchgo.payload.ResearchRequest;
import com.amir.researchgo.service.ResearchService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/gemini")
@CrossOrigin(origins = "*")
public class ResearchController {

    @Autowired
    private ResearchService researchService;

    @PostMapping("/ask")
    public ResponseEntity<String> processContent(@RequestBody ResearchRequest request){
        try {
            String processedResponse = researchService.askGemini(request);
            return ResponseEntity.ok(processedResponse);

        } catch (JsonProcessingException e) {
            return ResponseEntity.badRequest().body("Invalid JSON input " + e.getOriginalMessage());
        }
        catch (Exception e) {
            return new ResponseEntity<>("Something went wrong",HttpStatus.BAD_REQUEST);
        }
    }
}
