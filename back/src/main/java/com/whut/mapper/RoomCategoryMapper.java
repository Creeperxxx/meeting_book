package com.whut.mapper;

import com.whut.pojo.RoomCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoomCategoryMapper {
    
    // 为会议室分配标签
    @Insert("insert into room_category(room_id, category_id, create_time) " +
            "values(#{roomId}, #{categoryId}, #{createTime})")
    void add(RoomCategory roomCategory);
    
    // 删除会议室的某个标签
    @Delete("delete from room_category where room_id=#{roomId} and category_id=#{categoryId}")
    void deleteByRoomIdAndCategoryId(Integer roomId, Integer categoryId);
    
    // 删除会议室的所有标签
    @Delete("delete from room_category where room_id=#{roomId}")
    void deleteByRoomId(Integer roomId);
    
    // 删除标签的所有关联（删除标签时使用）
    @Delete("delete from room_category where category_id=#{categoryId}")
    void deleteByCategoryId(Integer categoryId);
    
    // 查询会议室的所有标签ID
    @Select("select category_id from room_category where room_id=#{roomId}")
    List<Integer> findCategoryIdsByRoomId(Integer roomId);
    
    // 查询标签关联的所有会议室ID
    @Select("select room_id from room_category where category_id=#{categoryId}")
    List<Integer> findRoomIdsByCategoryId(Integer categoryId);
    
    // 查询多个标签关联的会议室ID（多标签筛选）
    @Select("<script>" +
            "select distinct room_id from room_category where category_id in " +
            "<foreach collection='categoryIds' item='categoryId' open='(' separator=',' close=')'>" +
            "#{categoryId}" +
            "</foreach>" +
            "</script>")
    List<Integer> findRoomIdsByCategoryIds(@Param("categoryIds") List<Integer> categoryIds);
    
    // 检查关联是否存在
    @Select("select count(*) from room_category where room_id=#{roomId} and category_id=#{categoryId}")
    int exists(Integer roomId, Integer categoryId);
}

