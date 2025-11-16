/**
 * @package com.nopaper.work.earthquake.controller -> earthquake
 * @author saikatbarman
 * @date 2025 14-Nov-2025 7:42:04 pm
 * @git 
 */
package com.nopaper.work.earthquake.controller;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 
 */

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.ui.Model;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// @RestController
// @RequestMapping("/openai")
// @CrossOrigin(origins = "*")
public class ImageAnalysisController {

    private final ChatModel chatModel;

    // PRE-DEFINED PROMPT / INSTRUCTION
    private static final String INSTRUCTION = "You are an expert analyst. Analyze the attached image in detail. " +
            "Identify the main objects, the setting, and any text visible. " +
            "Provide the output in a structured bulleted list.";

    public ImageAnalysisController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/")
    public String index() {
        return "upload";
    }

    @PostMapping("/analyze")
    public String analyzeImage(@RequestParam("file") MultipartFile file, Model model) throws IOException {
        if (file.isEmpty()) {
            model.addAttribute("message", "Please select a file to upload.");
            return "upload";
        }

        // 1. Convert the image to Base64 for displaying in the UI
        String base64Image = Base64.getEncoder().encodeToString(file.getBytes());
        String imageSrc = "data:" + file.getContentType() + ";base64," + base64Image;

        // 2. Prepare the Spring AI Media object
        // We wrap the file bytes in a ByteArrayResource
        var resource = new ByteArrayResource(file.getBytes());
        var mimeType = MimeTypeUtils.parseMimeType(file.getContentType());
        
        // Create the Media object
        // Note: Syntax may vary slightly depending on specific Spring AI M-version, 
        // but this is the standard approach for 1.0.0-M4+
        var media = new Media(mimeType, resource);

        // 3. FIX: Use the constructor that takes Text + List<Media> (No metadata)
//        var userMessage = new UserMessage(INSTRUCTION, List.of(media));
        
        // 3. Create the UserMessage with text (Instruction) + Media (Image)
        
        // ... inside your method
        Map<String, Object> metadata = new HashMap<>();
        
        UserMessage userMessage = UserMessage.builder()
            .text(INSTRUCTION)
            .media(media)           // Accepts List<Media> or Media...
            .metadata(metadata)     // Accepts Map<String, Object>
            .build();
        
//        var userMessage = new UserMessage(INSTRUCTION, List.of(media, metadata));

        // 4. Send to OpenAI
        var response = chatModel.call(new Prompt(userMessage));
        String aiResponse = response.getResult().getOutput().getText();

        // 5. Update the Model for Thymeleaf
        model.addAttribute("imageSrc", imageSrc);
        model.addAttribute("analysis", aiResponse);

        return "upload";
    }
}