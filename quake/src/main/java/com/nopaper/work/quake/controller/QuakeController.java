/**
 * @package com.nopaper.work.quake.controller -> quake
 * @author saikatbarman
 * @date 2025 14-Nov-2025 11:20:31 pm
 * @git 
 */
package com.nopaper.work.quake.controller;

import java.io.IOException;
import java.util.Base64;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * 
 */

@Controller
@CrossOrigin(origins = "*")
public class QuakeController {

	
	private final ChatClient chatClient;
	
	// PRE-DEFINED PROMPT / INSTRUCTION
    private static final String INSTRUCTION = "You are an expert Insurance Appraiser who deals in Earthquake Damage Assessments. As a primary assessor, Analyze the attached image in detail. " +
            "Identify the main objects, understand the pattern "
    		+ "refer to the major assessment criteria - "
    		+ "1. Emanating from coloumns/beams. "
    		+ "2. Pattern - Usually diagonal / X-shaped / stair-step can be considered"
    		+ "3. Width - Wide (> 3mm), often widening "
    		+ "4. Depth - Deep, through wall structure "
    		+ "5. Progression - Sudden + keeps widening after quake "
    		+ "6. Associated signs - Doors jamming, sloping floors, multiple cracks, adjacent beam or pillar"
    		+ "7. Distinguish between False Positive and Positive for verification"
    		+ "8. Identify the Negative Use Images for rejection; this is critical. "
    		+ "9. Achieve 80% confidence Level"
            + "10. Provide the output in a structured bulleted list.";
	
	public QuakeController(ChatClient.Builder builder) {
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
