package com.example.courseservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/course")
public class CourseController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostMapping("/add")
    public String add(@RequestBody Course c) {
        jdbcTemplate.update("INSERT INTO course(course_no,name,teacher,credit,hours) VALUES (?,?,?,?,?)",
                c.getCourseNo(),c.getName(),c.getTeacher(),c.getCredit(),c.getHours());
        return "课程添加成功";
    }

    @DeleteMapping("/{courseNo}")
    public String delete(@PathVariable String courseNo) {
        jdbcTemplate.update("DELETE FROM course WHERE course_no=?",courseNo);
        return "删除成功";
    }

    @PutMapping("/update")
    public String update(@RequestBody Course c) {
        jdbcTemplate.update("UPDATE course SET name=?,teacher=?,credit=?,hours=? WHERE course_no=?",
                c.getName(),c.getTeacher(),c.getCredit(),c.getHours(),c.getCourseNo());
        return "修改成功";
    }

    @GetMapping("/{courseNo}")
    public Course getByNo(@PathVariable String courseNo) {
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM course WHERE course_no=?", new CourseRowMapper(), courseNo);
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping("/list")
    public List<Course> list() {
        return jdbcTemplate.query("SELECT * FROM course", new CourseRowMapper());
    }

    @GetMapping("/search/{name}")
    public List<Course> search(@PathVariable String name) {
        return jdbcTemplate.query("SELECT * FROM course WHERE name LIKE ?", new CourseRowMapper(), "%" + name + "%");
    }

    static class CourseRowMapper implements RowMapper<Course> {
        @Override
        public Course mapRow(ResultSet rs, int rowNum) throws SQLException {
            Course c = new Course();
            c.setId(rs.getLong("id"));
            c.setCourseNo(rs.getString("course_no"));
            c.setName(rs.getString("name"));
            c.setTeacher(rs.getString("teacher"));
            c.setCredit(rs.getInt("credit"));
            c.setHours(rs.getInt("hours"));
            return c;
        }
    }
}