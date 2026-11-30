package com.school.common.file;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * សេវាកម្មគ្រប់គ្រងការផ្ទុកឯកសារ និងរូបភាពលើប្រព័ន្ធថាស (Disk File Storage Service)
 */
@Service
public class FileStorageService {

    private final Path fileStorageLocation;
    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/svg+xml"
    );

    public FileStorageService(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("មិនអាចបង្កើតថតផ្ទុកឯកសារបានឡើយ៖ " + uploadDir, ex);
        }
    }

    /**
     * រក្សាទុករូបភាព ឬឯកសារទៅក្នុងប្រព័ន្ធថាស
     *
     * @param file ឯកសារដែលបាន Upload
     * @param subDirectory ថតរង ឧទាហរណ៍ "school"
     * @param prefix បុព្វបទឈ្មោះឯកសារ ឧទាហរណ៍ "logo", "stamp", "signature"
     * @return URL សាធារណៈសម្រាប់ទាញយកឯកសារ
     */
    public String storeImage(MultipartFile file, String subDirectory, String prefix) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("សូមជ្រើសរើសឯកសាររូបភាពដែលត្រឹមត្រូវ");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("ប្រភេទឯកសារមិនត្រូវបានអនុញ្ញាតឡើយ! អនុញ្ញាតត្រឹមតែរូបភាព (JPG, PNG, GIF, WEBP, SVG)");
        }

        // កម្រិតទំហំឯកសារត្រឹម 5MB
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BadRequestException("ទំហំរូបភាពមិនត្រូវលើសពី 5MB ឡើយ");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.png");
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex);
        }

        String uniqueFileName = prefix + "_" + UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            Path targetDir = this.fileStorageLocation.resolve(subDirectory).normalize();
            Files.createDirectories(targetDir);

            Path targetLocation = targetDir.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return "/api/files/" + subDirectory + "/" + uniqueFileName;
        } catch (IOException ex) {
            throw new RuntimeException("មិនអាចរក្សាទុកឯកសាររូបភាព " + uniqueFileName + " បានឡើយ", ex);
        }
    }

    /**
     * ទាញយកឯកសារជា Resource សម្រាប់ទាញយក ឬបង្ហាញក្នុង Browser
     */
    public Resource loadFileAsResource(String subDirectory, String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(subDirectory).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("រកមិនឃើញឯកសារ៖ " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("ផ្លូវឯកសារមិនត្រឹមត្រូវ៖ " + fileName);
        }
    }
}
