package com.bean;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    public static Connection conn = null;
    public static PreparedStatement pstmt = null;
    public static ResultSet rs = null;

    public int addStudent(Student student) throws ClassNotFoundException, SQLException {
        synchronized (StudentDao.class) {
            String sql = "insert into student (studentId, name, gender) values (?, ?, ?)";
            try (Connection connection = conn = ConnDB.getConnection();
                 PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, student.getStudentId());
                pstmt.setString(2, student.getName());
                pstmt.setString(3, student.getGender());
                int i = pstmt.executeUpdate();
                return i > 0 ? 1 : 0;
            } finally {
                conn = null;
                pstmt = null;
            }
        }
    }

    public int deleteStudent(String id) throws ClassNotFoundException, SQLException {
        synchronized (StudentDao.class) {
            String sql = "delete from student where id=?";
            try (Connection connection = conn = ConnDB.getConnection();
                 PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, id);
                int i = pstmt.executeUpdate();
                return i > 0 ? 1 : 0;
            } finally {
                conn = null;
                pstmt = null;
            }
        }
    }

    public int updateStudent(Student student) throws ClassNotFoundException, SQLException {
        synchronized (StudentDao.class) {
            String sql = "update student set studentId=?, name=?, gender=? where id=?";
            try (Connection connection = conn = ConnDB.getConnection();
                 PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
                pstmt.setString(1, student.getStudentId());
                pstmt.setString(2, student.getName());
                pstmt.setString(3, student.getGender());
                pstmt.setString(4, student.getId());
                int i = pstmt.executeUpdate();
                return i > 0 ? 1 : 0;
            } finally {
                conn = null;
                pstmt = null;
            }
        }
    }

    public List<Student> selectStudents(String name) throws ClassNotFoundException, SQLException {
        synchronized (StudentDao.class) {
            List<Student> students = new ArrayList<>();
            boolean hasName = name != null && !name.isEmpty();
            String sql = "select * from student" + (hasName ? " where name like ?" : "") + " order by id";
            try (Connection connection = conn = ConnDB.getConnection();
                 PreparedStatement statement = pstmt = connection.prepareStatement(sql)) {
                if (hasName) {
                    pstmt.setString(1, "%" + name + "%");
                }
                try (ResultSet result = rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Student student = new Student();
                        student.setId(rs.getString("id"));
                        student.setStudentId(rs.getString("studentId"));
                        student.setName(rs.getString("name"));
                        student.setGender(rs.getString("gender"));
                        students.add(student);
                    }
                }
            } finally {
                rs = null;
                pstmt = null;
                conn = null;
            }
            return students;
        }
    }
}
