package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.SkillsDTO.SkillsAddDTO;
import com.system.dto.SkillsDTO.SkillsListDTO;
import com.system.dto.SkillsDTO.SkillsUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.StudentSkills;

import java.util.List;

public interface StuSkillService extends IService<StudentSkills> {
    ResponseResult getStuSkillsList(SkillsListDTO skillsListDTO);
    ResponseResult getReportInfo();

    // 新增
    ResponseResult addSkill(SkillsAddDTO dto);
    // 修改
    ResponseResult updateSkill(SkillsUpdateDTO dto);
    // 删除（支持批量）
    ResponseResult deleteSkills(List<Long> ids);

    // 已有方法保留
    List<StudentSkills> getSkillsByStudentId(Long studentId);
    StudentSkills getByStudentIdAndSkillName(Long studentId, String skillName);
}