package com.whut.service.impl;

import com.whut.mapper.CategoryMapper;
import com.whut.mapper.RoomCategoryMapper;
import com.whut.pojo.Category;
import com.whut.service.CategoryService;
import com.whut.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CategoryServiceImpl implements CategoryService {

  @Autowired
  private CategoryMapper categoryMapper;
  
  @Autowired
  private RoomCategoryMapper roomCategoryMapper;

  @Override
  public void add(Category category) {
    //补充属性值
    category.setCreateTime(LocalDateTime.now());
    category.setUpdateTime(LocalDateTime.now());

    Map<String,Object> map = ThreadLocalUtil.get();
    Integer userId = (Integer) map.get("id");
    category.setCreateUser(userId);
    categoryMapper.add(category);
  }

  @Override
  public List<Category> list() {
    // 所有用户都可以查看所有标签（不限制为当前用户创建的）
    return categoryMapper.listAll();
  }

  @Override
  public Category findById(Integer id) {
    Category c = categoryMapper.findById(id);
    return c;
  }

  @Override
  public void update(Category category) {
    category.setUpdateTime(LocalDateTime.now());
    categoryMapper.update(category);
  }

  @Override
  public void deleteById(Integer id) {
    // 删除标签前，先删除所有关联关系
    roomCategoryMapper.deleteByCategoryId(id);
    // 然后删除标签
    categoryMapper.deleteById(id);
  }
}
