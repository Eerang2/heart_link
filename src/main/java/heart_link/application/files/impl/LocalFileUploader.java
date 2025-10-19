package heart_link.application.files.impl;

import heart_link.application.files.FileUpload;
import heart_link.application.member.enums.ImageType;
import heart_link.application.member.repository.entity.ProfileImageEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class LocalFileUploader implements FileUpload<ProfileImageEntity> {


    private final String SAVE_DIR = Paths.get(
            System.getProperty("user.dir"),
            "uploads", "profile"
    ).toString();

    private final String ACCESS_PATH;
    private final String BASE_URL;


    public LocalFileUploader(@Value("${profile.image.path}") String accessPath,
                             @Value("${profile.image.url.prefix}") String BASE_URL
    ) {
        this.ACCESS_PATH = accessPath;
        this.BASE_URL = BASE_URL;
    }

    @Override
    public List<ProfileImageEntity> upload(List<MultipartFile> files) {
        List<ProfileImageEntity> uploadedUrls = new ArrayList<>();


        File saveDir = new File(SAVE_DIR);
        if (!saveDir.exists() && !saveDir.mkdirs()) {
            throw new RuntimeException("디렉토리 생성 실패: " + SAVE_DIR);
        }

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            String uniqueFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            File destination = new File(saveDir, uniqueFileName);

            try {
                file.transferTo(destination);
            } catch (IOException e) {
                throw new RuntimeException("파일 저장 실패", e);
            }

            String accessUrl = BASE_URL + ACCESS_PATH + "/" + uniqueFileName;
            ImageType imageType = ImageType.fromMimeType(file.getContentType());
            uploadedUrls.add(ProfileImageEntity.of(accessUrl, imageType));
        }

        return uploadedUrls;
    }

    public ProfileImageEntity upload(MultipartFile file) {
        return upload(List.of(file)).get(0);
    }

    @Override
    public void delete(String url) {
        if (url == null) return;

        // URL → 파일 이름만 추출
        String fileName = url.substring(url.lastIndexOf("/") + 1);

        // 저장된 경로에 있는 파일 생성
        File file = new File(SAVE_DIR, fileName);

        if (file.exists()) {
            boolean deleted = file.delete();
            if (!deleted) {
                System.err.println("파일 삭제 실패: " + file.getAbsolutePath());
            }
        }
    }
}

