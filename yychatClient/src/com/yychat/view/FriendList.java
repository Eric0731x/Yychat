package com.yychat.view;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import javax.swing.*;

public class FriendList extends JFrame implements ActionListener,MouseListener{
	public static HashMap<String, FriendChat> hmFriendChat=new HashMap<>();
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
	JTextField searchField;
	String currentFilter="";
	JButton uploadAvatarButton;
	JButton fetchAvatarButton;
	JButton kimiButton;
	
	public FriendList(String name,String allFriend) {
	
		this.name=name;
		//创建卡片1
		friendPanel=new JPanel(new BorderLayout());//设置边界布局模式
		
		//创建添加好友面板和按钮并注册监听器
		addFriendJPanel=new JPanel(new GridLayout(7,1));
		addFriendButton=new JButton("添加好友");
		addFriendButton.addActionListener(e->actionPerformed(e));
		JButton deleteFriendButton=new JButton("删除好友");
		deleteFriendButton.addActionListener(e->actionPerformed(e));
		searchField=new JTextField();
		searchField.setToolTipText("搜索好友");
		searchField.addKeyListener(new KeyAdapter(){
			@Override
			public void keyReleased(KeyEvent e){
				currentFilter = searchField.getText().trim();
				showAllFriend(DBUtilString(allFriendCache));
			}
		});
	
		
		myFriendButton1=new JButton("我的好友");
		uploadAvatarButton=new JButton("上传头像");
		uploadAvatarButton.addActionListener(e->actionPerformed(e));
		fetchAvatarButton=new JButton("拉取头像");
		fetchAvatarButton.addActionListener(e->actionPerformed(e));
		addFriendJPanel.add(addFriendButton);
		addFriendJPanel.add(deleteFriendButton);
		addFriendJPanel.add(searchField);
		addFriendJPanel.add(uploadAvatarButton);
		addFriendJPanel.add(fetchAvatarButton);
		kimiButton=new JButton("Kimi机器人");
		kimiButton.addActionListener(e->actionPerformed(e));
		addFriendJPanel.add(kimiButton);
		addFriendJPanel.add(myFriendButton1);
		friendPanel.add(addFriendJPanel,"North");
	
		friendListPanel=new JPanel();
		this.allFriendCache = allFriend;
		showAllFriend(allFriend);
		
		
		friendListScrollPane=new JScrollPane(friendListPanel);
		friendPanel.add(friendListScrollPane,"Center");
	
		myStrangerButton1=new JButton("陌生人");
		myStrangerButton1.addActionListener(e->cl.show(this.getContentPane(),"card2"));
	
		blackListButton1=new JButton("黑名单");
		JPanel stranger_BlackPanel=new JPanel(new GridLayout(2,1));
		stranger_BlackPanel.add(myStrangerButton1);
		stranger_BlackPanel.add(blackListButton1);
		friendPanel.add(stranger_BlackPanel,"South");
	
		//创建卡片2
		strangerPanel=new JPanel(new BorderLayout());
		myFriendButton2=new JButton("我的好友");
		myFriendButton2.addActionListener(e->cl.show(this.getContentPane(),"card1"));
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
		// 主题切换菜单
		JMenuBar bar = new JMenuBar();
		JMenu themeMenu = new JMenu("主题");
		JMenuItem light = new JMenuItem("白天");
		JMenuItem dark = new JMenuItem("黑夜");
		light.addActionListener(e->{applyTheme(Color.WHITE, Color.BLACK);} );
		dark.addActionListener(e->{applyTheme(new Color(30,30,30), new Color(220,220,220));} );
		themeMenu.add(light); themeMenu.add(dark);
		bar.add(themeMenu);
		this.setJMenuBar(bar);
	
		this.setTitle(name+"的好友列表");
		
        this.addWindowListener(new java.awt.event.WindowAdapter(){
            @Override
            public void windowClosing(WindowEvent arg0){
		   	 System.out.println(name+" 准备关闭客户端...");
		   	 Message mess=new Message();
		   	 mess.setSender(name);
		   	 mess.setReceiver("Server");
		   	 mess.setMessageType(MessageType.USER_EXIT_SERVER_THREAD_CLOSE);
		   	 try{
		   		 ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
		   		 oos.writeObject(mess);
		   	 }catch(IOException e){
		   		 System.err.println(e.getMessage());
		   	 }
		   	 System.exit(0);
		   }
		});
		//this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setBounds(800,600,350,250);
		this.setVisible(true);
	}
	public static void main(String[] args) {
		//FriendList  f1=new FriendList();
	}
	
	public void showAllFriend(String allFriend) {
		this.allFriendCache = allFriend;
		
		String[] myFriend=allFriend.split(" ");
		friendListPanel.removeAll();
		java.util.List<String> filtered = new java.util.ArrayList<>();
		for(int i=1;i<myFriend.length;i++){
			if(currentFilter.isEmpty() || myFriend[i].contains(currentFilter)){
				filtered.add(myFriend[i]);
			}
		}
		friendListPanel.setLayout(new GridLayout(filtered.size(),1));
		for(int i=0;i<filtered.size();i++) {
			String fname = filtered.get(i);
			String imageStr="images/"+(i%6)+".jpg";
			ImageIcon imageIcon=new ImageIcon(imageStr);
			JLabel jl=new JLabel(fname+"",imageIcon,JLabel.LEFT);
			jl.addMouseListener(this);
			friendListPanel.add(jl);
		}
		friendListPanel.revalidate();
	}

	private String allFriendCache="";
	private String DBUtilString(String s){return s;}

