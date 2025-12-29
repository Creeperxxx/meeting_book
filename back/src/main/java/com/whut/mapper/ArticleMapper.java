package com.whut.mapper;

import com.whut.pojo.Article;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleMapper {
    //新增
    @Insert("insert into article(title,content,cover_img,state,room_id,rating,category_id,create_user,create_time,update_time) " +
            "values(#{title},#{content},#{coverImg},#{state},#{roomId},#{rating},#{categoryId},#{createUser},#{createTime},#{updateTime})")
    void add(Article article);

    //条件分页列表查询（所有用户可查看已发布的心得）
    //查询的语句在resources/com.itheima.mapper/ArticleMapper.xml
    List<Article> list(Integer roomId, Integer rating, String state);
    
    //根据ID查询文章详情
    @Select("select * from article where id=#{id}")
    Article findById(Integer id);
    
    //根据会议室ID查询该会议室的所有已发布心得
    @Select("select * from article where room_id=#{roomId} and state='已发布' order by create_time desc")
    List<Article> listByRoomId(Integer roomId);
    
    //更新文章
    @Update("update article set title=#{title},content=#{content},cover_img=#{coverImg},state=#{state}," +
            "room_id=#{roomId},rating=#{rating},category_id=#{categoryId},update_time=#{updateTime} where id=#{id}")
    void update(Article article);
    
    //删除文章
    @Delete("delete from article where id=#{id}")
    void deleteById(Integer id);
    
    //查询当前用户发布的所有心得
    //查询的语句在resources/com.itheima.mapper/ArticleMapper.xml
    List<Article> listMyArticles(Integer userId, String state);
}
