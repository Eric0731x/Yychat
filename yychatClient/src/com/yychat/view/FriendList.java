package com.yychat.view;
import javax.swing.*;
import com.yychat.model.*;
import java.util.HashMap;
import java.awt.*;
import java.awt.event.*;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.MessageType;
import java.io.ObjectOutputStream;
import java.io.IOException;

public class FriendList extends JFrame implements ActionListener,MouseListener,WindowListener{
	public static HashMap<String, FriendChat> hmFriendChat=new HashMap<String, FriendChat>();
	//定义卡片1（好友面板）
	JPanel friendPanel;
	JButton myFriendButton1;
	JButton myStrangerButton1;
	JButton blackListButton1;
	JScrollPane friendListScrollPane;//好友列表滚动条面板
	JPanel friendListPanel;//好友列表面板
	final int MYFRIENDCOUNT=50;
	JLabel friendLabel[]=new JLabel[MYFRIENDCOUNT];
	
	//定义卡片2（陌生人面板）
	JPanel strangerPanel;
	JButton myFriendButton2;
	JButton myStrangerButton2;
	JButton blackListButton2;
	JScrollPane strangerListScrollPane;//陌生人列表滚动条面板
	JPanel strangerListPanel;//陌生人列表面板
	final int STRANGERCOUNT=20;//20个陌生人
	JLabel strangerLabel[]=new JLabel[STRANGERCOUNT];

	CardLayout  cl;
	
	String name;
	
	JPanel addFriendJPanel;
	JButton addFriendButton;
	
	public FriendList(String name,String allFriend) {
	
		this.name=name;
		//创建卡片1
		friendPanel=new JPanel(new BorderLayout());//设置边界布局模式
		
		//创建添加好友面板和按钮并注册监听器
		addFriendJPanel=new JPanel(new GridLayout(2,1));
		addFriendButton=new JButton("添加好友");
		addFriendButton.addActionListener(this);
	
		
		myFriendButton1=new JButton("我的好友");
		addFriendJPanel.add(addFriendButton);
		addFriendJPanel.add(myFriendButton1);
		friendPanel.add(addFriendJPanel,"North");
	
		friendListPanel=new JPanel();
		showAllFriend(allFriend);
		
		
		friendListScrollPane=new JScrollPane(friendListPanel);
		friendPanel.add(friendListScrollPane,"Center");
	
		myStrangerButton1=new JButton("陌生人");
		myStrangerButton1.addActionListener(this);
	
		blackListButton1=new JButton("黑名单");
		JPanel stranger_BlackPanel=new JPanel(new GridLayout(2,1));
		stranger_BlackPanel.add(myStrangerButton1);
		stranger_BlackPanel.add(blackListButton1);
		friendPanel.add(stranger_BlackPanel,"South");
	
		//创建卡片2
		strangerPanel=new JPanel(new BorderLayout());
		myFriendButton2=new JButton("我的好友");
	
		myFriendButton2.addActionListener(this);
		myStrangerButton2=new JButton("陌生人");
		JPanel friend_BlackPanel = new JPanel(new GridLayout(2,1));// 2行1列
		friend_BlackPanel.add(myFriendButton2); // 先加"我的好友"按钮（用于切换回卡片1）
		friend_BlackPanel.add(myStrangerButton2); // 后加"陌生人"按钮
		strangerPanel.add(friend_BlackPanel, "North");
	
		//创建中间的陌生人列表滚动条面板
		strangerListPanel=new JPanel(new GridLayout(STRANGERCOUNT,1));
		for(int i=0;i<strangerLabel.length;i++) {
			strangerLabel[i]=new JLabel(i+"号陌生人",new ImageIcon("images/tortoise.gif"),JLabel.LEFT);
			strangerListPanel.add(strangerLabel[i]);
		}
		strangerListScrollPane=new JScrollPane(strangerListPanel);
		strangerPanel.add(strangerListScrollPane,"Center");
	
	
		blackListButton2=new JButton("黑名单");
		strangerPanel.add(blackListButton2,"South");
	
		//创建卡片布局
		cl = new CardLayout(); // 直接赋值给成员变量，不加类型声明！
		this.setLayout(cl);
		this.add(friendPanel,"card1");
		this.add(strangerPanel,"card2");
		cl.show(this.getContentPane(), "card1"); 
		//cl.show(this.getContentPane(), "card1");//展示card1
		//cl.show(this.getContentPane(), "card2");//展示card2
	
		this.setIconImage(new ImageIcon("images/duck2.gif").getImage());
	
		this.setTitle(name+"的好友列表");
		
		this.addWindowListener(this);
		//this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setBounds(800,600,350,250);
		this.setVisible(true);
	}
	public static void main(String[] args) {
		//FriendList  f1=new FriendList();
	}
	
