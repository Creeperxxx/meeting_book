package com.whut.controller;

import com.whut.pojo.Article;
import com.whut.pojo.PageBean;
import com.whut.pojo.Result;
import com.whut.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/article")
public class ArticleController {

  @Autowired
  private ArticleService articleService;

  /**
   * 发布心得文章
   */
  @PostMapping
  public Result add(@RequestBody @Validated(Article.Add.class) Article article) {
    try {
      articleService.add(article);
      return Result.success();
    } catch (Exception e) {
      return Result.error(e.getMessage());
    }
  }

  /**
   * 心得列表查询（所有用户可查看已发布的心得）
   * 支持按会议室、评分、发布状态筛选
   */
  @GetMapping
  public Result<PageBean<Article>> list(
          Integer pageNum,
          Integer pageSize,
          @RequestParam(required = false) Integer roomId,
          @RequestParam(required = false) Integer rating,
          @RequestParam(required = false) String state
  ) {
    PageBean<Article> pb = articleService.list(pageNum, pageSize, roomId, rating, state);
    return Result.success(pb);
  }

  /**
   * 获取文章详情
   */
  @GetMapping("/{id}")
  public Result<Article> detail(@PathVariable Integer id) {
    Article article = articleService.findById(id);
    if (article == null) {
      return Result.error("文章不存在");
    }
    return Result.success(article);
  }

  /**
   * 根据会议室ID查询该会议室的所有心得（所有用户）
   */
  @GetMapping("/room/{roomId}")
  public Result<List<Article>> listByRoomId(@PathVariable Integer roomId) {
    List<Article> articles = articleService.listByRoomId(roomId);
    return Result.success(articles);
  }

  /**
   * 编辑心得（仅作者本人）
   */
  @PutMapping
  public Result update(@RequestBody @Validated(Article.Update.class) Article article) {
    try {
      articleService.update(article);
      return Result.success();
    } catch (RuntimeException e) {
      return Result.error(e.getMessage());
    } catch (Exception e) {
      return Result.error("更新失败");
    }
  }

  /**
   * 删除心得（仅作者本人）
   */
  @DeleteMapping("/{id}")
  public Result delete(@PathVariable Integer id) {
    try {
      articleService.deleteById(id);
      return Result.success();
    } catch (RuntimeException e) {
      return Result.error(e.getMessage());
    } catch (Exception e) {
      return Result.error("删除失败");
    }
  }

  /**
   * 查询当前用户发布的所有心得（用于个人中心）
   */
  @GetMapping("/my")
  public Result<PageBean<Article>> listMyArticles(
          Integer pageNum,
          Integer pageSize,
          @RequestParam(required = false) String state
  ) {
    PageBean<Article> pb = articleService.listMyArticles(pageNum, pageSize, state);
    return Result.success(pb);
  }
}
