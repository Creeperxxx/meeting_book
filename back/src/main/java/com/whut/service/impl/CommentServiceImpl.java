package com.whut.service.impl;

import com.whut.mapper.CommentMapper;
import com.whut.pojo.Comment;
import com.whut.service.CommentService;
import com.whut.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public void addComment(Comment comment) {
        // 补充属性值
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());

        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        comment.setCreateUser(userId);

        commentMapper.insert(comment);
    }

    @Override
    public List<Comment> getCommentsByArticleId(Integer articleId) {
        return commentMapper.selectByArticleId(articleId);
    }

    @Override
    public void updateComment(Comment comment) {
        // 检查权限：只有评论作者本人可以编辑
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer currentUserId = (Integer) map.get("id");

        Comment existingComment = commentMapper.selectById(comment.getId());
        if (existingComment == null) {
            throw new RuntimeException("评论不存在");
        }

        if (!existingComment.getCreateUser().equals(currentUserId)) {
            throw new RuntimeException("无权限操作，只能编辑自己的评论");
        }

        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.update(comment);
    }

    @Override
    public void deleteComment(Integer id) {
        // 检查权限：只有评论作者本人可以删除
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer currentUserId = (Integer) map.get("id");

        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        if (!comment.getCreateUser().equals(currentUserId)) {
            throw new RuntimeException("无权限操作，只能删除自己的评论");
        }

        commentMapper.delete(id);
    }

    @Override
    public Comment getCommentById(Integer id) {
        return commentMapper.selectById(id);
    }
}