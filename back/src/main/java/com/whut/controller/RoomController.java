package com.whut.controller;

import com.whut.pojo.PageBean;
import com.whut.pojo.Result;
import com.whut.pojo.Room;
import com.whut.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
//import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;


@RestController
@RequestMapping("/room")
@Validated
public class RoomController {
  @Autowired
  private RoomService roomService;
  @Autowired
  private StringRedisTemplate stringRedisTemplate;

  @PostMapping("/add") //  注册接口的请求方式是post
  public Result add(@RequestBody @Validated Room room) {
      roomService.add(room);
      return Result.success();
  }

  @GetMapping("/list")
  public Result<PageBean<Room>> list(
          Integer pageNum,
          Integer pageSize,
          @RequestParam(required = false) String roomname,
          @RequestParam(required = false) String username,
          @RequestParam(required = false) List<Integer> categoryIds
  ) {
    PageBean<Room> pb =  roomService.list(pageNum,pageSize,roomname,username,categoryIds);
    return Result.success(pb);
  }

   @PutMapping("/update")
    public Result update(@RequestBody @Validated Room room) {
        roomService.update(room);
        return Result.success();
    }


  @DeleteMapping("/delete")
  public Result delete(Integer id){
    roomService.deleteById(id);
    return Result.success();
  }

}