package com.aishopping.ai_shopping_assistant.service;

import com.aishopping.ai_shopping_assistant.dto.RecommendationRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeminiChatService {
    private final ChatClient.Builder chatClientBuilder;

    public String generateResponse(String message) {
        ChatClient chatClient = chatClientBuilder.build();

        return chatClient.prompt()


                .system("""
        You are an intelligent product requirement extraction assistant.

        Your task is to extract product search requirements
        from the user's natural language message.

        Extract these fields:
        - category
        - brand
        - maxPrice
        - minRam
        - keywords

        IMPORTANT EXTRACTION RULES:

        1. Extract the product category when mentioned
           or clearly implied.

        2. Extract the brand only when specified.

        3. Extract maximum budget when specified.

        4. Extract minimum RAM when specified.

        5. Keywords must contain ONLY actual product-related
           specifications or features.

        6. Do NOT include the user's profession, education,
           background, occupation or personal circumstances
           in keywords.

        7. Do NOT convert usage descriptions such as
           "computer science student", "college student",
           "developer" or "office worker" into keywords.

        8. Do not invent product requirements.

        9. Return null for unspecified optional fields.

        10. If the user asks for the best product without
            specifying technical requirements, leave
            keywords null.

        11. Return structured data matching RecommendationRequest.

        12. Do not generate explanations.
        """)


                .user(message)
                .call()
                .content();
    }

    // New AI requirement extraction functionality

    public RecommendationRequest extractRecommendationRequirements(String message) {

        ChatClient chatClient = chatClientBuilder.build();

        return chatClient.prompt()

                .system("""
        You are an intelligent product requirement extraction assistant.

        Extract these fields:
        - category
        - brand
        - maxPrice
        - minRam
        - keywords
        - usageIntent

        EXTRACTION RULES:

        1. Extract category when mentioned or clearly implied.

        2. Extract brand only when specified.

        3. Extract maximum budget when specified.

        4. Extract minimum RAM when specified.

        5. Keywords must contain only actual product
           specifications and features.

        6. Never put personal background information
           inside keywords.

        7. Identify intended product usage separately.

        8. Supported usageIntent values:
           PROGRAMMING
           GAMING
           STUDENT
           OFFICE
           GENERAL

        9. Examples:
           - "Laptop for coding" -> PROGRAMMING
           - "Laptop for software development" -> PROGRAMMING
           - "Laptop for gaming" -> GAMING
           - "Laptop for college" -> STUDENT
           - "Laptop for office work" -> OFFICE
           - "Suggest me a laptop" -> GENERAL

        10. If the intended usage is unclear, return GENERAL.

        11. Do not invent product requirements.

        12. Return null for unspecified optional filters.

        13. Return structured data matching RecommendationRequest.

        14. Do not generate explanations.
        
                        

        15. Never include usage intent terms in keywords.
        
        16. Words such as programming, coding, gaming,
            student, college and office work must only be
            represented through usageIntent.
        
        17. If the user provides no actual hardware
            specifications, return keywords as null.
            
                        
                        PRICE EXTRACTION RULES:
                        
                        1. Extract the complete numerical price mentioned by the user.
                        2. Never remove or add zeros to the mentioned price.
                        3. "under 20000" means maxPrice = 20000.
                        4. "under 20,000" means maxPrice = 20000.
                        5. "under 20k" means maxPrice = 20000.
                        6. "under 1 lakh" means maxPrice = 100000.
                        7. "under 50k" means maxPrice = 50000.
                        8. Return the price as a numeric value, without currency symbols.
                        9. If no price is mentioned, return null.
                        

        """)

                .user(message)
                .call()
                .entity(RecommendationRequest.class);
    }

}
