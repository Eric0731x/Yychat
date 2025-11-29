package com.yychat.view;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import javax.swing.*;

public class ClientLogin extends JFrame implements ActionListener{
    public static java.util.HashMap<String,FriendList> hmFriendList = new java.util.HashMap<>();
	JLabel jl;//定义标签组件
	JButton jb1,jb2,jb3;
	JPanel jp;
	//定义登陆界面中间部分的组件
	JLabel jl1,jl2,jl3,jl4;
	JTextField jtf;
	JPasswordField jpf;
	JButton jb4;
	JCheckBox jc1,jc2;
	JPanel jp1,jp2,jp3;
	JTabbedPane jtp;
	public ClientLogin(){
		//jl = new JLabel("JAVA教学聊天室");文本标签
		jl=new JLabel(new ImageIcon("images/head.gif"));//图片标签
		this.add(jl,"North");//标签组件添加到窗体北部
		//创建登陆界面中间部分的组件
		jl1 = new JLabel("YY号码:",JLabel.CENTER);
		jl2 = new JLabel("YY密码:",JLabel.CENTER);
		jl3 = new JLabel("忘记密码:",JLabel.CENTER);
		jl3.setForeground(Color.blue);
		jl4 = new JLabel("申请密码保护",JLabel.CENTER);
		jb4 = new JButton(new ImageIcon("images/clear.gif"));
		jtf = new JTextField();
		jpf = new JPasswordField();
		jc1 = new JCheckBox("隐身登录");
		jc2 = new JCheckBox("记住密码");
		jp1 = new JPanel(new GridLayout(3,3));//设置网罗布局模式
		jp1.add(jl1);jp1.add(jtf);jp1.add(jb4);
		jp1.add(jl2);jp1.add(jpf);jp1.add(jl3);
		jp1.add(jc1);jp1.add(jc2);jp1.add(jl4);
		
		jtp = new JTabbedPane();//创建选项面板
		jtp.add(jp1,"YY号码");// 选项卡中添加3个JPanel面板
		jp2 = new JPanel();
		jp3 = new JPanel();
		jtp.add(jp2,"手机号码");
		jtp.add(jp3,"电子邮箱");
		this.add(jtp,"Center");//选项卡面板添加到窗体中
		jb1=new JButton(new ImageIcon("images/login.gif"));//图片按钮
		
		jb2=new JButton(new ImageIcon("images/register.gif"));
    jb2.addActionListener(e->actionPerformed(e));
		jb3=new JButton(new ImageIcon("images/cancel.jpg"));
    jb1.addActionListener(e->actionPerformed(e));
		jp=new JPanel();//创建面板对象
		jp.add(jb1);//在JPanel面板中添加按钮
		jp.add(jb2);//默认FlowLayout流式布局
		jp.add(jb3);
		this.add(jp,"South");//JPanel组件添加到窗体南部
		
		Image im = new ImageIcon("images/duck2.gif").getImage();//创建Image对象
		this.setIconImage(im);
		//this.setBounds(800,600,350,250);//设置窗体边界（位置和大小）
		this.setLocationRelativeTo(null);//设置相对位置为null
		this.setSize(350,250);//窗体大小
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);//点击窗体的关闭按钮，退出窗体
		this.setTitle("YY聊天");//设置窗体标题
		this.setVisible(true);//窗体可视
	}
	
	
    public static void main(String[] args){ 
        new ClientLogin();//创建窗体对象
		// TODO Auto-generated method stub

	}
    @Override
    public void actionPerformed(ActionEvent arg0){
		String name = jtf.getText();
		String password = new String(jpf.getPassword());
		User user = new User();
		user.setUserName(name);
		user.setPassword(password);
		if(arg0.getSource()==jb2){
			user.setUserType(UserType.USER_REGISTER);
			new YychatClientConnection();
			if(YychatClientConnection.registerUser(user)){
				JOptionPane.showMessageDialog(this,name+"用户，注册成功了");
			}else{
				JOptionPane.showMessageDialog(this,name+"用户名重复，请重试");
			}
		}
		if(arg0.getSource()==jb1){
			user.setUserType(UserType.USER_LOGIN_VALIDATE);
			//String name = jtf.getText();
			//String password = new String(jpf.getPassword());
			//User user = new User();
			//user.setUserName(name);
			//user.setPassword(password);
			Message mess = new YychatClientConnection().loginValidate1(user);
			if(mess.getMessageType().equals(MessageType.LOGIN_VALIDATE_SUCCESS)){
				String allFriend = mess.getContent();
				FriendList fl = new FriendList(name,allFriend);
				hmFriendList.put(name, fl);
				this.dispose();
			}else{
				JOptionPane.showMessageDialog(this, "密码错误，请重新登录");
			}
			/*if(new YychatClientConnection().loginValidate(user)){
				hmFriendList.put(name,new FriendList(name));
				System.out.println("客户端登陆成功！");
				Message mess = new Message();
				mess.setSender(name);
				mess.setMessageType(MessageType.REQUEST_ONLINE_FRIEND);
				sendMessage(YychatClientConnection.s,mess);
				try{
					oos = new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
					oos.writeObject(mess);
				}catch(IOException e){
					System.err.println(e.getMessage());
				}
				mess.setMessageType(MessageType.NEW_ONLINE_TO_ALL_FRIEND);
				sendMessage(YychatClientConnection.s,mess);
				this.dispose(); 
			}else{
				JOptionPane.showMessageDialog(this,"密码错误，请重新登录!");
			}
			*/
		}
		
	}
	public void sendMessage(Socket s,Message mess){
		ObjectOutputStream oos;
		try{
			oos = new ObjectOutputStream(s.getOutputStream());
			oos.writeObject(mess);
		}catch(IOException e){
			System.err.println(e.getMessage());
		}
	}
}
