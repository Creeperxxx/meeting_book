package com.whut.controller;

import com.whut.pojo.Category;
import com.whut.pojo.Result;
import com.whut.service.CategoryService;
import com.whut.utils.UserRoleUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {
  @Autowired
  private CategoryService categoryService;

  @PostMapping // url 是/category  post请求
  public Result add(@RequestBody @Validated(Category.Add.class) Category category){
    // 检查管理员权限
    if (!UserRoleUtil.isAdmin()) {
      return Result.error("无权限操作，仅管理员可创建分类标签");
    }
    categoryService.add(category);
    return Result.success();
  }

  @GetMapping // url 是/category  get请求
//  页面接收到的是数组
  public Result<List<Category>> list(){
    // 所有用户都可以查看标签列表
    List<Category> cs = categoryService.list();
    return Result.success(cs);
  }

  @GetMapping("/detail")
  public Result<Category> detail(Integer id){
    Category c = categoryService.findById(id);
    return Result.success(c);
  }

  @PutMapping // url 是/category  put请求
  public Result update(@RequestBody @Validated(Category.Update.class) Category category){
    // 检查管理员权限
    if (!UserRoleUtil.isAdmin()) {
      return Result.error("无权限操作，仅管理员可编辑分类标签");
    }
    categoryService.update(category);
    return Result.success();
  }

  @DeleteMapping
  public Result delete(Integer id){
    // 检查管理员权限
    if (!UserRoleUtil.isAdmin()) {
      return Result.error("无权限操作，仅管理员可删除分类标签");
    }
    // 删除标签（Service层会先删除所有关联关系）
    categoryService.deleteById(id);
    return Result.success();
  }
}
