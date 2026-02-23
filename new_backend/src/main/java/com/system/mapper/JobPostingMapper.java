package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.JobPosting;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobPostingMapper extends BaseMapper<JobPosting> {
}
