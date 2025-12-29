package com.whut.service;

import com.whut.pojo.Category;

import java.util.List;

public interface CategoryService {
  //新增分类
  void add(Category category);

  //列表查询
  List<Category> list();

  //根据id查询分类信息
  Category findById(Integer id);

  //更新分类
  void update(Category category);

  //删除分类（会先删除所有关联关系）
  void deleteById(Integer id);
}
