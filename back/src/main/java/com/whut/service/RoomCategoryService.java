package com.whut.service;

import java.util.List;

public interface RoomCategoryService {
    
    // 为会议室分配标签
    void addCategoryToRoom(Integer roomId, Integer categoryId);
    
    // 为会议室分配多个标签
    void addCategoriesToRoom(Integer roomId, List<Integer> categoryIds);
    
    // 移除会议室的某个标签
    void removeCategoryFromRoom(Integer roomId, Integer categoryId);
    
    // 移除会议室的所有标签
    void removeAllCategoriesFromRoom(Integer roomId);
    
    // 查询会议室的所有标签ID
    List<Integer> getCategoryIdsByRoomId(Integer roomId);
    
    // 查询标签关联的所有会议室ID
    List<Integer> getRoomIdsByCategoryId(Integer categoryId);
    
    // 查询多个标签关联的会议室ID（多标签筛选）
    List<Integer> getRoomIdsByCategoryIds(List<Integer> categoryIds);
}