	public void showAllFriend(String allFriend) {
		
		String[] myFriend=allFriend.split(" ");
		friendListPanel.removeAll();
		friendListPanel.setLayout(new GridLayout(myFriend.length-1,1));
		for(int i=1;i<myFriend.length;i++) {
			String imageStr="images/"+i%6+".jpg";
			ImageIcon imageIcon=new ImageIcon(imageStr);
			friendLabel[i]=new JLabel(myFriend[i]+"",imageIcon,JLabel.LEFT);
			friendLabel[i].addMouseListener(this);
			friendListPanel.add(friendLabel[i]);
		}
		friendListPanel.revalidate();
	}

	public void activeOnlineFriendIcon(Message mess){
		String onlineFriend=mess.getContent();//拿到在线好友名字的字符串
		String[] onlineFriendName=onlineFriend.split(" ");//生成在线好友名字的数组
		for(int i=1;i<onlineFriendName.length;i++) {
			//this.friendLabel[Integer.valueOf(onlineFriendName[i])].setEnabled(true);
		}
	}
	
	
	public void actionPerformed(ActionEvent arg0) {
		if(arg0.getSource()==addFriendButton) {
			String newFriend=JOptionPane.showInputDialog("请输入新好友的名字");
			System.out.println("newFriend:"+newFriend);
			if(newFriend!=null) {
				Message mess=new Message();
				mess.setSender(name);
				mess.setReceiver("Server");
				mess.setContent(newFriend);
				mess.setMessageType(MessageType.ADD_NEW_FRIEND);
				try {
					ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
					oos.writeObject(mess);
				}catch(IOException e) {
					e.printStackTrace();
				}
			}
		}
		if(arg0.getSource()==myFriendButton2)
			cl.show(this.getContentPane(), "card1");
		if(arg0.getSource()==myStrangerButton1)
			cl.show(this.getContentPane(),"card2");
	}


	public void mouseClicked(MouseEvent arg0) {
		if(arg0.getClickCount()==2) {
			JLabel jl=(JLabel)arg0.getSource();
			String toName=jl.getText();
			//new FriendChat(name,toName);
			FriendChat fc=new FriendChat(name, toName);
			hmFriendChat.put(name+"to"+toName,fc);
		}
	}

	public void mouseEntered(MouseEvent arg0) {
		JLabel jl=(JLabel)arg0.getSource();
		jl.setForeground(Color.red);
	}

	public void mouseExited(MouseEvent arg0) {
		JLabel jl=(JLabel)arg0.getSource();
		jl.setForeground(Color.blue);
	}

	public void mousePressed(MouseEvent arg0) {}
	public void mouseReleased(MouseEvent arg0) {}
	public void activeNewOnlineFriendIcon(String newOnlineFriend) {
		//this.friendLabel[Integer.valueOf(newOnlineFriend)].setEnabled(true);
	}
	public void windowClosing(WindowEvent arg0){
   	 System.out.println(name+" 准备关闭客户端...");
   	 Message mess=new Message();
   	 mess.setSender(name);
   	 mess.setReceiver("Server");
   	 mess.setMessageType(MessageType.USER_EXIT_SERVER_THREAD_CLOSE);
   	 ObjectOutputStream oos;
   	 try{
   		 oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
   		 oos.writeObject(mess);
   	 }catch(IOException e){
   		 e.printStackTrace();
   	 }
   	 System.exit(0);
    }
    public void windowActivated(WindowEvent arg0){}
    public void windowClosed(WindowEvent arg0){}
    public void windowDeactivated(WindowEvent arg0){}
    public void windowDeiconified(WindowEvent arg0){}
    public void windowIconified(WindowEvent arg0){}
    public void windowOpened(WindowEvent arg0){}
}






