/**
 * @package com.nopaper.work.earthquake.controller -> earthquake
 * @author saikatbarman
 * @date 2025 14-Nov-2025 10:26:34 pm
 * @git 
 */
package com.nopaper.work.earthquake.controller;

import java.io.IOException;
import java.util.Base64;

import org.springframework.ai.chat.client.ChatClient;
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

/**
 * 
 */


@RestController
@RequestMapping("/gemini")
@CrossOrigin(origins = "*")
public class EarthquakeController {
	
	private final ChatClient chatClient;
	
	// PRE-DEFINED PROMPT / INSTRUCTION
    private static final String INSTRUCTION = "You are an expert analyst. Analyze the attached image in detail. " +
            "Identify the main objects, the setting, and any text visible. " +
            "Provide the output in a structured bulleted list.";
	
	public EarthquakeController(ChatClient.Builder builder) {
		this.chatClient = builder.build();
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
        
        // 3. Create the aiResponse with text (Instruction) + Media (Image)
        String aiResponse = chatClient.prompt()
                .user(u -> u.text(INSTRUCTION)
                            .media(new Media(mimeType, resource)))
                .call()
                .content();
        
        
        // 4. Update the Model for Thymeleaf
        model.addAttribute("imageSrc", imageSrc);
        model.addAttribute("analysis", aiResponse);

        return "upload";
    }
}
