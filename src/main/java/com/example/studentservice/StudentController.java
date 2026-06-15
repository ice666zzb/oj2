package com.example.studentservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/add")
    public String add(@RequestBody Student s) {
        jdbcTemplate.update("INSERT INTO student(student_no,name,clazz,enroll_year) VALUES (?,?,?,?)",
                s.getStudentNo(),s.getName(),s.getClazz(),s.getEnrollYear());
        return "学生添加成功";
    }

    @DeleteMapping("/{studentNo}")
    public String delete(@PathVariable String studentNo) {
        jdbcTemplate.update("DELETE FROM student WHERE student_no=?",studentNo);
        return "删除成功";
    }

    @PutMapping("/update")
    public String update(@RequestBody Student s) {
        jdbcTemplate.update("UPDATE student SET name=?,clazz=?,enroll_year=? WHERE student_no=?",
                s.getName(),s.getClazz(),s.getEnrollYear(),s.getStudentNo());
        return "修改成功";
    }

    @GetMapping("/{studentNo}")
    public Student getByNo(@PathVariable String studentNo) {
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM student WHERE student_no=?", new StudentRowMapper(), studentNo);
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping("/name/{name}")
    public List<Student> getByName(@PathVariable String name) {
        return jdbcTemplate.query("SELECT * FROM student WHERE name LIKE ?", new StudentRowMapper(), "%" + name + "%");
    }

    @GetMapping("/clazz/{clazz}")
    public List<Student> getByClazz(@PathVariable String clazz) {
        return jdbcTemplate.query("SELECT * FROM student WHERE clazz=?", new StudentRowMapper(), clazz);
    }

    static class StudentRowMapper implements RowMapper<Student> {
        @Override
        public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
            Student s = new Student();
            s.setId(rs.getLong("id"));
            s.setStudentNo(rs.getString("student_no"));
            s.setName(rs.getString("name"));
            s.setClazz(rs.getString("clazz"));
            s.setEnrollYear(rs.getInt("enroll_year"));
            return s;
        }
    }
}