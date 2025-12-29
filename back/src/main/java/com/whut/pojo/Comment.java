package com.whut.pojo;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.Default;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {
    @NotNull(groups = Update.class)
    private Integer id; // 评论ID（主键）
    
    @NotNull(groups = {Add.class, Update.class}, message = "必须关联文章")
    private Integer articleId; // 关联的文章ID（外键）
    
    @NotEmpty(groups = {Add.class, Update.class}, message = "评论内容不能为空")
    private String content; // 评论内容
    
    private Integer createUser; // 评论用户ID（外键）
    private LocalDateTime createTime; // 评论时间
    private LocalDateTime updateTime; // 更新时间
    
    public interface Add extends Default {}
    public interface Update extends Default {}
}