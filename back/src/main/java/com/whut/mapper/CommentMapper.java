package com.whut.mapper;

import com.whut.pojo.Comment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentMapper {
    // 新增评论
    @Insert("insert into comment (article_id, content, create_user, create_time, update_time) values (#{articleId}, #{content}, #{createUser}, #{createTime}, #{updateTime})")
    void insert(Comment comment);
    
    // 根据文章ID查询评论列表，按时间顺序排列
    @Select("select * from comment where article_id = #{articleId} order by create_time asc")
    List<Comment> selectByArticleId(Integer articleId);
    
    // 根据ID查询评论
    @Select("select * from comment where id = #{id}")
    Comment selectById(Integer id);
    
    // 更新评论
    @Update("update comment set content = #{content}, update_time = #{updateTime} where id = #{id}")
    void update(Comment comment);
    
    // 删除评论
    @Delete("delete from comment where id = #{id}")
    void delete(Integer id);
    
    // 根据用户ID查询评论列表
    @Select("select * from comment where create_user = #{userId}")
    List<Comment> selectByUserId(Integer userId);
    
    // 根据文章ID删除所有评论
    @Delete("delete from comment where article_id = #{articleId}")
    void deleteByArticleId(Integer articleId);
}