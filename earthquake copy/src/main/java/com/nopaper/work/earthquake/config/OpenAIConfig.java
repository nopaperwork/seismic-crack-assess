/**
 * @package com.nopaper.work.earthquake.config -> earthquake
 * @author saikatbarman
 * @date 2025 13-Nov-2025 2:59:07 pm
 * @git 
 */
package com.nopaper.work.earthquake.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 
 */
@Configuration
public class OpenAIConfig {

	@Value("${spring.ai.openai.api-key}")
	private String openaiApiKey;
	
}
