package com.example.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.activity.entity.ActivitySignUp;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动报名 Mapper
 */
@Mapper
public interface ActivitySignUpMapper extends BaseMapper<ActivitySignUp> {
}
