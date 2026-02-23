package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.SkillsDTO.SkillsAddDTO;
import com.system.dto.SkillsDTO.SkillsFilterDTO;
import com.system.dto.SkillsDTO.SkillsListDTO;
import com.system.dto.SkillsDTO.SkillsUpdateDTO;
import com.system.entity.Report;
import com.system.entity.ResponseResult;
import com.system.entity.Student;
import com.system.entity.StudentSkills;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ReportMapper;
import com.system.mapper.StuSkillMapper;
import com.system.service.StuService;
import com.system.service.StuSkillService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import com.system.vo.SkillsVO.SkillsVOList;
import com.system.vo.SkillsVO.ReportInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StuSkillServiceImpl extends ServiceImpl<StuSkillMapper, StudentSkills> implements StuSkillService{

    @Autowired
    private StuService stuService;

    @Autowired
    private ReportMapper reportMapper;

    @Override
    public ResponseResult getStuSkillsList(SkillsListDTO skillsListDTO) {
        Integer currentPage = skillsListDTO.getPageNum() != null ? skillsListDTO.getPageNum() : 1;
        Integer pageSize = skillsListDTO.getPageSize() != null ? skillsListDTO.getPageSize() : 10;
        SkillsFilterDTO filter = skillsListDTO.getFilterForm();
        Page<StudentSkills> page = new Page<>(currentPage, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<StudentSkills> queryWrapper = new LambdaQueryWrapper<>();

        if (filter.getSkillName() != null && !filter.getSkillName().trim().isEmpty()) {
            queryWrapper.like(StudentSkills::getSkillName, filter.getSkillName().trim());
        }
        if (filter.getProficiencyLevel() != null && !filter.getProficiencyLevel().trim().isEmpty()) {
            queryWrapper.like(StudentSkills::getProficiencyLevel, filter.getProficiencyLevel().trim());
        }

        queryWrapper.orderByAsc(StudentSkills::getId);

        // 执行分页查询
        page(page, queryWrapper);

        // 获取数据
        List<StudentSkills> list = page.getRecords();

        List<SkillsVOList> VoList = list.stream()
                .map(skill -> {
                    SkillsVOList vo = BeanCopyUtils.copyBean(skill, SkillsVOList.class);

                    // 设置 reportId
                    vo.setReportId(skill.getReportId());

                    // 使用studentId查询学生信息
                    Student student = stuService.getById(skill.getStudentId());
                    // 添加空值检查
                    if (student != null) {
                        vo.setStudentName(student.getStudentName());
                        vo.setEducationLevel(student.getEducationLevel());

                        // 使用 reportMapper 查询报告信息 - 修正：使用 reportId 而不是 studentId
                        if (skill.getReportId() != null) {
                            Report report = reportMapper.selectById(skill.getReportId()); // 这里修正了
                            if (report != null) {
                                vo.setReportURL(report.getReportURL());
                            } else {
                                vo.setReportURL("报告不存在");
                            }
                        } else {
                            vo.setReportURL("未关联报告");
                        }
                    } else {
                        // 设置默认值
                        vo.setStudentName("未知学生");
                        vo.setEducationLevel("未知学历");
                        vo.setReportURL("未关联报告");
                    }

                    return vo;
                })
                .collect(Collectors.toList());

        // 返回结果
        PageVo pageVo = new PageVo(VoList, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public List<StudentSkills> getSkillsByStudentId(Long studentId) {
        QueryWrapper<StudentSkills> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);
        return this.list(queryWrapper);
    }

    @Override
    public StudentSkills getByStudentIdAndSkillName(Long studentId, String skillName) {
        QueryWrapper<StudentSkills> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId)
                .eq("skill_name", skillName);
        return this.getOne(queryWrapper);
    }

    @Override
    public ResponseResult getReportInfo() {
        try {
            // 查询所有的学生技能记录
            List<StudentSkills> allSkills = this.list();

            // 转换为 ReportInfoVO 列表
            List<ReportInfoVO> reportInfoList = allSkills.stream()
                    .map(skill -> {
                        ReportInfoVO vo = BeanCopyUtils.copyBean(skill, ReportInfoVO.class);

                        // 设置学生信息
                        Student student = stuService.getById(skill.getStudentId());
                        if (student != null) {
                            vo.setStudentName(student.getStudentName());
                            vo.setEducationLevel(student.getEducationLevel());
                            vo.setStudentId(student.getId());
                        } else {
                            vo.setStudentName("未知学生");
                            vo.setEducationLevel("未知学历");
                        }

                        // 设置报告信息
                        if (skill.getReportId() != null) {
                            Report report = reportMapper.selectById(skill.getReportId());
                            if (report != null) {
                                vo.setReportURL(report.getReportURL());
                            } else {
                                vo.setReportURL("报告不存在");
                                vo.setReportName("报告不存在");
                            }
                        } else {
                            vo.setReportURL("未关联报告");
                            vo.setReportName("未关联报告");
                        }

                        return vo;
                    })
                    .collect(Collectors.toList());

            return ResponseResult.okResult(reportInfoList);

        } catch (Exception e) {
            log.error("获取报告信息出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }@Override
    public ResponseResult addSkill(SkillsAddDTO dto) {
        // 1. 校验学生是否存在
        if (stuService.getById(dto.getStudentId()) == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "学生不存在");
        }

        // 2. 校验该学生是否已拥有此技能（唯一性）
        StudentSkills existing = this.getByStudentIdAndSkillName(dto.getStudentId(), dto.getSkillName());
        if (existing != null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "该学生已拥有此技能");
        }

        // 3. 保存
        StudentSkills skill = BeanCopyUtils.copyBean(dto, StudentSkills.class);
        skill.setCreateTime(LocalDateTime.now());
        skill.setUpdateTime(LocalDateTime.now());

        boolean saved = this.save(skill);
        if (saved) {
            return ResponseResult.okResult("技能添加成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult updateSkill(SkillsUpdateDTO dto) {
        // 1. 检查技能记录是否存在
        StudentSkills existing = this.getById(dto.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "技能记录不存在");
        }

        // 2. 如果更换了学生，需校验新学生是否存在
        if (!existing.getStudentId().equals(dto.getStudentId())) {
            if (stuService.getById(dto.getStudentId()) == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "目标学生不存在");
            }
        }

        // 3. 校验是否与其他技能冲突（同一学生 + 同名技能）
        StudentSkills conflict = this.lambdaQuery()
                .ne(StudentSkills::getId, dto.getId())
                .eq(StudentSkills::getStudentId, dto.getStudentId())
                .eq(StudentSkills::getSkillName, dto.getSkillName())
                .one();
        if (conflict != null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST, "该学生已拥有此技能");
        }

        // 4. 更新
        StudentSkills updated = BeanCopyUtils.copyBean(dto, StudentSkills.class);
        updated.setId(dto.getId());
        updated.setUpdateTime(LocalDateTime.now());

        boolean success = this.updateById(updated);
        if (success) {
            return ResponseResult.okResult("技能更新成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult deleteSkills(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "请选择要删除的技能");
        }

        boolean removed = this.removeByIds(ids);
        if (removed) {
            return ResponseResult.okResult("删除成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }




}