package com.whut.controller;

import com.whut.pojo.Result;
import com.whut.service.RoomCategoryService;
import com.whut.utils.UserRoleUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/room-category")
public class RoomCategoryController {
    
    @Autowired
    private RoomCategoryService roomCategoryService;
    
    /**
     * 为会议室分配标签（管理员）
     */
    @PostMapping("/add")
    public Result addCategoryToRoom(@RequestParam Integer roomId, @RequestParam Integer categoryId) {
        // 检查管理员权限
        if (!UserRoleUtil.isAdmin()) {
            return Result.error("无权限操作，仅管理员可为会议室分配标签");
        }
        roomCategoryService.addCategoryToRoom(roomId, categoryId);
        return Result.success();
    }
    
    /**
     * 为会议室分配多个标签（管理员）
     */
    @PostMapping("/add-batch")
    public Result addCategoriesToRoom(@RequestParam Integer roomId, @RequestBody List<Integer> categoryIds) {
        // 检查管理员权限
        if (!UserRoleUtil.isAdmin()) {
            return Result.error("无权限操作，仅管理员可为会议室分配标签");
        }
        roomCategoryService.addCategoriesToRoom(roomId, categoryIds);
        return Result.success();
    }
    
    /**
     * 移除会议室的某个标签（管理员）
     */
    @DeleteMapping("/remove")
    public Result removeCategoryFromRoom(@RequestParam Integer roomId, @RequestParam Integer categoryId) {
        // 检查管理员权限
        if (!UserRoleUtil.isAdmin()) {
            return Result.error("无权限操作，仅管理员可移除会议室标签");
        }
        roomCategoryService.removeCategoryFromRoom(roomId, categoryId);
        return Result.success();
    }
    
    /**
     * 查询会议室的所有标签ID（所有用户）
     */
    @GetMapping("/room/{roomId}")
    public Result<List<Integer>> getCategoryIdsByRoomId(@PathVariable Integer roomId) {
        List<Integer> categoryIds = roomCategoryService.getCategoryIdsByRoomId(roomId);
        return Result.success(categoryIds);
    }
    
    /**
     * 查询标签关联的所有会议室ID（所有用户）
     */
    @GetMapping("/category/{categoryId}")
    public Result<List<Integer>> getRoomIdsByCategoryId(@PathVariable Integer categoryId) {
        List<Integer> roomIds = roomCategoryService.getRoomIdsByCategoryId(categoryId);
        return Result.success(roomIds);
    }
}