	public void activeOnlineFriendIcon(Message mess){
		String onlineFriend=mess.getContent();//拿到在线好友名字的字符串
		String[] onlineFriendName=onlineFriend.split(" ");//生成在线好友名字的数组
		java.util.Set<String> set = new java.util.HashSet<>();
		for(int i=1;i<onlineFriendName.length;i++) { if(!onlineFriendName[i].isEmpty()) set.add(onlineFriendName[i]); }
		Component[] comps = friendListPanel.getComponents();
		for(Component c: comps){
			if(c instanceof JLabel){
				JLabel jl=(JLabel)c;
				String txt=jl.getText();
				if(set.contains(txt)){
					jl.setForeground(Color.GREEN.darker());
				}else{
					jl.setForeground(Color.GRAY);
				}
			}
		}
	}
	
	
	@Override
	public void actionPerformed(ActionEvent arg0) {
		if(arg0.getSource()==addFriendButton) {
			String newFriend=JOptionPane.showInputDialog("请输入新好友的名字");
			System.out.println("newFriend:"+newFriend);
			if(newFriend!=null) {
				Message mess=new Message();
				mess.setSender(name);
				mess.setReceiver("Server");
				mess.setContent(newFriend);
				mess.setMessageType(MessageType.ADD_FRIEND_REQUEST);
				try {
					ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
					oos.writeObject(mess);
				}catch(IOException e) {
					System.err.println(e.getMessage());
				}
			}
		}
		if(arg0.getSource() instanceof JButton) {
			JButton src=(JButton)arg0.getSource();
			if("删除好友".equals(src.getText())){
				String delFriend=JOptionPane.showInputDialog("请输入要删除的好友名字");
				if(delFriend!=null){
					Message mess=new Message();
					mess.setSender(name);
					mess.setReceiver("Server");
					mess.setContent(delFriend);
					mess.setMessageType(MessageType.DELETE_FRIEND);
					try{
						ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
						oos.writeObject(mess);
				}catch(IOException e){
					System.err.println(e.getMessage());
				}
				}
			}
			if("上传头像".equals(src.getText())){
				JFileChooser chooser = new JFileChooser(new java.io.File("images"));
				int ret = chooser.showOpenDialog(this);
				if(ret == JFileChooser.APPROVE_OPTION){
					java.io.File file = chooser.getSelectedFile();
					try{
						byte[] data = java.nio.file.Files.readAllBytes(file.toPath());
						String b64 = java.util.Base64.getEncoder().encodeToString(data);
						Message m = new Message();
						m.setSender(name);
						m.setReceiver("Server");
						m.setMessageType(MessageType.AVATAR_UPLOAD);
						m.setContent(b64);
						ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
						oos.writeObject(m);
						JOptionPane.showMessageDialog(this, "头像已上传");
                }catch(java.io.IOException ex){ System.err.println(ex.getMessage()); }
				}
			}
			if("拉取头像".equals(src.getText())){
				String who=JOptionPane.showInputDialog("输入要拉取头像的用户名");
				if(who!=null){
					Message m = new Message();
					m.setSender(name);
					m.setReceiver("Server");
					m.setMessageType(MessageType.AVATAR_REQUEST);
					m.setContent(who);
					try{
						ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
						oos.writeObject(m);
					}catch(IOException ex){ System.err.println(ex.getMessage()); }
				}
			}
			if("Kimi机器人".equals(src.getText())){
			FriendChat fc=new FriendChat(name, "@Kimi");
			hmFriendChat.put(name+"to"+"@Kimi",fc);
			fc.open();
			}
		}
		// 切卡按钮通过lambda处理，无需在此处理
	}


	@Override
	public void mouseClicked(MouseEvent arg0) {
		if(arg0.getClickCount()==2) {
			JLabel jl=(JLabel)arg0.getSource();
			String toName=jl.getText();
			//new FriendChat(name,toName);
			FriendChat fc=new FriendChat(name, toName);
			hmFriendChat.put(name+"to"+toName,fc);
			fc.open();
		}
	}

	@Override
	public void mouseEntered(MouseEvent arg0) {
		JLabel jl=(JLabel)arg0.getSource();
		jl.setForeground(Color.red);
	}

	@Override
	public void mouseExited(MouseEvent arg0) {
		JLabel jl=(JLabel)arg0.getSource();
		jl.setForeground(Color.blue);
	}

	@Override
	public void mousePressed(MouseEvent arg0) {}
	@Override
	public void mouseReleased(MouseEvent arg0) {}
	public void activeNewOnlineFriendIcon(String newOnlineFriend) {
		Component[] comps = friendListPanel.getComponents();
		for(Component c: comps){
			if(c instanceof JLabel){
				JLabel jl=(JLabel)c;
				if(jl.getText().equals(newOnlineFriend)){
					jl.setForeground(Color.GREEN.darker());
				}
			}
		}
	}
    
    private void applyTheme(Color bg, Color fg){
        this.getContentPane().setBackground(bg);
        friendPanel.setBackground(bg);
        strangerPanel.setBackground(bg);
        friendListPanel.setBackground(bg);
        strangerListPanel.setBackground(bg);
        addFriendJPanel.setBackground(bg);
        myFriendButton1.setForeground(fg);
        myStrangerButton1.setForeground(fg);
        blackListButton1.setForeground(fg);
        myFriendButton2.setForeground(fg);
        myStrangerButton2.setForeground(fg);
        blackListButton2.setForeground(fg);
        for(int i=1;i<friendLabel.length;i++){
            if(friendLabel[i]!=null){
                friendLabel[i].setForeground(fg);
            }
        }
        this.repaint();
    }
}
