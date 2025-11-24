package com.yychat.control;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import com.yychat.model.Message;

public class DBUtil {
	 public static String db_url = "jdbc:mysql://127.0.0.1:3306/yychat2022x?useUnicode=true&characterEncoding=utf-8";
	 public static String db_username = "root";
	 public static String db_password = ""; 
	 public static Connection conn=getConnection();
	    // 获取数据库连接
	 public static Connection getConnection() {
		 Connection conn = null;
	     try {
	    	 Class.forName("com.mysql.jdbc.Driver");
	         conn = DriverManager.getConnection(db_url, db_username, db_password);
	        } catch (ClassNotFoundException | SQLException e) {
	            e.printStackTrace();
	        }
	      return conn;
	 }
	 
	 public static void saveMessage(Message mess) {
		String message_insertInto_str="insert into message(sender,receiver,content,sendtime)values(?,?,?,?)";
		PreparedStatement psmt;
		try {
			psmt=conn.prepareStatement(message_insertInto_str);
			psmt.setString(1, mess.getSender());
			psmt.setString(2, mess.getReceiver());
			psmt.setString(3, mess.getContent());
			Date sendTime=mess.getSendTime();
			psmt.setTimestamp(4, new java.sql.Timestamp(sendTime.getTime()));
			psmt.execute();
		}catch(SQLException e) {
			e.printStackTrace();
		}
	}
	 
	 public static boolean seekUser(String userName) {
		 boolean seekSuccess=false;
		 String user_query_str = "SELECT * FROM user WHERE username = ? ";
		 PreparedStatement psmt;
		 try {
			 psmt=conn.prepareStatement(user_query_str);
			 psmt.setString(1,userName);
			 ResultSet rs=psmt.executeQuery();
			 seekSuccess=rs.next();
		 }catch(SQLException e) {
			 e.printStackTrace();
		 }
		return seekSuccess;
	 }
	 
	 public static int insertIntoUser(String userName,String password) {
		 int count=0;
		 String user_insert_into_str="insert into user(username,password) values(?,?)";
		 PreparedStatement psmt;
		 try {
			 psmt=conn.prepareStatement(user_insert_into_str);
			 psmt.setString(1, userName);
			 psmt.setString(2, password);
			 count=psmt.executeUpdate();
		 }catch(SQLException e) {
			 e.printStackTrace();
		 }
		 return count;
	 }

	    // 用户登录验证方法
	 public static boolean loginValidate(String userName, String password) {
		 boolean loginSuccess = false;
	     String user_query_str = "SELECT * FROM user WHERE username = ? AND password = ?";
	        
	     try (Connection conn = getConnection(); // 推荐：每次获取新连接
	          PreparedStatement psmt = conn.prepareStatement(user_query_str)) {
	            
	          psmt.setString(1, userName);
	          psmt.setString(2, password);
	            
	          ResultSet rs = psmt.executeQuery();
	          loginSuccess = rs.next(); // 有记录即验证成功
	            
	        } catch (SQLException e) {
	            e.printStackTrace();
	        }
	     return loginSuccess;
	 }
	 public static String seekAllFriend(String userName,int FriendType) {
		String allFriend="";
		String userrelation_query_str = 
			    "select slaveuser from userrelation where masteruser = ? and relationtype = ?";
		
		PreparedStatement psmt;
		try {
			psmt=conn.prepareStatement(userrelation_query_str);
			psmt.setString(1, userName);
			psmt.setInt(2, FriendType);
			ResultSet rs=psmt.executeQuery();
			while(rs.next()) {
				allFriend=allFriend+" "+rs.getString(1);
			}
			System.out.println(userName+" 全部好友"+allFriend);
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return allFriend;
	 }
	
	 
	 public static boolean seekFriend(String sender,String newFriend,int friendType) {
		boolean seekSuccess=false;
		String userrelationship_query_str="select * from userrelation where masteruser=? and slaveuser=? and relationtype=?";
		PreparedStatement psmt;
		try {
			psmt=conn.prepareStatement(userrelationship_query_str);
			psmt.setString(1, sender);
			psmt.setString(2, newFriend);
			psmt.setInt(3, friendType);
			ResultSet rs=psmt.executeQuery();
			seekSuccess=rs.next();
		}catch(SQLException e) {
			e.printStackTrace();
		}
		return seekSuccess;
	}
	 
	 //插入好友
	 public static int insertIntoFriend(String sender,String newFriend,int friendType) {
		 int count=0;
		 String userrelationship_insertInto_str="insert into userrelation(masteruser,slaveuser,relationtype) values(?,?,?)";
		 try {
			 PreparedStatement psmt=conn.prepareStatement(userrelationship_insertInto_str);
			 psmt.setString(1, sender);
			 psmt.setString(2, newFriend);
			 psmt.setInt(3, friendType);
			 count=psmt.executeUpdate();
		 }catch(SQLException e) {
			 e.printStackTrace();
		 }
		 return count;
	}
}
