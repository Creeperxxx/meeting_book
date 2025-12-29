package com.whut.pojo;


import com.whut.anno.State;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.groups.Default;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Article {
    @NotNull(groups = Update.class)
    private Integer id;//主键ID
    
    @NotEmpty(groups = {Add.class, Update.class})
    @Pattern(regexp = "^.{1,50}$", groups = {Add.class, Update.class}, message = "标题长度必须在1-50字之间")
    private String title;//文章标题
    
    @NotEmpty(groups = {Add.class, Update.class})
    private String content;//文章内容
    
    // 封面图像（可选），如果有值则必须是URL格式
    private String coverImg;//封面图像（可选）

    @State(groups = {Add.class, Update.class})
    private String state;//发布状态 已发布|草稿
    
    @NotNull(groups = {Add.class, Update.class}, message = "必须选择会议室")
    private Integer roomId;//关联的会议室ID
    
    @NotNull(groups = {Add.class, Update.class}, message = "必须进行评分")
    @Min(value = 1, groups = {Add.class, Update.class}, message = "评分最低为1星")
    @Max(value = 5, groups = {Add.class, Update.class}, message = "评分最高为5星")
    private Integer rating;//评分（1-5星）
    
    private Integer categoryId;//文章分类id（可选）
    private Integer createUser;//创建人ID
    private LocalDateTime createTime;//创建时间
    private LocalDateTime updateTime;//更新时间
    
    public interface Add extends Default {
    }
    
    public interface Update extends Default {
    }
}
