package com.bean;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    public static Connection conn = null;
    public static PreparedStatement pstmt = null;
    public static ResultSet rs = null;

    public int addStudent(Student student) throws ClassNotFoundException, SQLException {
        String sql = "insert into student (student_id, name, gender) values (?, ?, ?)";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            statement.setString(1, student.getStudentId());
            statement.setString(2, student.getName());
            statement.setString(3, student.getGender());
            int i = statement.executeUpdate();
            return i > 0 ? 1 : 0;
        }
    }

    public int deleteStudent(String id) throws ClassNotFoundException, SQLException {
        String sql = "delete from student where id=?";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            int i = statement.executeUpdate();
            return i > 0 ? 1 : 0;
        }
    }

    public int updateStudent(Student student) throws ClassNotFoundException, SQLException {
        String sql = "update student set student_id=?, name=?, gender=? where id=?";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            statement.setString(1, student.getStudentId());
            statement.setString(2, student.getName());
            statement.setString(3, student.getGender());
            statement.setString(4, student.getId());
            int i = statement.executeUpdate();
            return i > 0 ? 1 : 0;
        }
    }

    public List<Student> selectStudents(String name) throws ClassNotFoundException, SQLException {
        List<Student> students = new ArrayList<>();
        boolean hasName = name != null && !name.isEmpty();
        String sql = "select * from student" + (hasName ? " where name like ?" : "") + " order by id";
        try (Connection connection = conn = ConnDB.getConnection();
             PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
            if (hasName) {
                statement.setString(1, "%" + name + "%");
            }
            try (ResultSet result = rs = statement.executeQuery()) {
                while (result.next()) {
                    Student student = new Student();
                    student.setId(result.getString("id"));
                    student.setStudentId(result.getString("student_id"));
                    student.setName(result.getString("name"));
                    student.setGender(result.getString("gender"));
                    students.add(student);
                }
            }
        }
        return students;
    }
}
