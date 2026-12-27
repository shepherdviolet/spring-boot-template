package com.github.shepherdviolet.sample.samples.mybatis.api;

import com.github.shepherdviolet.sample.samples.mybatis.dto.UserDto;

import java.util.List;

public interface UserService {

    int addUser(UserDto user);

    List<UserDto> getAllUsers();

}
