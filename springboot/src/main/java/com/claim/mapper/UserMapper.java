package com.claim.mapper;

import com.claim.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);


    @Insert("INSERT INTO user (username, password, salt, real_name, phone, id_card, role, create_time) " +
            "VALUES (#{username}, #{password}, #{salt}, #{realName}, #{phone}, #{idCard}, #{role}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(@Param("id") Integer id);
    
    @Select("SELECT * FROM user")
    List<User> findAll();
    
    @Update("UPDATE user SET salt = #{salt}, phone = #{phone}, id_card = #{idCard} WHERE id = #{id}")
    int updateUser(User user);
}