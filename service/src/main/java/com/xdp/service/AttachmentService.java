package com.xdp.service;

import com.xdp.lib.exceptions.BusinessException;
import com.xdp.model.Attachment;
import com.xdp.repository.AttachmentRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Service
@Transactional
@RequiredArgsConstructor
public class AttachmentService {
    private final AttachmentRepo attachmentRepo;

    // Define the maximum file size (10MB)
    final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB in bytes

    public List<Attachment> save(List<MultipartFile> files) {
        List<Attachment> attachments = new ArrayList<Attachment>();
        files.forEach(file -> {
            try {
                if (!isPdf(file)) {
                    throw new IOException("Invalid PDF file: " + file.getOriginalFilename());
                }

                // Kiểm tra kích thước file PDF
                if (file.getSize() > MAX_FILE_SIZE) {
                    throw new IOException("File size exceeds the maximum limit of 10MB: " + file.getOriginalFilename());
                }
                Attachment attachment = new Attachment();
                attachment.setFilename(file.getOriginalFilename());
                attachment.setFileData(file.getBytes());
                attachments.add(attachment);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        return attachmentRepo.saveAll(attachments);
    }

    // Kiểm tra xem file có phải là PDF không
    private boolean isPdf(MultipartFile file) {
        // Kiểm tra MIME type
        String mimeType = file.getContentType();
        if (mimeType == null || !mimeType.equals("application/pdf")) {
            return false;
        }

        // Kiểm tra magic bytes (tín hiệu bắt đầu của file PDF)
        try {
            byte[] fileBytes = file.getBytes();
            if (fileBytes.length > 4) {
                String fileSignature = new String(fileBytes, 0, 4);
                // PDF files start with "%PDF"
                return fileSignature.equals("%PDF");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Phương thức để lấy Attachment theo id
    public ResponseEntity<byte[]> getAttachmentByRefId(String id) {
        Attachment attachment = attachmentRepo.findById(id)
                .orElseThrow(() -> new BusinessException("File-not-found"));

        // Xác định tên file và kiểu MIME
        String filename = attachment.getFilename();
        byte[] fileData = attachment.getFileData();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF); // hoặc MediaType.APPLICATION_OCTET_STREAM nếu không chắc
        headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename(filename)
                .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(fileData);
    }
}
