/**
 * @package com.nopaper.work.earthquake.service -> earthquake
 * @author saikatbarman
 * @date 2025 13-Nov-2025 8:53:14 pm
 * @git 
 */
package com.nopaper.work.earthquake.service;

import java.io.IOException;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * 
 */
@Service
public class ImageAnalysisService {
	private final ChatClient chatClient;

	// Predefined analysis prompt
	private static final String ANALYSIS_PROMPT = """
			Analyze the uploaded image in detail. Provide the following information:

			1. **Content Description**: What is visible in the image?
			2. **Main Objects**: List the primary objects, people, or subjects.
			3. **Colors and Composition**: Describe the dominant colors and layout.
			4. **Context and Setting**: Where might this image have been taken?
			5. **Quality Assessment**: Comment on image quality, clarity, and resolution.
			6. **Suggested Use Cases**: What could this image be used for?

			Provide a comprehensive analysis in a structured format.
			""";

	public ImageAnalysisService(ChatClient.Builder chatClientBuilder) {
		this.chatClient = chatClientBuilder.build();
	}

	public String analyzeImage(MultipartFile file) throws IOException {
		// Convert MultipartFile to Media object
		Media imageMedia = Media.builder().mimeType(MimeTypeUtils.parseMimeType(file.getContentType()))
				.data(new InputStreamResource(file.getInputStream())).build();

		// Create user message with the predefined prompt and image
		UserMessage userMessage =
			    UserMessage.builder()
			        .text(ANALYSIS_PROMPT)
			        .media(List.of(imageMedia))
			        .build();
		
//		UserMessage userMessage = new UserMessage(ANALYSIS_PROMPT, List.of(imageMedia), null);
		// Create prompt and call the AI model
		Prompt prompt = new Prompt(List.of(userMessage));

		// Get the analysis response
		return chatClient.prompt(prompt).call().content();
	}

}
