package com.system.service.impl;
import com.system.enums.AppHttpCodeEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.StudentDTO.StuAddDTO;
import com.system.dto.StudentDTO.StuListDTO;
import com.system.dto.StudentDTO.StuUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Student;
import com.system.mapper.StuMapper;
import com.system.service.StuService;
import com.system.utils.BeanCopyUtils;
import com.system.utils.Md5Util;
import com.system.vo.PageVo;
import com.system.vo.StuVO.StuVoList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class StuServiceImpl extends ServiceImpl<StuMapper, Student> implements StuService {
    @Override
    public ResponseResult getStuList(StuListDTO stuListDTO) {
        Integer currentPage = stuListDTO.getPageNum() != null ? stuListDTO.getPageNum() : 1;
        Integer pageSize = stuListDTO.getPageSize() != null ? stuListDTO.getPageSize() : 10;

        var filter = stuListDTO.getFilterForm();
        Page<Student> page = new Page<>(currentPage, pageSize);

        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(filter.getCollege())) {
            queryWrapper.like(Student::getCollege, filter.getCollege().trim());
        }
        if (StringUtils.hasText(filter.getMajor())) {
            queryWrapper.like(Student::getMajor, filter.getMajor().trim());
        }
        if (StringUtils.hasText(filter.getClassName())) {
            queryWrapper.like(Student::getClassName, filter.getClassName().trim());
        }
        if (StringUtils.hasText(filter.getStudentNumber())) {
            queryWrapper.like(Student::getStudentNumber, filter.getStudentNumber().trim());
        }
        if (StringUtils.hasText(filter.getStudentName())) {
            queryWrapper.like(Student::getStudentName, filter.getStudentName().trim());
        }
        queryWrapper.orderByAsc(Student::getId);

        this.page(page, queryWrapper);

        List<StuVoList> stuVoList = BeanCopyUtils.copyBeanList(page.getRecords(), StuVoList.class);
        PageVo pageVo = new PageVo(stuVoList, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult addStudent(StuAddDTO stuAddDTO) {
        // 校验学号唯一
        if (this.lambdaQuery().eq(Student::getStudentNumber, stuAddDTO.getStudentNumber()).exists()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST);
        }

        Student student = new Student();
        student.setStudentNumber(stuAddDTO.getStudentNumber());
        student.setStudentName(stuAddDTO.getStudentName());
        student.setAccount(stuAddDTO.getAccount());
        // 使用 Md5Util 加密密码
        String passwordHash = Md5Util.getMD5String(stuAddDTO.getPassword());
        student.setPasswordHash(passwordHash);
        student.setEmail(stuAddDTO.getEmail());
        student.setPhone(stuAddDTO.getPhone());
        student.setAddress(stuAddDTO.getAddress());
        student.setGender(stuAddDTO.getGender());
        student.setCollege(stuAddDTO.getCollege());
        student.setMajor(stuAddDTO.getMajor());
        student.setClassName(stuAddDTO.getClassName());
        student.setEducationLevel(stuAddDTO.getEducationLevel());
        student.setStatus(1); // 启用状态
        student.setEnrollmentDate(new Date());
        student.setCreateTime(new Date());
        student.setUpdateTime(new Date());

        boolean saved = this.save(student);
        if (saved) {
            return ResponseResult.okResult("新增学生成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult updateStudent(StuUpdateDTO stuUpdateDTO) {
        Student existing = this.getById(stuUpdateDTO.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 检查学号是否被其他人占用
        if (StringUtils.hasText(stuUpdateDTO.getStudentNumber())) {
            boolean exists = this.lambdaQuery()
                    .ne(Student::getId, stuUpdateDTO.getId())
                    .eq(Student::getStudentNumber, stuUpdateDTO.getStudentNumber())
                    .exists();
            if (exists) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST);
            }
            existing.setStudentNumber(stuUpdateDTO.getStudentNumber());
        }

        existing.setStudentName(stuUpdateDTO.getStudentName());
        existing.setAccount(stuUpdateDTO.getAccount());
        existing.setEmail(stuUpdateDTO.getEmail());
        existing.setPhone(stuUpdateDTO.getPhone());
        existing.setAddress(stuUpdateDTO.getAddress());
        existing.setGender(stuUpdateDTO.getGender());
        existing.setCollege(stuUpdateDTO.getCollege());
        existing.setMajor(stuUpdateDTO.getMajor());
        existing.setClassName(stuUpdateDTO.getClassName());
        existing.setEducationLevel(stuUpdateDTO.getEducationLevel());
        existing.setUpdateTime(new Date());

        boolean updated = this.updateById(existing);
        if (updated) {
            return ResponseResult.okResult("更新学生信息成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult deleteStudents(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        boolean removed = this.removeByIds(ids);
        if (removed) {
            return ResponseResult.okResult("删除成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}