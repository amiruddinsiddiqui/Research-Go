package com.amir.researchgo.service;

import com.amir.researchgo.apiresponseandrequest.GeminiRequest;
import com.amir.researchgo.apiresponseandrequest.GeminiResponse;
import com.amir.researchgo.payload.ResearchRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


import java.util.List;


@Service
@Slf4j
public class ResearchService {

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Autowired
    private WebClient webClient;

    public String askGemini(ResearchRequest request) throws JsonProcessingException {
        String prompt = createPrompt(request);


        // Build Part
        GeminiRequest.Part part = new GeminiRequest.Part();
        part.setText(prompt);

        // Build Content
        GeminiRequest.Content content = new GeminiRequest.Content();
        content.setParts(List.of(part));

        // Build Request
        GeminiRequest geminiRequestBody = new GeminiRequest();
        geminiRequestBody.setContents(List.of(content));


        String apiResponse = webClient.post().uri(apiUrl + apiKey)
                .bodyValue(geminiRequestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return  getApiContent(apiResponse);
    }


    private String getApiContent(String apiResponse){
        try {
            // json to obj
            ObjectMapper mapper = new ObjectMapper();
            GeminiResponse response = mapper.readValue(apiResponse, GeminiResponse.class);
            if (response.getCandidates() != null && !response.getCandidates().isEmpty()){
                GeminiResponse.Candidate candidate = response.getCandidates().get(0);

                if (candidate.getContent() != null &&
                        candidate.getContent().getParts() != null &&
                        !candidate.getContent().getParts().isEmpty()) {
                    return candidate.getContent().getParts().get(0).getText();
                }
            }
            return "No content found.";
        } catch (Exception e) {
            log.error("Error while parsing ", e);
            return "Error while parsing "+e.getMessage();
        }
    }


    // prompt creation
    private String createPrompt(ResearchRequest request){
        StringBuilder prompt = new StringBuilder();

        switch (request.getOperation()){
            case "summarize":
                prompt.append("Give the main idea of the following text in simple and concise words without asking any question");
                break;
            case "suggest":
                prompt.append("Provide helpful suggestions or recommendations based on the following text in simple and concise words without asking any question");
                break;
            default:
                throw new IllegalArgumentException("Please choose a correct operation: "+request.getOperation());
        }
        prompt.append(request.getContent());
        return prompt.toString();
    }
}
