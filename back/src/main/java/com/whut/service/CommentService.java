package com.whut.service;

import com.whut.pojo.Comment;

import java.util.List;

public interface CommentService {
    // 发表评论
    void addComment(Comment comment);
    
    // 根据文章ID查询评论列表
    List<Comment> getCommentsByArticleId(Integer articleId);
    
    // 编辑评论
    void updateComment(Comment comment);
    
    // 删除评论
    void deleteComment(Integer id);
    
    // 根据ID查询评论
    Comment getCommentById(Integer id);
}