package com.example.scoreservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/score")
public class ScoreController {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    private final RestTemplate restTemplate = new RestTemplate();
    private final String STUDENT_URL = "http://localhost:8081/student/";
    private final String COURSE_URL = "http://localhost:8082/course/";

    @PostMapping("/add")
    public String add(@RequestBody Score score) {
        Student stu = restTemplate.getForObject(STUDENT_URL + score.getStudentNo(), Student.class);
        if (stu == null) return "学生不存在";
        Course cour = restTemplate.getForObject(COURSE_URL + score.getCourseNo(), Course.class);
        if (cour == null) return "课程不存在";

        Integer cnt = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM score WHERE student_no=? AND course_no=?", Integer.class,
                score.getStudentNo(), score.getCourseNo());
        if (cnt > 0) return "成绩已存在，不可重复录入";

        jdbcTemplate.update("INSERT INTO score(student_no,course_no,score) VALUES (?,?,?)",
                score.getStudentNo(), score.getCourseNo(), score.getScore());
        return "成绩录入成功";
    }

    @PutMapping("/update")
    public String update(@RequestBody Score score) {
        jdbcTemplate.update("UPDATE score SET score=? WHERE student_no=? AND course_no=?",
                score.getScore(), score.getStudentNo(), score.getCourseNo());
        return "成绩修改成功";
    }

    @DeleteMapping("/{studentNo}/{courseNo}")
    public String delete(@PathVariable String studentNo, @PathVariable String courseNo) {
        jdbcTemplate.update("DELETE FROM score WHERE student_no=? AND course_no=?", studentNo, courseNo);
        return "成绩删除成功";
    }

    @GetMapping("/student/{studentNo}")
    public List<Score> getByStudent(@PathVariable String studentNo) {
        List<Score> list = jdbcTemplate.query("SELECT * FROM score WHERE student_no=?", new ScoreRowMapper(), studentNo);
        for (Score s : list) {
            Course c = restTemplate.getForObject(COURSE_URL + s.getCourseNo(), Course.class);
            if (c != null) s.setCourseName(c.getName());
        }
        return list;
    }

    @GetMapping("/course/{courseNo}")
    public List<Score> getByCourse(@PathVariable String courseNo) {
        List<Score> list = jdbcTemplate.query("SELECT * FROM score WHERE course_no=?", new ScoreRowMapper(), courseNo);
        for (Score s : list) {
            Student stu = restTemplate.getForObject(STUDENT_URL + s.getStudentNo(), Student.class);
            if (stu != null) s.setStudentName(stu.getName());
        }
        return list;
    }

    @GetMapping("/list/course/{courseNo}")
    public List<Score> listByCourse(@PathVariable String courseNo) {
        return jdbcTemplate.query("SELECT * FROM score WHERE course_no=?", new ScoreRowMapper(), courseNo);
    }

    @GetMapping("/list/student/{studentNo}")
    public List<Score> listByStudent(@PathVariable String studentNo) {
        return jdbcTemplate.query("SELECT * FROM score WHERE student_no=?", new ScoreRowMapper(), studentNo);
    }

    static class ScoreRowMapper implements RowMapper<Score> {
        @Override
        public Score mapRow(ResultSet rs, int rowNum) throws SQLException {
            Score s = new Score();
            s.setId(rs.getLong("id"));
            s.setStudentNo(rs.getString("student_no"));
            s.setCourseNo(rs.getString("course_no"));
            s.setScore(rs.getInt("score"));
            return s;
        }
    }

    static class Student { public String name; public String getName() { return name; } }
    static class Course { public String name; public String getName() { return name; } }
}