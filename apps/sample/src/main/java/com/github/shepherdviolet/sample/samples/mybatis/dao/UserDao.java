package com.github.shepherdviolet.sample.samples.mybatis.dao;

import com.github.shepherdviolet.sample.samples.mybatis.entity.User;

import java.util.List;

public interface UserDao {

    int insert(User record);

    List<User> select();

}
