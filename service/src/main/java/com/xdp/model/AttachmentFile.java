package com.xdp.model;

import com.xdp.dto.AttachmentFileDto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Entity
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "attachment_file")
@SQLDelete(sql = "UPDATE {h-schema}attachment_file  SET status = 0 WHERE id=? AND version = ?")
@Where(clause="status <> 0")
public class AttachmentFile extends ExPersistableEntity<Long>{
    @Id
    @GenericGenerator(name = "id",strategy = "com.xdp.lib.generator.SnowflakeId")
    @GeneratedValue(generator = "id")
    private Long id;
    private String type;
    private String method;
    private String url;
    private String fileName;
    private Long parentId;

    public static AttachmentFile of(Long cid, String uid, AttachmentFileDto dto){
        return AttachmentFile.builder()
                .url(dto.getUrl())
                .fileName(dto.getFileName())
                .parentId(dto.getParentId())
                .type(dto.getType())
                .method(dto.getMethod())
                .companyId(cid)
                .createBy(uid)
                .build();
    }

    public static AttachmentFileDto toDTO(Long cid, String uid, AttachmentFile dto){
        return AttachmentFileDto.builder()
                .type(dto.getType())
                .url(dto.getUrl())
                .fileName(dto.getFileName())
                .method(dto.getMethod())
                .parentId(dto.getParentId())
                .build();
    }
}
