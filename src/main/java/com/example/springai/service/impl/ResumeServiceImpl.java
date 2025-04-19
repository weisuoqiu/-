package com.example.springai.service.impl;

import com.example.springai.model.Resume;
import com.example.springai.service.ResumeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

@Service
public class ResumeServiceImpl implements ResumeService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public Resume saveResume(String userId, Map<String, Object> resumeData) {
        Resume resume = new Resume();
        resume.setUserId(userId);
        updateResumeFields(resume, resumeData);
        resume.setUpdateTime(new Date());

        String sql = "INSERT INTO resume (user_id, name, phone, email, job_status, job_title, " +
                "salary_expectation, education, profession, work, project, award, update_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        jdbcTemplate.update(sql,
                resume.getUserId(),
                resume.getName(),
                resume.getPhone(),
                resume.getEmail(),
                resume.getJobStatus(),
                resume.getJobTitle(),
                resume.getSalaryExpectation(),
                resume.getEducation(),
                resume.getProfession(),
                resume.getWork(),
                resume.getProject(),
                resume.getAward(),
                resume.getUpdateTime()
        );

        return resume;
    }

    @Override
    public Resume getLatestResume(String userId) {
        String sql = "SELECT * FROM resume WHERE user_id = ? ORDER BY update_time DESC LIMIT 1";
        try {
            return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                Resume resume = new Resume();
                resume.setId(rs.getLong("id"));
                resume.setUserId(rs.getString("user_id"));
                resume.setName(rs.getString("name"));
                resume.setPhone(rs.getString("phone"));
                resume.setEmail(rs.getString("email"));
                resume.setJobStatus(rs.getString("job_status"));
                resume.setJobTitle(rs.getString("job_title"));
                resume.setSalaryExpectation(rs.getString("salary_expectation"));
                resume.setEducation(rs.getString("education"));
                resume.setProfession(rs.getString("profession"));
                resume.setWork(rs.getString("work"));
                resume.setProject(rs.getString("project"));
                resume.setAward(rs.getString("award"));
                resume.setUpdateTime(rs.getTimestamp("update_time"));
                return resume;
            }, userId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    @Transactional
    public Resume updateResume(String userId, Map<String, Object> resumeData) {
        Resume resume = getLatestResume(userId);
        if (resume == null) {
            return saveResume(userId, resumeData);
        }

        updateResumeFields(resume, resumeData);
        resume.setUpdateTime(new Date());

        String sql = "UPDATE resume SET name = ?, phone = ?, email = ?, job_status = ?, " +
                "job_title = ?, salary_expectation = ?, education = ?, profession = ?, " +
                "work = ?, project = ?, award = ?, update_time = ? WHERE id = ?";

        jdbcTemplate.update(sql,
                resume.getName(),
                resume.getPhone(),
                resume.getEmail(),
                resume.getJobStatus(),
                resume.getJobTitle(),
                resume.getSalaryExpectation(),
                resume.getEducation(),
                resume.getProfession(),
                resume.getWork(),
                resume.getProject(),
                resume.getAward(),
                resume.getUpdateTime(),
                resume.getId()
        );

        return resume;
    }

    private void updateResumeFields(Resume resume, Map<String, Object> data) {
        try {
            resume.setName((String) data.get("name"));
            resume.setPhone((String) data.get("phone"));
            resume.setEmail((String) data.get("email"));
            resume.setJobStatus((String) data.get("jobStatus"));
            resume.setJobTitle((String) data.get("jobTitle"));
            resume.setSalaryExpectation((String) data.get("salaryExpectation"));
            
            // 将复杂对象转换为JSON字符串存储
            if (data.get("education") != null) {
                resume.setEducation(objectMapper.writeValueAsString(data.get("education")));
            }
            if (data.get("profession") != null) {
                resume.setProfession(objectMapper.writeValueAsString(data.get("profession")));
            }
            if (data.get("work") != null) {
                resume.setWork(objectMapper.writeValueAsString(data.get("work")));
            }
            if (data.get("project") != null) {
                resume.setProject(objectMapper.writeValueAsString(data.get("project")));
            }
            if (data.get("award") != null) {
                resume.setAward(objectMapper.writeValueAsString(data.get("award")));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to update resume fields", e);
        }
    }
} 