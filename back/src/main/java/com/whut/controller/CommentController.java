package com.whut.controller;

import com.whut.pojo.Comment;
import com.whut.pojo.Result;
import com.whut.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {

  @Autowired
  private CommentService commentService;

  /**
   * 发表评论（所有登录用户）
   */
  @PostMapping
  public Result add(@RequestBody @Validated(Comment.Add.class) Comment comment) {
    try {
      commentService.addComment(comment);
      return Result.success();
    } catch (Exception e) {
      return Result.error(e.getMessage());
    }
  }

  /**
   * 根据文章ID查询评论列表（按时间顺序）
   */
  @GetMapping("/article/{articleId}")
  public Result<List<Comment>> listByArticleId(@PathVariable Integer articleId) {
    List<Comment> comments = commentService.getCommentsByArticleId(articleId);
    return Result.success(comments);
  }

  /**
   * 编辑评论（仅评论作者本人）
   */
  @PutMapping
  public Result update(@RequestBody @Validated(Comment.Update.class) Comment comment) {
    try {
      commentService.updateComment(comment);
      return Result.success();
    } catch (RuntimeException e) {
      return Result.error(e.getMessage());
    } catch (Exception e) {
      return Result.error("更新失败");
    }
  }

  /**
   * 删除评论（仅评论作者本人）
   */
  @DeleteMapping("/{id}")
  public Result delete(@PathVariable Integer id) {
    try {
      commentService.deleteComment(id);
      return Result.success();
    } catch (RuntimeException e) {
      return Result.error(e.getMessage());
    } catch (Exception e) {
      return Result.error("删除失败");
    }
  }

  /**
   * 获取评论详情
   */
  @GetMapping("/{id}")
  public Result<Comment> detail(@PathVariable Integer id) {
    Comment comment = commentService.getCommentById(id);
    if (comment == null) {
      return Result.error("评论不存在");
    }
    return Result.success(comment);
  }
}