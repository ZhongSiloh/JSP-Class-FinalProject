package com.bean;
import java.sql.*;

public class ConnDB {
	public static Connection conn;
    public static Statement stmt;
    public static PreparedStatement pstmt;
    public static ResultSet rs;
	private static String url="jdbc:mysql://localhost:3306/school?useUnicode=true&characterEncoding=UTF-8";
	private static String name="root";
	private static String password="1234";

	public static Connection getConnection() throws ClassNotFoundException {
		Class.forName("com.mysql.jdbc.Driver");
		try {
			conn=DriverManager.getConnection(url, name, password);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return conn;
	}


	//2.1查询
	public ResultSet doquery(String sql) throws ClassNotFoundException {
		conn=ConnDB.getConnection();
		try {
			stmt=conn.createStatement();
			rs=stmt.executeQuery(sql);
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return rs;
		
	}
	//2.2更新
	public int doUpdate(String sql) throws ClassNotFoundException {
		int irs=0;
		conn=ConnDB.getConnection();
		try {
			stmt=conn.createStatement();
			irs=stmt.executeUpdate(sql);
				
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return irs;
	}

	// 2.3 条件查询
    public ResultSet doPreparedQuery(String sql, Object... params) throws ClassNotFoundException {
        conn = ConnDB.getConnection();
        try {
            pstmt = conn.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
            	pstmt.setObject(i + 1, params[i]);
            }
            rs = pstmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rs;
    }

    // 2.4条件更新
    public static int doPreparedUpdate(String sql, Object... params) throws ClassNotFoundException {
        int irs = 0;
        conn = ConnDB.getConnection();
        try {
        	pstmt = conn.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
            	pstmt.setObject(i + 1, params[i]);
            }
            irs = pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return irs;
    }

    //登录查询，有用户返回1，否则为0
    public int login(User user) throws ClassNotFoundException, SQLException {
        String sql = "SELECT * FROM suser WHERE name=? AND password=?";
        conn = getConnection(); 
        pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, user.getName());
        pstmt.setString(2, user.getPassword());
        rs = pstmt.executeQuery();
        if (rs.next()) {
            return 1;
        } else {
            return 0;
        }
    }

    //注册
    public int register(User user) throws ClassNotFoundException, SQLException {
        // 1.校验用户名name是否重复
        String checkSql = "SELECT * FROM suser WHERE name=?";
        conn = getConnection();
        pstmt = conn.prepareStatement(checkSql);
        pstmt.setString(1, user.getName());
        rs = pstmt.executeQuery();
        if (rs.next()) {
            // 用户名已存在
            return 0;
        }

        // 2.插入新用户，id自增
        String insertSql = "insert into suser(name, nicename, password) VALUES (?,?,?)";
        pstmt = conn.prepareStatement(insertSql);
        pstmt.setString(1, user.getName());
        pstmt.setString(2, user.getNicename());
        pstmt.setString(3, user.getPassword());

        int count = pstmt.executeUpdate();
        if (count > 0) {
            return 1;
        } else {
            return 0;
        }
    }
    //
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
