package com.example.statisticsservice;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    private final RestTemplate restTemplate = new RestTemplate();
    private final String SCORE_URL = "http://localhost:8083/score/";
    private final String STUDENT_URL = "http://localhost:8081/student/";

    // 课程统计：平均分、最高、最低、标准差
    @GetMapping("/course/{courseNo}")
    public Map<String, Object> courseStat(@PathVariable String courseNo) {
        Score[] arr = restTemplate.getForObject(SCORE_URL + "list/course/" + courseNo, Score[].class);
        List<Score> list = arr == null ? new ArrayList<>() : Arrays.asList(arr);

        if (list.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("提示", "暂无该课程成绩");
            return empty;
        }

        List<Integer> scores = list.stream().map(Score::getScore).collect(Collectors.toList());
        double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
        int max = scores.stream().mapToInt(Integer::intValue).max().orElse(0);
        int min = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        double sum = 0;
        for (int s : scores) sum += Math.pow(s - avg, 2);
        double std = Math.sqrt(sum / scores.size());

        Map<String, Object> res = new HashMap<>();
        res.put("平均分", avg);
        res.put("最高分", max);
        res.put("最低分", min);
        res.put("标准差", std);
        return res;
    }

    // 学生统计：平均分、GPA
    @GetMapping("/student/{studentNo}")
    public Map<String, Object> studentStat(@PathVariable String studentNo) {
        Score[] arr = restTemplate.getForObject(SCORE_URL + "list/student/" + studentNo, Score[].class);
        List<Score> list = arr == null ? new ArrayList<>() : Arrays.asList(arr);

        if (list.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("提示", "暂无该学生成绩");
            return empty;
        }

        List<Integer> scores = list.stream().map(Score::getScore).collect(Collectors.toList());
        double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
        Map<String, Object> res = new HashMap<>();
        res.put("平均分", avg);
        res.put("GPA", avg / 10);
        return res;
    }

    // 课程成绩排名
    @GetMapping("/rank/course/{courseNo}")
    public List<Score> courseRank(@PathVariable String courseNo) {
        Score[] arr = restTemplate.getForObject(SCORE_URL + "list/course/" + courseNo, Score[].class);
        List<Score> list = arr == null ? new ArrayList<>() : Arrays.asList(arr);
        list.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));
        return list;
    }

    // 班级总分排名
    @GetMapping("/rank/class/{clazz}")
    public List<Map<String, Object>> classRank(@PathVariable String clazz) {
        Student[] stuArr = restTemplate.getForObject(STUDENT_URL + "clazz/" + clazz, Student[].class);
        List<Student> students = stuArr == null ? new ArrayList<>() : Arrays.asList(stuArr);
        if (students.isEmpty()) return new ArrayList<>();

        List<Map<String, Object>> res = new ArrayList<>();
        for (Student s : students) {
            Score[] scoreArr = restTemplate.getForObject(SCORE_URL + "list/student/" + s.getStudentNo(), Score[].class);
            List<Score> scores = scoreArr == null ? new ArrayList<>() : Arrays.asList(scoreArr);
            int total = scores.stream().mapToInt(Score::getScore).sum();
            Map<String, Object> map = new HashMap<>();
            map.put("学号", s.getStudentNo());
            map.put("姓名", s.getName());
            map.put("总分", total);
            res.add(map);
        }
        res.sort((a, b) -> Integer.compare((Integer) b.get("总分"), (Integer) a.get("总分")));
        return res;
    }

    static class Score {
        private Integer score;
        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }
    }

    static class Student {
        private String studentNo;
        private String name;
        public String getStudentNo() { return studentNo; }
        public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}