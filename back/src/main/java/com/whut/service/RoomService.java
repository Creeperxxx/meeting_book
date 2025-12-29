package com.whut.service;

import com.whut.pojo.PageBean;
import com.whut.pojo.Room;

import java.util.List;

public interface RoomService {

  void add(Room room);

  // 条件分页列表查询--获取全部会议室
  PageBean<Room> list(Integer pageNum, Integer pageSize, String roomname, String username, List<Integer> categoryIds);
  
  //更新
  void update(Room room);
  
  void deleteById(Integer id);

}
