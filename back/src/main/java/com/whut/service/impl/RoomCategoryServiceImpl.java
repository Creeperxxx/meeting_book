package com.whut.service.impl;

import com.whut.mapper.RoomCategoryMapper;
import com.whut.pojo.RoomCategory;
import com.whut.service.RoomCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomCategoryServiceImpl implements RoomCategoryService {
    
    @Autowired
    private RoomCategoryMapper roomCategoryMapper;
    
    @Override
    public void addCategoryToRoom(Integer roomId, Integer categoryId) {
        // 检查是否已存在
        if (roomCategoryMapper.exists(roomId, categoryId) > 0) {
            return; // 已存在，不重复添加
        }
        
        RoomCategory roomCategory = new RoomCategory();
        roomCategory.setRoomId(roomId);
        roomCategory.setCategoryId(categoryId);
        roomCategory.setCreateTime(LocalDateTime.now());
        roomCategoryMapper.add(roomCategory);
    }
    
    @Override
    public void addCategoriesToRoom(Integer roomId, List<Integer> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return;
        }
        for (Integer categoryId : categoryIds) {
            addCategoryToRoom(roomId, categoryId);
        }
    }
    
    @Override
    public void removeCategoryFromRoom(Integer roomId, Integer categoryId) {
        roomCategoryMapper.deleteByRoomIdAndCategoryId(roomId, categoryId);
    }
    
    @Override
    public void removeAllCategoriesFromRoom(Integer roomId) {
        roomCategoryMapper.deleteByRoomId(roomId);
    }
    
    @Override
    public List<Integer> getCategoryIdsByRoomId(Integer roomId) {
        return roomCategoryMapper.findCategoryIdsByRoomId(roomId);
    }
    
    @Override
    public List<Integer> getRoomIdsByCategoryId(Integer categoryId) {
        return roomCategoryMapper.findRoomIdsByCategoryId(categoryId);
    }
    
    @Override
    public List<Integer> getRoomIdsByCategoryIds(List<Integer> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return List.of();
        }
        return roomCategoryMapper.findRoomIdsByCategoryIds(categoryIds);
    }
}

