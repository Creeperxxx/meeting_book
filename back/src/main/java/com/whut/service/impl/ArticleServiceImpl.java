package com.whut.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.whut.mapper.ArticleMapper;
import com.whut.mapper.CommentMapper;
import com.whut.pojo.Article;
import com.whut.pojo.PageBean;
import com.whut.service.ArticleService;
import com.whut.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public void add(Article article) {
        //补充属性值
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());

        Map<String,Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        article.setCreateUser(userId);
        
        // 如果state为空，默认为"已发布"
        if (article.getState() == null || article.getState().isEmpty()) {
            article.setState("已发布");
        }

        articleMapper.add(article);
    }

    @Override
    public PageBean<Article> list(Integer pageNum, Integer pageSize, Integer roomId, Integer rating, String state) {
        //1.创建PageBean对象
        PageBean<Article> pb = new PageBean<>();

        //2.开启分页查询 PageHelper
        PageHelper.startPage(pageNum,pageSize);

        //3.调用mapper（所有用户可查看已发布的心得）
        // 如果state为空，默认只查询已发布的心得
        if (state == null || state.isEmpty()) {
            state = "已发布";
        }
        List<Article> as = articleMapper.list(roomId, rating, state);
        //Page中提供了方法,可以获取PageHelper分页查询后 得到的总记录条数和当前页数据
        Page<Article> p = (Page<Article>) as;

        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }
    
    @Override
    public Article findById(Integer id) {
        return articleMapper.findById(id);
    }
    
    @Override
    public List<Article> listByRoomId(Integer roomId) {
        // 查询某会议室的所有已发布心得
        return articleMapper.listByRoomId(roomId);
    }
    
    @Override
    public void update(Article article) {
        // 检查权限：只有作者本人可以编辑
        Map<String,Object> map = ThreadLocalUtil.get();
        Integer currentUserId = (Integer) map.get("id");
        
        Article existingArticle = articleMapper.findById(article.getId());
        if (existingArticle == null) {
            throw new RuntimeException("文章不存在");
        }
        
        if (!existingArticle.getCreateUser().equals(currentUserId)) {
            throw new RuntimeException("无权限操作，只能编辑自己发布的心得");
        }
        
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.update(article);
    }
    
    @Override
    public void deleteById(Integer id) {
        // 检查权限：只有作者本人可以删除
        Map<String,Object> map = ThreadLocalUtil.get();
        Integer currentUserId = (Integer) map.get("id");
        
        Article article = articleMapper.findById(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");
        }
        
        if (!article.getCreateUser().equals(currentUserId)) {
            throw new RuntimeException("无权限操作，只能删除自己发布的心得");
        }
        
        // 先删除该文章的所有评论（解决外键约束问题）
        commentMapper.deleteByArticleId(id);
        
        // 再删除文章
        articleMapper.deleteById(id);
    }
    
    @Override
    public PageBean<Article> listMyArticles(Integer pageNum, Integer pageSize, String state) {
        //1.创建PageBean对象
        PageBean<Article> pb = new PageBean<>();

        //2.开启分页查询 PageHelper
        PageHelper.startPage(pageNum,pageSize);

        //3.调用mapper（查询当前用户发布的心得）
        Map<String,Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        List<Article> as = articleMapper.listMyArticles(userId, state);
        Page<Article> p = (Page<Article>) as;

        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }
}
