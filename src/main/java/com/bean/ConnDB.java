package com.bean;
import java.sql.*;

public class ConnDB {
	public static Connection conn;
    public static Statement stmt;
    public static PreparedStatement pstmt;
    public static ResultSet rs;
	private static String url="jdbc:mysql://localhost:3306/jsp_web?useUnicode=true&characterEncoding=UTF-8";
	private static String name="root";
	private static String password="1234";

	public static Connection getConnection() throws ClassNotFoundException, SQLException {
		Class.forName("com.mysql.cj.jdbc.Driver");
		return DriverManager.getConnection(url, name, password);
	}
    public void close() throws SQLException {
        if (rs != null) {
            rs.close();
        }
        if (stmt != null) {
            stmt.close();
        }
        if (pstmt != null) {
        	pstmt.close();
        }
        if (conn != null) {
            conn.close();
        }
		
    }

}
