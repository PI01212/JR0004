package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.SkillsDTO.SkillsListDTO;
import com.system.dto.StudentDTO.StuAddDTO;
import com.system.dto.StudentDTO.StuListDTO;
import com.system.dto.StudentDTO.StuUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Student;

import java.util.List;

public interface StuService extends IService<Student> {

    ResponseResult getStuList(StuListDTO stuListDTO);
    ResponseResult addStudent(StuAddDTO stuAddDTO);
    ResponseResult updateStudent(StuUpdateDTO stuUpdateDTO);
    ResponseResult deleteStudents(List<Long> ids);
}
