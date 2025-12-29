package com.whut.service;

import com.whut.pojo.Article;
import com.whut.pojo.PageBean;

import java.util.List;

public interface ArticleService {
    //新增文章
    void add(Article article);

    //条件分页列表查询（所有用户可查看已发布的心得）
    PageBean<Article> list(Integer pageNum, Integer pageSize, Integer roomId, Integer rating, String state);
    
    //根据ID查询文章详情
    Article findById(Integer id);
    
    //根据会议室ID查询该会议室的所有心得（所有用户）
    List<Article> listByRoomId(Integer roomId);
    
    //更新文章（仅作者本人）
    void update(Article article);
    
    //删除文章（仅作者本人）
    void deleteById(Integer id);
    
    //查询当前用户发布的所有心得（用于个人中心）
    PageBean<Article> listMyArticles(Integer pageNum, Integer pageSize, String state);
}
