package com.github.shepherdviolet.sample.samples.mybatis.dao;

import com.github.shepherdviolet.sample.samples.mybatis.entity.UserAuth;

import java.util.List;

public interface UserAuthDao {

    int insert(UserAuth record);

    List<UserAuth> select();

}
