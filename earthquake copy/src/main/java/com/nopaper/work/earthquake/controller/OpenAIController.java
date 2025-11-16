/**
 * @package com.nopaper.work.earthquake.controller -> earthquake
 * @author saikatbarman
 * @date 2025 13-Nov-2025 3:02:22 pm
 * @git 
 */
package com.nopaper.work.earthquake.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * 
 */
public class OpenAIController {

	@PostMapping("/earthquake-image-upload")
	public String uploadFile(@RequestParam("file") MultipartFile file) {
		if (file.isEmpty()) {
			return "Please select a file to upload.";
		}
		try {
			// Save the file to a specified location (e.g., local disk, cloud storage)
			// Example: Saving to local disk
			String uploadDir = "uploads/"; // Configure this path in application.properties or a dedicated service
			java.io.File uploadPath = new java.io.File(uploadDir);
			if (!uploadPath.exists()) {
				uploadPath.mkdirs();
			}
			java.io.File dest = new java.io.File(uploadDir + file.getOriginalFilename());
			file.transferTo(dest);
			return "File uploaded successfully: " + file.getOriginalFilename();
		} catch (Exception e) {
			return "Failed to upload file: " + e.getMessage();
		}
	}

}
