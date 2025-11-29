package com.yychat.control;
import com.yychat.model.*;
import java.io.*;
import java.net.*;
import java.util.HashMap;

public class YychatServer {
    public static java.util.HashMap<String,Socket> hmSocket = new java.util.HashMap<>();
	ServerSocket ss; 
	Socket s;
	public YychatServer() {
		try {
			ss=new ServerSocket(3456);
		
			System.out.println("服务器启动成功，正在监听3456端口...");
			while(true) {
				s=ss.accept();//等待客户端连接
				
				ObjectInputStream ois=new ObjectInputStream(s.getInputStream());
				User user=(User)ois.readObject();//接收user对象
				String userName=user.getUserName();
				String password=user.getPassword();
				System.out.println(userName+"连接成功"+s);
				System.out.println("服务器接收到客户端登陆信息userName："+userName+"password:"+password);
		
	/*
				//使用数据库实现用户界面登录验证
				//Class.forName("com.mysql.jdbc.Driver");
				
				//生成数据库的连接对象
				String db_url = "jdbc:mysql://127.0.0.1:3306/yychat2022x?useUnicode=true&characterEncoding=utf-8";
                String db_username = "root";
                String db_password = ""; // 根据你的 MySQL 设置调整

                Connection conn;
                boolean loginSuccess = false;//增加登录验证变量

                try {
                    conn = DriverManager.getConnection(db_url, db_username, db_password);
                    String user_query_str = "SELECT * FROM user WHERE username = ? AND password = ?";
                    PreparedStatement psmt = conn.prepareStatement(user_query_str);
                    psmt.setString(1, userName);
                    psmt.setString(2, password);
                    ResultSet rs = psmt.executeQuery();
                    loginSuccess = rs.next(); // 如果有记录，说明验证成功
					} catch (SQLException e) {
						System.err.println(e.getMessage());
					} 
	*/
				//boolean loginSuccess=DBUtil.loginValidate(userName,password);
				//创建对象输出流对象
				ObjectOutputStream oos=new ObjectOutputStream(s.getOutputStream());
				Message mess=new Message();//创建Message对象
				
				if(user.getUserType().equals(UserType.USER_REGISTER)) {
					//调用seek（）方法，在user表中查询是否有同名用户
					if(DBUtil.seekUser(userName)) {
						mess.setMessageType(MessageType.USER_REGISTER_FAILURE);
					}else {
						DBUtil.insertIntoUser(userName,password);
						mess.setMessageType(MessageType.USER_REGISTER_SUCCESS);
					}
					oos.writeObject(mess);
					s.close();
				}
				if(user.getUserType().equals(UserType.USER_LOGIN_VALIDATE)) {
					//调用loginValidate()完成数据库的用户登录验证
					boolean loginSuccess=DBUtil.loginValidate(userName, password);
				
					if(loginSuccess) {
						System.out.println("密码验证通过！");
						String allFriend=DBUtil.seekAllFriend(userName,1);
						mess.setContent(allFriend);
						
						mess.setMessageType(MessageType.LOGIN_VALIDATE_SUCCESS);//登陆验证成功
						oos.writeObject(mess);//发送mess对象到客户端
						
						hmSocket.put(userName,s);
						//由于可能有多个客户同时向服务器发送信息，需要为每个用户创建一个接收进程
						new ServerReceiverThread(s).start();//启动线程
						System.out.println("启动线程成功！");
					}
					else {
						System.out.println("密码验证失败");
						mess.setMessageType(MessageType.LOGIN_VALIDATE_FAILURE);//登陆失败
						oos.writeObject(mess);//发送mess对象到客户端
						s.close();
					}
				}
				//ObjectOutputStream oos=new ObjectOutputStream(s.getOutputStream());
				
			}
			
		}
		catch(IOException e) {
			System.err.println(e.getMessage());
		}
		catch(ClassNotFoundException e) {
			System.err.println(e.getMessage());
		}
	}
}
