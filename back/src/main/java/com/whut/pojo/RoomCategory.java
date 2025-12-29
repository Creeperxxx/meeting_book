package com.whut.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.Default;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议室标签关联实体类
 */
@Data
public class RoomCategory {
    @NotNull(groups = Update.class)
    private Integer id; // 关联ID
    
    @NotNull(groups = {Add.class, Update.class})
    private Integer roomId; // 会议室ID
    
    @NotNull(groups = {Add.class, Update.class})
    private Integer categoryId; // 分类标签ID
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime; // 创建时间
    
    public interface Add extends Default {
    }
    
    public interface Update extends Default {
    }
}

